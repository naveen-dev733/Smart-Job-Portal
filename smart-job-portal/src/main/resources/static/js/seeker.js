/* =========================================================
   Smart Job Portal - Job Seeker Dashboard Controller
   ========================================================= */

let currentUser = null;
let currentProfile = null;

document.addEventListener('DOMContentLoaded', async () => {
  currentUser = App.requireAuth('JOB_SEEKER');
  if (!currentUser) return;

  document.getElementById('userNameDisplay').textContent = currentUser.fullName;

  await loadProfile();
  await loadDashboardStats();
  await loadRecommendedJobs();
  await loadAllJobs();
  await loadApplications();

  setupEventListeners();
});

async function loadProfile() {
  try {
    currentProfile = await App.fetch(`/profile/seeker/${currentUser.id}`);
    renderProfileForm(currentProfile);
  } catch (err) {
    console.error("Failed to load profile:", err);
  }
}

function renderProfileForm(p) {
  if (!p) return;
  document.getElementById('profFullName').value = p.fullName || '';
  document.getElementById('profEmail').value = p.email || '';
  document.getElementById('profPhone').value = p.phone || '';
  document.getElementById('profLocation').value = p.location || '';
  document.getElementById('profExperience').value = p.experienceYears || 0;
  document.getElementById('profEducation').value = p.education || '';
  document.getElementById('profSummary').value = p.summary || '';
  document.getElementById('profLinkedIn').value = p.linkedIn || '';
  document.getElementById('profGitHub').value = p.gitHub || '';

  renderSkillTags(p.skills || []);
}

function renderSkillTags(skills) {
  const container = document.getElementById('profileSkillsContainer');
  if (!container) return;

  container.innerHTML = skills.map(s => `
    <span class="skill-tag">
      ${s} <i class="fas fa-times ms-1 text-danger cursor-pointer" onclick="removeSkill('${s}')"></i>
    </span>
  `).join('');
}

function removeSkill(skillName) {
  if (!currentProfile.skills) return;
  currentProfile.skills = currentProfile.skills.filter(s => s !== skillName);
  renderSkillTags(currentProfile.skills);
}

async function loadDashboardStats() {
  try {
    const apps = await App.fetch(`/applications/user/${currentUser.id}`);
    document.getElementById('statAppliedCount').textContent = apps.length;
    
    const recs = await App.fetch(`/jobs/recommendations/${currentUser.id}`);
    document.getElementById('statRecommendedCount').textContent = recs.length;

    // Calculate profile completion percentage
    let filled = 0;
    if (currentProfile) {
      if (currentProfile.phone) filled++;
      if (currentProfile.location) filled++;
      if (currentProfile.education) filled++;
      if (currentProfile.summary) filled++;
      if (currentProfile.skills && currentProfile.skills.length > 0) filled += 2;
    }
    const percent = Math.min(100, Math.round((filled / 6) * 100));
    document.getElementById('statProfileCompletion').textContent = `${percent}%`;
    document.getElementById('profileProgressBar').style.width = `${percent}%`;
  } catch (err) {
    console.error("Stats load error:", err);
  }
}

async function loadRecommendedJobs() {
  const container = document.getElementById('recommendedJobsContainer');
  if (!container) return;

  try {
    const jobs = await App.fetch(`/jobs/recommendations/${currentUser.id}`);
    if (jobs.length === 0) {
      container.innerHTML = `<div class="col-12 text-muted">No recommendations found right now.</div>`;
      return;
    }

    container.innerHTML = jobs.slice(0, 4).map(job => renderJobCard(job, true)).join('');
  } catch (err) {
    container.innerHTML = `<div class="col-12 text-danger">Failed to load recommendations.</div>`;
  }
}

async function loadAllJobs(filters = {}) {
  const container = document.getElementById('allJobsContainer');
  if (!container) return;

  try {
    let query = '';
    if (filters.title) query += `title=${encodeURIComponent(filters.title)}&`;
    if (filters.location) query += `location=${encodeURIComponent(filters.location)}&`;
    if (filters.jobType) query += `jobType=${encodeURIComponent(filters.jobType)}&`;
    if (filters.minExp) query += `minExperience=${filters.minExp}&`;

    const jobs = await App.fetch(`/jobs?${query}`);
    if (jobs.length === 0) {
      container.innerHTML = `<div class="col-12 p-4 text-center text-muted glass-card">No job postings found matching your search criteria.</div>`;
      return;
    }

    container.innerHTML = jobs.map(job => renderJobCard(job, false)).join('');
  } catch (err) {
    container.innerHTML = `<div class="col-12 text-danger">Error loading job postings.</div>`;
  }
}

function renderJobCard(job, isRecommended = false) {
  const skillsList = (job.requiredSkills || []).map(s => `<span class="skill-tag">${s}</span>`).join(' ');

  return `
    <div class="col-md-6 col-lg-6 mb-4">
      <div class="glass-card h-100 p-4 d-flex flex-column justify-content-between">
        <div>
          <div class="d-flex justify-content-between align-items-start mb-2">
            <h5 class="font-heading mb-1 text-white">${job.title}</h5>
            ${isRecommended ? '<span class="badge bg-success bg-opacity-25 text-success border border-success"><i class="fas fa-sparkles me-1"></i>AI Recommended</span>' : ''}
          </div>
          <p class="text-info font-weight-medium mb-2"><i class="far fa-building me-1"></i>${job.companyName}</p>
          <div class="d-flex flex-wrap gap-2 text-muted small mb-3">
            <span><i class="fas fa-map-marker-alt me-1 text-danger"></i>${job.location || 'Remote'}</span>
            <span><i class="fas fa-briefcase me-1 text-warning"></i>${job.jobType}</span>
            <span><i class="fas fa-dollar-sign me-1 text-success"></i>${job.salaryRange || 'Competitive'}</span>
          </div>
          <p class="text-muted small mb-3">${job.description ? job.description.substring(0, 120) + '...' : ''}</p>
          <div class="mb-3 d-flex flex-wrap gap-1">
            ${skillsList}
          </div>
        </div>

        <div class="pt-3 border-top border-secondary border-opacity-25 d-flex gap-2 justify-content-between">
          <button class="btn btn-sm btn-outline-info" onclick="analyzeMatchScore(${job.id}, '${job.title}')">
            <i class="fas fa-chart-pie me-1"></i>AI Match Score
          </button>
          <button class="btn btn-sm btn-primary-gradient" onclick="openApplyModal(${job.id}, '${job.title}')">
            <i class="fas fa-paper-plane me-1"></i>Apply Now
          </button>
        </div>
      </div>
    </div>
  `;
}

async function loadApplications() {
  const tableBody = document.getElementById('applicationsTableBody');
  if (!tableBody) return;

  try {
    const apps = await App.fetch(`/applications/user/${currentUser.id}`);
    if (apps.length === 0) {
      tableBody.innerHTML = `<tr><td colspan="6" class="text-center text-muted p-4">You have not submitted any applications yet.</td></tr>`;
      return;
    }

    tableBody.innerHTML = apps.map(app => `
      <tr>
        <td class="fw-bold text-white">${app.jobTitle}</td>
        <td class="text-info">${app.companyName}</td>
        <td class="text-muted">${app.appliedAt}</td>
        <td>
          <span class="badge bg-purple bg-opacity-25 text-purple border border-purple">${app.matchScore ? Math.round(app.matchScore) + '%' : 'N/A'}</span>
        </td>
        <td>${App.getStatusBadge(app.status)}</td>
        <td>
          <button class="btn btn-sm btn-glass text-info" onclick="viewApplicationDetail(${app.id})"><i class="fas fa-eye"></i></button>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    console.error("Failed loading applications:", err);
  }
}

// AI Match Score Analyzer Modal
window.analyzeMatchScore = async function(jobId, jobTitle) {
  try {
    const res = await App.fetch('/ai/match-score', {
      method: 'POST',
      body: JSON.stringify({ userId: currentUser.id, jobId: jobId })
    });

    document.getElementById('matchScoreTitle').textContent = `AI Match Score: ${jobTitle}`;
    document.getElementById('matchScorePercent').textContent = `${res.matchScorePercentage}%`;
    document.getElementById('matchScoreSummary').textContent = res.recommendationSummary;

    const matchedContainer = document.getElementById('matchedSkillsContainer');
    matchedContainer.innerHTML = res.matchedSkills.map(s => `<span class="badge bg-success bg-opacity-25 text-success border border-success me-1 mb-1"><i class="fas fa-check me-1"></i>${s}</span>`).join('');

    const missingContainer = document.getElementById('missingSkillsContainer');
    missingContainer.innerHTML = res.missingSkills.length > 0 ?
      res.missingSkills.map(s => `<span class="badge bg-danger bg-opacity-25 text-danger border border-danger me-1 mb-1"><i class="fas fa-exclamation-triangle me-1"></i>${s}</span>`).join('') :
      '<span class="text-success small">No missing skills detected!</span>';

    const modal = new bootstrap.Modal(document.getElementById('matchScoreModal'));
    modal.show();
  } catch (err) {
    App.showToast("Failed to calculate match score", "error");
  }
};

// Skill Extractor Feature
function setupEventListeners() {
  const extractBtn = document.getElementById('btnExtractSkills');
  if (extractBtn) {
    extractBtn.addEventListener('click', async () => {
      const text = document.getElementById('resumeTextInput').value;
      if (!text || text.trim().length < 10) {
        App.showToast("Please paste your resume text to analyze.", "error");
        return;
      }

      try {
        const res = await App.fetch('/ai/extract-skills', {
          method: 'POST',
          body: JSON.stringify({ resumeText: text })
        });

        if (res.extractedSkills && res.extractedSkills.length > 0) {
          const currentSkills = currentProfile.skills || [];
          const merged = Array.from(new Set([...currentSkills, ...res.extractedSkills]));
          currentProfile.skills = merged;
          renderSkillTags(merged);
          App.showToast(`Extracted ${res.totalSkillsFound} skills and added to profile!`, "success");
        } else {
          App.showToast("No new skills recognized in text.", "info");
        }
      } catch (err) {
        App.showToast("Skill extraction failed.", "error");
      }
    });
  }

  // Save Profile Form
  const profileForm = document.getElementById('seekerProfileForm');
  if (profileForm) {
    profileForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const updatedDto = {
        fullName: document.getElementById('profFullName').value,
        phone: document.getElementById('profPhone').value,
        location: document.getElementById('profLocation').value,
        experienceYears: parseInt(document.getElementById('profExperience').value) || 0,
        education: document.getElementById('profEducation').value,
        summary: document.getElementById('profSummary').value,
        linkedIn: document.getElementById('profLinkedIn').value,
        gitHub: document.getElementById('profGitHub').value,
        skills: currentProfile.skills || []
      };

      try {
        await App.fetch(`/profile/seeker/${currentUser.id}`, {
          method: 'PUT',
          body: JSON.stringify(updatedDto)
        });
        App.showToast("Profile updated successfully!", "success");
        await loadProfile();
        await loadDashboardStats();
      } catch (err) {
        App.showToast("Failed to update profile.", "error");
      }
    });
  }

  // Add Custom Skill Tag manually
  const addSkillBtn = document.getElementById('btnAddSkillTag');
  if (addSkillBtn) {
    addSkillBtn.addEventListener('click', () => {
      const input = document.getElementById('newSkillInput');
      const val = input.value.trim();
      if (val) {
        if (!currentProfile.skills) currentProfile.skills = [];
        if (!currentProfile.skills.includes(val)) {
          currentProfile.skills.push(val);
          renderSkillTags(currentProfile.skills);
        }
        input.value = '';
      }
    });
  }

  // Job Search Filter Form
  const searchBtn = document.getElementById('btnSearchJobs');
  if (searchBtn) {
    searchBtn.addEventListener('click', () => {
      const title = document.getElementById('searchTitle').value;
      const location = document.getElementById('searchLocation').value;
      const jobType = document.getElementById('searchJobType').value;
      loadAllJobs({ title, location, jobType });
    });
  }
}

// Application Modal
window.openApplyModal = function(jobId, jobTitle) {
  document.getElementById('applyJobId').value = jobId;
  document.getElementById('applyJobTitleDisplay').textContent = jobTitle;
  const modal = new bootstrap.Modal(document.getElementById('applyModal'));
  modal.show();
};

window.submitJobApplication = async function() {
  const jobId = document.getElementById('applyJobId').value;
  const coverLetter = document.getElementById('applyCoverLetter').value;
  const resumeUrl = document.getElementById('applyResumeUrl').value || 'my_resume.pdf';

  try {
    await App.fetch(`/applications?userId=${currentUser.id}&jobId=${jobId}&resumeUrl=${encodeURIComponent(resumeUrl)}&coverLetter=${encodeURIComponent(coverLetter)}`, {
      method: 'POST'
    });

    App.showToast("Application submitted successfully!", "success");
    bootstrap.Modal.getInstance(document.getElementById('applyModal')).hide();
    await loadApplications();
    await loadDashboardStats();
  } catch (err) {
    App.showToast(err.message || "Failed to submit application", "error");
  }
};
