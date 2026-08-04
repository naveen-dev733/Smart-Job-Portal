/* =========================================================
   Smart Job Portal - Recruiter Dashboard Controller
   ========================================================= */

let currentUser = null;
let currentProfile = null;

document.addEventListener('DOMContentLoaded', async () => {
  currentUser = App.requireAuth('RECRUITER');
  if (!currentUser) return;

  document.getElementById('recruiterNameDisplay').textContent = currentUser.fullName;

  await loadRecruiterProfile();
  await loadPostedJobs();
  setupRecruiterEvents();
});

async function loadRecruiterProfile() {
  try {
    currentProfile = await App.fetch(`/profile/recruiter/${currentUser.id}`);
    if (currentProfile) {
      document.getElementById('companyNameHeader').textContent = currentProfile.companyName || 'Company';
      renderCompanyProfileForm(currentProfile);
    }
  } catch (err) {
    console.error("Profile load error:", err);
  }
}

function renderCompanyProfileForm(p) {
  document.getElementById('compName').value = p.companyName || '';
  document.getElementById('compWebsite').value = p.website || '';
  document.getElementById('compIndustry').value = p.industry || '';
  document.getElementById('compLocation').value = p.location || '';
  document.getElementById('compDescription').value = p.description || '';
}

async function loadPostedJobs() {
  const container = document.getElementById('recruiterJobsContainer');
  if (!container) return;

  try {
    const jobs = await App.fetch(`/jobs/recruiter/${currentUser.id}`);
    document.getElementById('statTotalPostedJobs').textContent = jobs.length;

    let activeCount = jobs.filter(j => j.status === 'ACTIVE').length;
    document.getElementById('statActiveJobs').textContent = activeCount;

    if (jobs.length === 0) {
      container.innerHTML = `<div class="col-12 text-center p-4 text-muted glass-card">You haven't posted any jobs yet. Click "Post New Job" to get started!</div>`;
      return;
    }

    container.innerHTML = jobs.map(job => `
      <div class="col-md-6 mb-4">
        <div class="glass-card p-4 h-100 d-flex flex-column justify-content-between">
          <div>
            <div class="d-flex justify-content-between align-items-start mb-2">
              <h5 class="font-heading text-white mb-0">${job.title}</h5>
              <span class="badge ${job.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'}">${job.status}</span>
            </div>
            <p class="text-muted small mb-2"><i class="fas fa-map-marker-alt me-1"></i>${job.location} | <i class="fas fa-dollar-sign me-1"></i>${job.salaryRange}</p>
            <p class="text-muted small mb-3">${job.description ? job.description.substring(0, 100) + '...' : ''}</p>
            <div class="mb-3">
              ${(job.requiredSkills || []).map(s => `<span class="skill-tag">${s}</span>`).join(' ')}
            </div>
          </div>
          <div class="pt-3 border-top border-secondary border-opacity-25 d-flex justify-content-between align-items-center">
            <button class="btn btn-sm btn-primary-gradient" onclick="viewApplicants(${job.id}, '${job.title}')">
              <i class="fas fa-users me-1"></i>Applicants
            </button>
            <div>
              <button class="btn btn-sm btn-glass text-warning me-1" onclick="openEditJobModal(${job.id})"><i class="fas fa-edit"></i></button>
              <button class="btn btn-sm btn-glass text-danger" onclick="deleteJob(${job.id})"><i class="fas fa-trash"></i></button>
            </div>
          </div>
        </div>
      </div>
    `).join('');
  } catch (err) {
    container.innerHTML = `<div class="col-12 text-danger">Failed to load posted jobs.</div>`;
  }
}

window.viewApplicants = async function(jobId, jobTitle) {
  const modalEl = document.getElementById('applicantsModal');
  const container = document.getElementById('applicantsListContainer');
  document.getElementById('applicantsModalTitle').textContent = `Applicants for ${jobTitle}`;

  try {
    const applicants = await App.fetch(`/applications/job/${jobId}?recruiterId=${currentUser.id}`);
    if (applicants.length === 0) {
      container.innerHTML = `<div class="p-4 text-center text-muted">No candidate applications received for this position yet.</div>`;
    } else {
      container.innerHTML = `
        <div class="table-responsive">
          <table class="table table-dark table-hover align-middle">
            <thead>
              <tr>
                <th>Candidate Name</th>
                <th>Email</th>
                <th>AI Match Score</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              ${applicants.map(app => `
                <tr>
                  <td class="fw-bold text-white">${app.jobSeekerName}</td>
                  <td class="text-muted">${app.jobSeekerEmail}</td>
                  <td>
                    <span class="match-score-pill"><i class="fas fa-bolt"></i> ${Math.round(app.matchScore || 0)}%</span>
                  </td>
                  <td>${App.getStatusBadge(app.status)}</td>
                  <td>
                    <div class="dropdown">
                      <button class="btn btn-sm btn-glass dropdown-toggle" type="button" data-bs-toggle="dropdown">
                        Manage
                      </button>
                      <ul class="dropdown-menu dropdown-menu-dark">
                        <li><a class="dropdown-item" href="#" onclick="updateAppStatus(${app.id}, 'SHORTLISTED', ${jobId}, '${jobTitle}')">Shortlist Candidate</a></li>
                        <li><a class="dropdown-item" href="#" onclick="openScheduleInterviewModal(${app.id}, '${app.jobSeekerName}')">Schedule Interview</a></li>
                        <li><a class="dropdown-item" href="#" onclick="updateAppStatus(${app.id}, 'SELECTED', ${jobId}, '${jobTitle}')">Select Candidate</a></li>
                        <li><a class="dropdown-item text-danger" href="#" onclick="updateAppStatus(${app.id}, 'REJECTED', ${jobId}, '${jobTitle}')">Reject Candidate</a></li>
                      </ul>
                    </div>
                  </td>
                </tr>
              `).join('')}
            </tbody>
          </table>
        </div>
      `;
    }

    const modal = new bootstrap.Modal(modalEl);
    modal.show();
  } catch (err) {
    App.showToast("Error loading applicants.", "error");
  }
};

window.updateAppStatus = async function(appId, newStatus, jobId, jobTitle) {
  try {
    await App.fetch(`/applications/${appId}/status?status=${newStatus}`, { method: 'PUT' });
    App.showToast(`Candidate status updated to ${newStatus}`, "success");
    await viewApplicants(jobId, jobTitle);
  } catch (err) {
    App.showToast("Failed to update status", "error");
  }
};

function setupRecruiterEvents() {
  const postJobForm = document.getElementById('postJobForm');
  if (postJobForm) {
    postJobForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const skillsStr = document.getElementById('jobSkills').value;
      const skillsArr = skillsStr.split(',').map(s => s.trim()).filter(Boolean);

      const jobDto = {
        title: document.getElementById('jobTitle').value,
        companyName: currentProfile.companyName || "Tech Company",
        location: document.getElementById('jobLocation').value,
        salaryRange: document.getElementById('jobSalary').value,
        minExperience: parseInt(document.getElementById('jobMinExp').value) || 0,
        jobType: document.getElementById('jobType').value,
        openings: parseInt(document.getElementById('jobOpenings').value) || 1,
        deadline: document.getElementById('jobDeadline').value,
        description: document.getElementById('jobDescription').value,
        requiredSkills: skillsArr
      };

      try {
        await App.fetch(`/jobs?recruiterId=${currentUser.id}`, {
          method: 'POST',
          body: JSON.stringify(jobDto)
        });

        App.showToast("New Job posted successfully!", "success");
        bootstrap.Modal.getInstance(document.getElementById('postJobModal')).hide();
        postJobForm.reset();
        await loadPostedJobs();
      } catch (err) {
        App.showToast(err.message || "Failed to post job", "error");
      }
    });
  }

  // Recruiter Company Profile Submit
  const companyForm = document.getElementById('recruiterProfileForm');
  if (companyForm) {
    companyForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const dto = {
        companyName: document.getElementById('compName').value,
        website: document.getElementById('compWebsite').value,
        industry: document.getElementById('compIndustry').value,
        location: document.getElementById('compLocation').value,
        description: document.getElementById('compDescription').value
      };

      try {
        await App.fetch(`/profile/recruiter/${currentUser.id}`, {
          method: 'PUT',
          body: JSON.stringify(dto)
        });
        App.showToast("Company Profile updated successfully!", "success");
        await loadRecruiterProfile();
      } catch (err) {
        App.showToast("Failed to update company profile.", "error");
      }
    });
  }
}

window.openScheduleInterviewModal = function(appId, candidateName) {
  document.getElementById('interviewAppId').value = appId;
  document.getElementById('interviewCandidateName').textContent = candidateName;
  const modal = new bootstrap.Modal(document.getElementById('scheduleInterviewModal'));
  modal.show();
};

window.submitInterviewSchedule = async function() {
  const appId = document.getElementById('interviewAppId').value;
  const time = document.getElementById('interviewTime').value;
  const link = document.getElementById('interviewLink').value;
  const notes = document.getElementById('interviewNotes').value;

  try {
    await App.fetch(`/applications/${appId}/interview?scheduledTime=${encodeURIComponent(time)}&meetingLink=${encodeURIComponent(link)}&notes=${encodeURIComponent(notes)}`, {
      method: 'POST'
    });

    App.showToast("Interview scheduled successfully!", "success");
    bootstrap.Modal.getInstance(document.getElementById('scheduleInterviewModal')).hide();
  } catch (err) {
    App.showToast("Failed to schedule interview.", "error");
  }
};

window.deleteJob = async function(jobId) {
  if (confirm("Are you sure you want to delete this job posting?")) {
    try {
      await App.fetch(`/jobs/${jobId}?recruiterId=${currentUser.id}`, { method: 'DELETE' });
      App.showToast("Job posting deleted.", "info");
      await loadPostedJobs();
    } catch (err) {
      App.showToast("Error deleting job.", "error");
    }
  }
};
