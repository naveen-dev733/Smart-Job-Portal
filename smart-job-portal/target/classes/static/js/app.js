/* =========================================================
   Smart Job Portal - Shared Application Utilities & API Client
   ========================================================= */

const API_BASE = '/api';

const App = {
  // LocalStorage Helpers
  getToken: () => localStorage.getItem('token'),
  getUser: () => {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  },
  setAuth: (token, user) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));
  },
  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login.html';
  },

  // HTTP Request Wrapper with Auth Header
  fetch: async (url, options = {}) => {
    const token = App.getToken();
    const headers = {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    };

    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    try {
      const response = await fetch(`${API_BASE}${url}`, { ...options, headers });

      if (response.status === 401 || response.status === 403) {
        // Token invalid or expired
        if (url !== '/auth/login' && url !== '/auth/register') {
          App.logout();
        }
      }

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({ error: 'An unexpected error occurred' }));
        throw new Error(errorData.error || errorData.message || `HTTP ${response.status}`);
      }

      // Handle 204 No Content
      if (response.status === 204) return null;
      return await response.json();
    } catch (err) {
      console.error(`API Error [${url}]:`, err);
      throw err;
    }
  },

  // Dynamic Toast Notifications
  showToast: (message, type = 'info') => {
    let container = document.getElementById('toastContainer');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toastContainer';
      container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
      container.style.zIndex = '9999';
      document.body.appendChild(container);
    }

    const toastId = 'toast_' + Date.now();
    const bgClass = type === 'success' ? 'bg-success' : type === 'error' ? 'bg-danger' : 'bg-primary';

    const toastHtml = `
      <div id="${toastId}" class="toast align-items-center text-white ${bgClass} border-0 shadow-lg" role="alert">
        <div class="d-flex">
          <div class="toast-body font-weight-medium">
            ${message}
          </div>
          <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
      </div>
    `;

    container.insertAdjacentHTML('beforeend', toastHtml);
    const toastEl = document.getElementById(toastId);
    const bsToast = new bootstrap.Toast(toastEl, { delay: 4000 });
    bsToast.show();

    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
  },

  // Auth Guard
  requireAuth: (requiredRole = null) => {
    const user = App.getUser();
    if (!user || !App.getToken()) {
      window.location.href = '/login.html';
      return null;
    }

    if (requiredRole) {
      const formattedRole = requiredRole.startsWith('ROLE_') ? requiredRole : `ROLE_${requiredRole}`;
      if (user.role !== formattedRole) {
        if (user.role === 'ROLE_JOB_SEEKER') window.location.href = '/seeker-dashboard.html';
        else if (user.role === 'ROLE_RECRUITER') window.location.href = '/recruiter-dashboard.html';
        else if (user.role === 'ROLE_ADMIN') window.location.href = '/admin-dashboard.html';
        return null;
      }
    }
    return user;
  },

  // UI Helpers
  getStatusBadge: (status) => {
    const s = (status || 'APPLIED').toUpperCase();
    const classMap = {
      'APPLIED': 'badge-applied',
      'UNDER_REVIEW': 'badge-under_review',
      'SHORTLISTED': 'badge-shortlisted',
      'INTERVIEW_SCHEDULED': 'badge-interview_scheduled',
      'SELECTED': 'badge-selected',
      'REJECTED': 'badge-rejected'
    };
    const cls = classMap[s] || 'badge-applied';
    const label = s.replace('_', ' ');
    return `<span class="status-badge ${cls}">${label}</span>`;
  }
};
