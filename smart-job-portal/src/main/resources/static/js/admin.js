/* =========================================================
   Smart Job Portal - Admin Dashboard Controller
   ========================================================= */

let currentUser = null;
let allJobsCache = [];
let allUsersCache = [];
let allApplicationsCache = [];

const Admin = {
  goTo(tabId) {
    switchAdminTab(tabId);
  }
};
window.Admin = Admin;

function switchAdminTab(tabId) {
  // Show the requested pane, hide all others
  document.querySelectorAll('.admin-main .tab-pane').forEach(pane => {
    if (pane.id === tabId) {
      pane.classList.add('show', 'active');
    } else {
      pane.classList.remove('show', 'active');
    }
  });

  // Keep the purple rail's active state in sync
  document.querySelectorAll('.admin-rail-btn[data-tab]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.tab === tabId);
  });
}
window.switchAdminTab = switchAdminTab;

document.addEventListener('DOMContentLoaded', async () => {
  currentUser = App.requireAuth('ADMIN');
  if (!currentUser) return;

  document.getElementById('adminNameDisplay').textContent = currentUser.fullName;

  // Wire up the purple rail buttons
  document.querySelectorAll('.admin-rail-btn[data-tab]').forEach(btn => {
    btn.addEventListener('click', () => switchAdminTab(btn.dataset.tab));
  });

  await Promise.all([loadAdminStats(), loadAdminUsers(), loadAdminJobs(), loadAdminApplications()]);
  renderRecentActivities();

  document.getElementById('addJobForm').addEventListener('submit', handleAddJob);
  document.getElementById('editJobForm').addEventListener('submit', handleEditJobSubmit);

  document.getElementById('userSearchInput')?.addEventListener('input', renderUsersTable);
  document.getElementById('userRoleFilter')?.addEventListener('change', renderUsersTable);
  document.getElementById('jobSearchInput')?.addEventListener('input', renderJobsTable);
  document.getElementById('jobApprovalFilter')?.addEventListener('change', renderJobsTable);
  document.getElementById('applicationSearchInput')?.addEventListener('input', renderApplicationsTable);
});

async function loadAdminStats() {
  try {
    const stats = await App.fetch('/admin/stats');
    document.getElementById('statTotalUsers').textContent = stats.totalUsers || 0;
    document.getElementById('statActiveRecruiters').textContent = stats.activeRecruiters || 0;
    document.getElementById('statTotalJobs').textContent = stats.totalJobs || 0;
    document.getElementById('statTotalApplications').textContent = stats.totalApplications || 0;
  } catch (err) {
    console.error("Failed to load admin stats:", err);
  }
}

async function loadAdminUsers() {
  const container = document.getElementById('adminUsersTableBody');
  if (!container) return;

  try {
    const users = await App.fetch('/admin/users');
    allUsersCache = users;
    renderUsersTable();
  } catch (err) {
    container.innerHTML = `<tr><td colspan="5" class="text-danger p-3">Error loading users.</td></tr>`;
  }
}

function renderUsersTable() {
  const container = document.getElementById('adminUsersTableBody');
  if (!container) return;

  const searchTerm = (document.getElementById('userSearchInput')?.value || '').toLowerCase().trim();
  const roleFilter = document.getElementById('userRoleFilter')?.value || '';

  const filtered = allUsersCache.filter(u => {
    const matchesSearch = !searchTerm ||
      u.fullName.toLowerCase().includes(searchTerm) ||
      u.email.toLowerCase().includes(searchTerm);
    const matchesRole = !roleFilter || u.role === roleFilter;
    return matchesSearch && matchesRole;
  });

  if (filtered.length === 0) {
    container.innerHTML = `<tr><td colspan="5" class="text-muted p-3">No users match your search.</td></tr>`;
    return;
  }

  container.innerHTML = filtered.map(u => `
    <tr>
      <td class="fw-bold">${u.fullName}</td>
      <td class="text-info">${u.email}</td>
      <td><span class="badge bg-secondary">${u.role.replace('ROLE_', '')}</span></td>
      <td>
        <span class="badge ${u.active ? 'bg-success' : 'bg-danger'}">${u.active ? 'Active' : 'Disabled'}</span>
      </td>
      <td class="d-flex flex-wrap gap-1">
        <button class="btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}" onclick="toggleUser(${u.id})">
          ${u.active ? '<i class="fas fa-user-slash me-1"></i>Disable' : '<i class="fas fa-user-check me-1"></i>Enable'}
        </button>
        ${u.role !== 'ROLE_ADMIN' ? `
        <button class="btn btn-sm btn-outline-danger" onclick="deleteUser(${u.id})">
          <i class="fas fa-trash me-1"></i>Delete
        </button>` : ''}
      </td>
    </tr>
  `).join('');
}

async function loadAdminJobs() {
  const container = document.getElementById('adminJobsTableBody');
  if (!container) return;

  try {
    const jobs = await App.fetch('/admin/jobs');
    allJobsCache = jobs;
    renderJobsTable();
  } catch (err) {
    container.innerHTML = `<tr><td colspan="5" class="text-danger p-3">Error loading jobs.</td></tr>`;
  }
}

function renderJobsTable() {
  const container = document.getElementById('adminJobsTableBody');
  if (!container) return;

  const searchTerm = (document.getElementById('jobSearchInput')?.value || '').toLowerCase().trim();
  const approvalFilter = document.getElementById('jobApprovalFilter')?.value || '';

  const filtered = allJobsCache.filter(j => {
    const matchesSearch = !searchTerm ||
      j.title.toLowerCase().includes(searchTerm) ||
      j.companyName.toLowerCase().includes(searchTerm);
    const matchesApproval = !approvalFilter ||
      (approvalFilter === 'approved' && j.approved) ||
      (approvalFilter === 'pending' && !j.approved);
    return matchesSearch && matchesApproval;
  });

  if (filtered.length === 0) {
    container.innerHTML = `<tr><td colspan="5" class="text-muted p-3">No jobs match your search.</td></tr>`;
    return;
  }

  container.innerHTML = filtered.map(j => `
    <tr>
      <td class="fw-bold">${j.title}</td>
      <td class="text-info">${j.companyName}</td>
      <td class="text-muted">${j.location || 'Remote'}</td>
      <td>
        <span class="badge ${j.approved ? 'bg-success' : 'bg-warning'}">${j.approved ? 'Approved' : 'Pending Approval'}</span>
      </td>
      <td class="d-flex flex-wrap gap-1">
        <button class="btn btn-sm btn-outline-primary" onclick="openEditJob(${j.id})">
          <i class="fas fa-pen me-1"></i>Edit
        </button>
        <button class="btn btn-sm ${j.approved ? 'btn-outline-warning' : 'btn-outline-success'}" onclick="approveJob(${j.id}, ${!j.approved})">
          ${j.approved ? 'Revoke' : 'Approve'}
        </button>
        <button class="btn btn-sm btn-outline-danger" onclick="removeFakeJob(${j.id})">
          <i class="fas fa-trash me-1"></i>Delete
        </button>
      </td>
    </tr>
  `).join('');
}

const APPLICATION_STATUSES = ['APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED'];

async function loadAdminApplications() {
  const container = document.getElementById('adminApplicationsTableBody');
  if (!container) return;

  try {
    const apps = await App.fetch('/admin/applications');
    allApplicationsCache = apps;
    renderApplicationsTable();
  } catch (err) {
    container.innerHTML = `<tr><td colspan="6" class="text-danger p-3">Error loading applications.</td></tr>`;
  }
}

function renderApplicationsTable() {
  const container = document.getElementById('adminApplicationsTableBody');
  if (!container) return;

  const searchTerm = (document.getElementById('applicationSearchInput')?.value || '').toLowerCase().trim();

  const filtered = allApplicationsCache.filter(a => {
    if (!searchTerm) return true;
    return (a.jobSeekerName || '').toLowerCase().includes(searchTerm) ||
           (a.jobTitle || '').toLowerCase().includes(searchTerm) ||
           (a.companyName || '').toLowerCase().includes(searchTerm);
  });

  if (filtered.length === 0) {
    container.innerHTML = `<tr><td colspan="6" class="text-muted p-3">No applications match your search.</td></tr>`;
    return;
  }

  container.innerHTML = filtered.map(a => `
    <tr>
      <td>
        <div class="fw-bold">${a.jobSeekerName || 'N/A'}</div>
        <div class="text-muted small">${a.jobSeekerEmail || ''}</div>
      </td>
      <td>${a.jobTitle || 'N/A'}</td>
      <td class="text-info">${a.companyName || 'N/A'}</td>
      <td>${a.matchScore != null ? Math.round(a.matchScore) + '%' : '-'}</td>
      <td>
        <select class="form-select form-select-sm form-control-glass" style="min-width:170px" onchange="changeApplicationStatus(${a.id}, this.value)">
          ${APPLICATION_STATUSES.map(s => `<option value="${s}" ${a.status === s ? 'selected' : ''}>${s.replace('_', ' ')}</option>`).join('')}
        </select>
      </td>
      <td class="text-muted">${a.appliedAt || '-'}</td>
    </tr>
  `).join('');
}

function renderRecentActivities() {
  const container = document.getElementById('recentActivitiesList');
  if (!container) return;

  const items = [];

  allJobsCache.slice().sort((a, b) => b.id - a.id).slice(0, 3).forEach(j => {
    items.push({
      icon: 'fa-briefcase',
      color: 'bg-emerald text-emerald',
      text: `New job posted: <strong>${j.title}</strong> at ${j.companyName}`,
      date: j.postedDate || ''
    });
  });

  allApplicationsCache.slice().sort((a, b) => b.id - a.id).slice(0, 3).forEach(a => {
    items.push({
      icon: 'fa-file-alt',
      color: 'bg-amber text-warning',
      text: `<strong>${a.jobSeekerName || 'A candidate'}</strong> applied for ${a.jobTitle || 'a job'}`,
      date: a.appliedAt || ''
    });
  });

  allUsersCache.slice().sort((a, b) => b.id - a.id).slice(0, 3).forEach(u => {
    items.push({
      icon: 'fa-user-plus',
      color: 'bg-purple text-purple',
      text: `<strong>${u.fullName}</strong> registered as ${(u.role || '').replace('ROLE_', '')}`,
      date: ''
    });
  });

  if (items.length === 0) {
    container.innerHTML = `<p class="text-muted mb-0 small">No recent activity yet.</p>`;
    return;
  }

  container.innerHTML = items.map(it => `
    <div class="admin-activity-item">
      <div class="admin-activity-dot ${it.color}"><i class="fas ${it.icon}"></i></div>
      <div class="flex-grow-1">
        <div class="small">${it.text}</div>
        ${it.date ? `<div class="text-dim" style="font-size:0.72rem;">${it.date}</div>` : ''}
      </div>
    </div>
  `).join('');
}

window.toggleUser = async function(userId) {
  try {
    await App.fetch(`/admin/users/${userId}/toggle`, { method: 'PUT' });
    App.showToast("User status updated.", "success");
    await loadAdminUsers();
    await loadAdminStats();
    renderRecentActivities();
  } catch (err) {
    App.showToast("Failed to toggle user status.", "error");
  }
};

window.deleteUser = async function(userId) {
  if (!confirm("This will PERMANENTLY delete this user and all their data (jobs, applications, profile). Continue?")) {
    return;
  }
  try {
    const res = await App.fetch(`/admin/users/${userId}`, { method: 'DELETE' });
    App.showToast("User deleted successfully.", "success");
    await loadAdminUsers();
    await loadAdminJobs();
    await loadAdminApplications();
    await loadAdminStats();
    renderRecentActivities();
  } catch (err) {
    App.showToast(err.message || "Failed to delete user.", "error");
  }
};

window.changeApplicationStatus = async function(applicationId, status) {
  try {
    await App.fetch(`/admin/applications/${applicationId}/status?status=${encodeURIComponent(status)}`, { method: 'PUT' });
    App.showToast("Application status updated.", "success");
    await loadAdminApplications();
    renderRecentActivities();
  } catch (err) {
    App.showToast("Failed to update application status.", "error");
  }
};

window.approveJob = async function(jobId, approveState) {
  try {
    await App.fetch(`/admin/jobs/${jobId}/approve?approve=${approveState}`, { method: 'PUT' });
    App.showToast(approveState ? "Job approved successfully!" : "Job approval revoked.", "info");
    await loadAdminJobs();
    await loadAdminStats();
  } catch (err) {
    App.showToast("Failed to change job approval status.", "error");
  }
};

window.removeFakeJob = async function(jobId) {
  if (confirm("Are you sure you want to remove this job posting as fake/spam?")) {
    try {
      await App.fetch(`/admin/jobs/${jobId}`, { method: 'DELETE' });
      App.showToast("Job removed from portal.", "info");
      await loadAdminJobs();
      await loadAdminStats();
      renderRecentActivities();
    } catch (err) {
      App.showToast("Error removing job.", "error");
    }
  }
};

async function handleAddJob(e) {
  e.preventDefault();

  const skillsRaw = document.getElementById('jobSkills').value || '';
  const skills = skillsRaw.split(',').map(s => s.trim()).filter(Boolean);

  const payload = {
    title: document.getElementById('jobTitle').value,
    companyName: document.getElementById('jobCompany').value,
    description: document.getElementById('jobDescription').value,
    location: document.getElementById('jobLocation').value,
    jobType: document.getElementById('jobType').value,
    salaryRange: document.getElementById('jobSalary').value,
    minExperience: parseInt(document.getElementById('jobMinExp').value, 10) || 0,
    openings: parseInt(document.getElementById('jobOpenings').value, 10) || 1,
    deadline: document.getElementById('jobDeadline').value,
    requiredSkills: skills
  };

  try {
    await App.fetch(`/admin/jobs?adminId=${currentUser.id}`, {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    App.showToast("Job posted successfully!", "success");
    document.getElementById('addJobForm').reset();
    await loadAdminJobs();
    await loadAdminStats();
    renderRecentActivities();
    Admin.goTo('v-admin-managejobs');
  } catch (err) {
    App.showToast(err.message || "Failed to post job.", "error");
  }
}

window.openEditJob = function(jobId) {
  const job = allJobsCache.find(j => j.id === jobId);
  if (!job) return;

  document.getElementById('editJobId').value = job.id;
  document.getElementById('editJobTitle').value = job.title || '';
  document.getElementById('editJobCompany').value = job.companyName || '';
  document.getElementById('editJobDescription').value = job.description || '';
  document.getElementById('editJobLocation').value = job.location || '';
  document.getElementById('editJobType').value = job.jobType || 'Full-time';
  document.getElementById('editJobSalary').value = job.salaryRange || '';

  const modal = new bootstrap.Modal(document.getElementById('editJobModal'));
  modal.show();
};

async function handleEditJobSubmit(e) {
  e.preventDefault();
  const jobId = document.getElementById('editJobId').value;

  const payload = {
    title: document.getElementById('editJobTitle').value,
    companyName: document.getElementById('editJobCompany').value,
    description: document.getElementById('editJobDescription').value,
    location: document.getElementById('editJobLocation').value,
    jobType: document.getElementById('editJobType').value,
    salaryRange: document.getElementById('editJobSalary').value
  };

  try {
    await App.fetch(`/admin/jobs/${jobId}`, {
      method: 'PUT',
      body: JSON.stringify(payload)
    });
    App.showToast("Job updated successfully!", "success");
    bootstrap.Modal.getInstance(document.getElementById('editJobModal')).hide();
    await loadAdminJobs();
  } catch (err) {
    App.showToast(err.message || "Failed to update job.", "error");
  }
}
