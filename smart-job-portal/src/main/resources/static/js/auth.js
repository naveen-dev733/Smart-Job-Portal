/* =========================================================
   Smart Job Portal - Authentication JS
   ========================================================= */

document.addEventListener('DOMContentLoaded', () => {
  const loginForm = document.getElementById('loginForm');
  const registerForm = document.getElementById('registerForm');
  const roleSelector = document.getElementById('roleSelector');
  const companyGroup = document.getElementById('companyNameGroup');

  // Toggle company name field on recruiter role selection
  if (roleSelector && companyGroup) {
    roleSelector.addEventListener('change', (e) => {
      if (e.target.value === 'RECRUITER') {
        companyGroup.classList.remove('d-none');
      } else {
        companyGroup.classList.add('d-none');
      }
    });
  }

  // Handle Login Submission
  if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const email = document.getElementById('loginEmail').value.trim();
      const password = document.getElementById('loginPassword').value;

      try {
        const res = await App.fetch('/auth/login', {
          method: 'POST',
          body: JSON.stringify({ email, password })
        });

        App.setAuth(res.token, res);
        App.showToast(`Welcome back, ${res.fullName}!`, 'success');

        setTimeout(() => {
          if (res.role === 'ROLE_JOB_SEEKER') window.location.href = '/seeker-dashboard.html';
          else if (res.role === 'ROLE_RECRUITER') window.location.href = '/recruiter-dashboard.html';
          else if (res.role === 'ROLE_ADMIN') window.location.href = '/admin-dashboard.html';
          else window.location.href = '/index.html';
        }, 600);
      } catch (err) {
        App.showToast(err.message || 'Login failed', 'error');
      }
    });
  }

  // Handle Register Submission
  if (registerForm) {
    registerForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fullName = document.getElementById('regFullName').value.trim();
      const email = document.getElementById('regEmail').value.trim();
      const phone = document.getElementById('regPhone').value.trim();
      const password = document.getElementById('regPassword').value;
      const role = document.getElementById('roleSelector').value;
      const companyName = document.getElementById('regCompanyName') ? document.getElementById('regCompanyName').value.trim() : '';

      try {
        const res = await App.fetch('/auth/register', {
          method: 'POST',
          body: JSON.stringify({ fullName, email, phone, password, role, companyName })
        });

        App.setAuth(res.token, res);
        App.showToast('Account created successfully!', 'success');

        setTimeout(() => {
          if (res.role === 'ROLE_JOB_SEEKER') window.location.href = '/seeker-dashboard.html';
          else if (res.role === 'ROLE_RECRUITER') window.location.href = '/recruiter-dashboard.html';
          else window.location.href = '/admin-dashboard.html';
        }, 600);
      } catch (err) {
        App.showToast(err.message || 'Registration failed', 'error');
      }
    });
  }
});
