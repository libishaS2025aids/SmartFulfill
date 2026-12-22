/**
 * SmartFulfill Autonomous Robotic Warehouse - Authentication & Session Engine
 * Manages user logins, session tokens, demo persona switching,
 * and Odoo-style Sign-In modal interactions.
 */

(function (window) {
  'use strict';

  const STORAGE_KEY_USER = 'smartfulfill_user';
  const STORAGE_KEY_TOKEN = 'smartfulfill_token';

  const DEMO_PERSONAS = {
    admin: {
      email: 'admin@smartfulfill.com',
      password: 'password123',
      name: 'Alex Director',
      role: 'ADMIN',
      title: 'Fulfillment Operations Director',
      description: 'Full supervisory authority over fleet swarm, ledgers, inventory, and system parameters'
    },
    operator: {
      email: 'operator@smartfulfill.com',
      password: 'password123',
      name: 'Warehouse Operator',
      role: 'OPERATOR',
      title: 'Senior AMR Robotics Specialist',
      description: 'Real-time AMR telemetry monitoring, route assignments, pick simulation, and bin restocking'
    },
    accountant: {
      email: 'finance@smartfulfill.com',
      password: 'password123',
      name: 'Finance Lead',
      role: 'ACCOUNTANT',
      title: 'Lead Financial Controller',
      description: 'Customer invoicing, vendor payables, chart of accounts reconciliation, and P&L analytics'
    }
  };

  const authState = {
    user: null,
    token: null,
    listeners: []
  };

  // 1. Session Persistence
  function loadPersistedSession() {
    try {
      const rawUser = localStorage.getItem(STORAGE_KEY_USER);
      const token = localStorage.getItem(STORAGE_KEY_TOKEN);
      if (rawUser && token) {
        authState.user = JSON.parse(rawUser);
        authState.token = token;
      }
    } catch (e) {
      console.warn('Could not parse stored auth session:', e);
      clearSession();
    }
  }

  function setSession(token, user) {
    authState.token = token;
    authState.user = user;
    try {
      localStorage.setItem(STORAGE_KEY_TOKEN, token);
      localStorage.setItem(STORAGE_KEY_USER, JSON.stringify(user));
    } catch (e) {
      console.warn('Storage save failed:', e);
    }
    notifyListeners();
  }

  function clearSession() {
    authState.token = null;
    authState.user = null;
    try {
      localStorage.removeItem(STORAGE_KEY_TOKEN);
      localStorage.removeItem(STORAGE_KEY_USER);
    } catch (e) {
      console.warn('Storage clear failed:', e);
    }
    notifyListeners();
  }

  function notifyListeners() {
    authState.listeners.forEach(fn => {
      try { fn(authState.user); } catch (e) { console.error('Auth listener error:', e); }
    });
  }

  // Preload session from storage on module execution
  loadPersistedSession();

  // Helper to generate initials from name
  function getInitials(name) {
    if (!name) return 'SF';
    const parts = name.trim().split(/\s+/);
    if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
  }

  const auth = {
    getUser: () => authState.user,
    getToken: () => authState.token,
    isAuthenticated: () => !!authState.user && !!authState.token,
    getInitials: () => getInitials(authState.user ? authState.user.name : ''),
    getDemoPersonas: () => DEMO_PERSONAS,

    hasRole: (role) => authState.user && authState.user.role === role,
    isAdmin: () => authState.user && authState.user.role === 'ADMIN',
    isOperator: () => authState.user && (authState.user.role === 'OPERATOR' || authState.user.role === 'ADMIN'),
    isAccountant: () => authState.user && (authState.user.role === 'ACCOUNTANT' || authState.user.role === 'ADMIN'),

    onAuthChange: (fn) => {
      if (typeof fn === 'function') {
        authState.listeners.push(fn);
        fn(authState.user);
      }
    },

    login: async (email, password) => {
      const cleanEmail = (email || '').trim().toLowerCase();
      const cleanPass = (password || '').trim();

      if (!cleanEmail || !cleanPass) {
        throw new Error('Please enter both your email address and password');
      }

      let user = null;
      let token = null;

      const { api } = window.SmartFulfill || {};
      if (api && api.auth) {
        try {
          const response = await api.auth.login({ email: cleanEmail, password: cleanPass });
          if (response && response.token && response.user) {
            user = response.user;
            token = response.token;
          }
        } catch (err) {
          console.warn('Backend login endpoint check encountered:', err);
        }
      }

      if (!user) {
        throw new Error('Invalid email or password. Authentication failed.');
      }

      setSession(token, user);
      return user;
    },

    quickSwitch: async (email, password) => {
      try {
        const user = await auth.login(email, password);
        const dropdown1 = document.getElementById('user-dropdown-menu');
        const dropdown2 = document.getElementById('landing-user-dropdown');
        if (dropdown1) dropdown1.style.display = 'none';
        if (dropdown2) dropdown2.style.display = 'none';

        if (window.SmartFulfillApp && window.SmartFulfillApp.onAuthUpdated) {
          window.SmartFulfillApp.onAuthUpdated(user);
        }
        if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
          window.SmartFulfillApp.toast(`Switched profile to ${user.name} (${user.role}) <i class="fa-solid fa-leaf"></i>`);
        }
      } catch (err) {
        if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
          window.SmartFulfillApp.toast(err.message || 'Profile switch failed', true);
        } else {
          alert(err.message || 'Profile switch failed');
        }
      }
    },

    logout: () => {
      clearSession();
      const dropdown1 = document.getElementById('user-dropdown-menu');
      const dropdown2 = document.getElementById('landing-user-dropdown');
      if (dropdown1) dropdown1.style.display = 'none';
      if (dropdown2) dropdown2.style.display = 'none';

      if (window.SmartFulfillApp && window.SmartFulfillApp.onAuthUpdated) {
        window.SmartFulfillApp.onAuthUpdated(null);
      }
      if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
        window.SmartFulfillApp.toast('Logged out successfully from SmartFulfill Workstation');
      }
    },

    openLoginModal: (preferredRole = 'admin') => {
      const modal = document.getElementById('login-modal');
      const emailInput = document.getElementById('login-email');
      const passInput = document.getElementById('login-password');
      const errorAlert = document.getElementById('login-error-alert');
      
      if (errorAlert) errorAlert.style.display = 'none';

      const persona = DEMO_PERSONAS[preferredRole] || DEMO_PERSONAS.admin;
      if (emailInput && passInput) {
        emailInput.value = persona.email;
        passInput.value = persona.password;
      }

      // Update active chip
      const chips = document.querySelectorAll('.odoo-role-chip');
      chips.forEach(chip => {
        chip.classList.toggle('active', chip.dataset.role === preferredRole);
      });

      if (modal) {
        modal.style.display = 'flex';
        modal.classList.add('fade-in');
      }
    },

    closeLoginModal: () => {
      const modal = document.getElementById('login-modal');
      if (modal) modal.style.display = 'none';
    },

    initLoginUI: (onSuccessCallback) => {
      const loginModal = document.getElementById('login-modal');
      const loginForm = document.getElementById('login-form');
      const emailInput = document.getElementById('login-email');
      const passInput = document.getElementById('login-password');
      const togglePwdBtn = document.getElementById('btn-toggle-pwd');
      const submitBtn = document.getElementById('btn-login-submit');
      const errorAlert = document.getElementById('login-error-alert');
      const errorMsg = document.getElementById('login-error-msg');
      const closeBtn = document.getElementById('btn-close-signin');
      const resetLink = document.getElementById('link-reset-password');
      const noAccountLink = document.getElementById('link-no-account');
      const roleChips = document.querySelectorAll('.odoo-role-chip, .demo-role-btn');

      const showError = (message) => {
        if (errorAlert && errorMsg) {
          errorMsg.textContent = message;
          errorAlert.style.display = 'flex';
          errorAlert.classList.remove('shake');
          void errorAlert.offsetWidth; // trigger reflow
          errorAlert.classList.add('shake');
        }
      };

      const clearError = () => {
        if (errorAlert) errorAlert.style.display = 'none';
      };

      // Wire Role Selector Chips
      roleChips.forEach(chip => {
        chip.onclick = () => {
          roleChips.forEach(c => c.classList.remove('active'));
          chip.classList.add('active');

          const email = chip.dataset.email;
          const pass = chip.dataset.pass;
          if (emailInput) emailInput.value = email;
          if (passInput) passInput.value = pass;
          clearError();
        };
      });

      // Wire Show/Hide Password Toggle
      if (togglePwdBtn && passInput) {
        togglePwdBtn.onclick = () => {
          const isPwd = passInput.type === 'password';
          passInput.type = isPwd ? 'text' : 'password';
          togglePwdBtn.classList.toggle('active', !isPwd);
          togglePwdBtn.title = isPwd ? 'Hide password' : 'Show password';
        };
      }

      // Close modal button
      if (closeBtn) {
        closeBtn.onclick = () => auth.closeLoginModal();
      }

      // Close on backdrop click outside card
      if (loginModal) {
        loginModal.onclick = (e) => {
          if (e.target === loginModal) {
            auth.closeLoginModal();
          }
        };
      }

      // Reset password hint
      if (resetLink) {
        resetLink.onclick = (e) => {
          e.preventDefault();
          if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
            window.SmartFulfillApp.toast('Reset link: Demo credentials are password123');
          } else {
            alert('Demo credentials are: password123');
          }
        };
      }

      // No account link hint
      if (noAccountLink) {
        noAccountLink.onclick = (e) => {
          e.preventDefault();
          if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
            window.SmartFulfillApp.toast('Select any demo role profile above for instant 1-click access.');
          }
        };
      }

      // Wire Form Submit
      if (loginForm) {
        loginForm.onsubmit = async (e) => {
          e.preventDefault();
          clearError();

          const email = (emailInput?.value || '').trim();
          const pass = (passInput?.value || '').trim();

          if (!email) {
            showError('Please enter your email address.');
            emailInput?.focus();
            return;
          }
          if (!pass) {
            showError('Please enter your password.');
            passInput?.focus();
            return;
          }

          // Show loading state
          if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.classList.add('loading');
            const spinner = submitBtn.querySelector('.btn-spinner');
            const btnText = submitBtn.querySelector('.btn-text');
            if (spinner) spinner.style.display = 'inline-block';
            if (btnText) btnText.textContent = 'SIGNING IN...';
          }

          try {
            const user = await auth.login(email, pass);
            auth.closeLoginModal();
            if (window.SmartFulfillApp && window.SmartFulfillApp.toast) {
              window.SmartFulfillApp.toast(`Welcome back, ${user.name}! Access Granted (${user.role}).`);
            }
            if (onSuccessCallback) onSuccessCallback(user);
          } catch (err) {
            showError(err.message || 'Authentication failed. Please verify email and password.');
          } finally {
            if (submitBtn) {
              submitBtn.disabled = false;
              submitBtn.classList.remove('loading');
              const spinner = submitBtn.querySelector('.btn-spinner');
              const btnText = submitBtn.querySelector('.btn-text');
              if (spinner) spinner.style.display = 'none';
              if (btnText) btnText.textContent = 'SIGN IN';
            }
          }
        };
      }
    }
  };

  window.SmartFulfillAuth = auth;
})(window);
