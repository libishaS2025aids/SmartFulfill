// SmartFulfill Autonomous Warehouse Client API
(function (window) {
  'use strict';

  const BASE_URL = '';

  async function request(endpoint, options = {}) {
    const url = `${BASE_URL}${endpoint}`;
    const token = localStorage.getItem('smartfulfill_token');
    const headers = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
      ...(options.headers || {})
    };

    try {
      const response = await fetch(url, { ...options, headers });
      if (!response.ok) {
        let errMessage = `HTTP error ${response.status}`;
        try {
          const errData = await response.json();
          if (errData && errData.message) errMessage = errData.message;
        } catch (_) {}
        throw new Error(errMessage);
      }
      if (response.status === 204) return null;
      const data = await response.json();
      return data.data !== undefined ? data.data : data;
    } catch (err) {
      console.error(`API Error on ${url}:`, err);
      throw err;
    }
  }

  const api = {
    // Auth & Users
    auth: {
      login: (credentials) => request('/api/auth/login', { method: 'POST', body: JSON.stringify(credentials) }),
      getProfile: (email) => request(`/api/auth/me?email=${encodeURIComponent(email || 'admin@smartfulfill.com')}`)
    },

    // Dashboard
    dashboard: {
      getSummary: () => request('/api/dashboard/summary')
    },

    // Inventory
    inventory: {
      getAll: () => request('/api/inventory'),
      getLowStock: () => request('/api/inventory/low-stock'),
      getByProduct: (productId) => request(`/api/inventory/product/${productId}`),
      getByBin: (binId) => request(`/api/inventory/bin/${binId}`),
      adjustStock: (adjustment) => request('/api/inventory/adjust', { method: 'POST', body: JSON.stringify(adjustment) })
    },

    // Products
    products: {
      getAll: (search) => request(search ? `/api/products?search=${encodeURIComponent(search)}` : '/api/products'),
      getLowStock: () => request('/api/products/low-stock'),
      create: (product) => request('/api/products', { method: 'POST', body: JSON.stringify(product) }),
      delete: (id) => request(`/api/products/${id}`, { method: 'DELETE' })
    },

    // Warehouse Bins
    warehouse: {
      getAllBins: () => request('/api/warehouse/bins'),
      getBinById: (id) => request(`/api/warehouse/bins/${id}`),
      getBinDetails: (id) => request(`/api/warehouse/bins/${id}/details`),
      deleteBin: (id) => request(`/api/warehouse/bins/${id}`, { method: 'DELETE' })
    },

    // AMR Fleet
    amrs: {
      getAll: (status) => request(status ? `/api/amrs?status=${encodeURIComponent(status)}` : '/api/amrs'),
      getById: (id) => request(`/api/amrs/${id}`),
      getBestAvailable: () => request('/api/amrs/best-available'),
      create: (amr) => request('/api/amrs', { method: 'POST', body: JSON.stringify(amr) }),
      delete: (id) => request(`/api/amrs/${id}`, { method: 'DELETE' }),
      updateStatus: (id, status) => request(`/api/amrs/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
      updateBattery: (id, batteryPercentage) => request(`/api/amrs/${id}/battery`, { method: 'PUT', body: JSON.stringify({ batteryPercentage }) }),
      updateLocation: (id, location) => request(`/api/amrs/${id}/location`, { method: 'PUT', body: JSON.stringify({ location }) })
    },

    // Pick Orders
    orders: {
      getAll: (status) => request(status ? `/api/orders?status=${encodeURIComponent(status)}` : '/api/orders'),
      getById: (id) => request(`/api/orders/${id}`),
      create: (order) => request('/api/orders', { method: 'POST', body: JSON.stringify(order) }),
      assignAmr: (orderId, amrId) => request(`/api/orders/${orderId}/assign/${amrId}`, { method: 'POST' }),
      autoAssign: (orderId) => request(`/api/orders/${orderId}/auto-assign`, { method: 'POST' }),
      simulate: (orderId) => request(`/api/orders/${orderId}/simulate`, { method: 'POST' }),
      complete: (orderId) => request(`/api/orders/${orderId}/complete`, { method: 'POST' }),
      cancel: (orderId) => request(`/api/orders/${orderId}/cancel`, { method: 'POST' })
    },

    // Purchasing
    purchases: {
      getAll: () => request('/api/purchases'),
      getById: (id) => request(`/api/purchases/${id}`),
      create: (po) => request('/api/purchases', { method: 'POST', body: JSON.stringify(po) }),
      receive: (id) => request(`/api/purchases/${id}/receive`, { method: 'POST' })
    },

    // Merchants & Vendors
    merchants: {
      getAll: (search) => request(search ? `/api/merchants?search=${encodeURIComponent(search)}` : '/api/merchants'),
      getDetails: (id) => request(`/api/merchants/${id}/details`),
      delete: (id) => request(`/api/merchants/${id}`, { method: 'DELETE' })
    },
    vendors: {
      getAll: (search) => request(search ? `/api/vendors?search=${encodeURIComponent(search)}` : '/api/vendors'),
      getDetails: (id) => request(`/api/vendors/${id}/details`),
      delete: (id) => request(`/api/vendors/${id}`, { method: 'DELETE' })
    },

    // Invoices & Bills
    invoices: {
      getAll: () => request('/api/invoices'),
      getById: (id) => request(`/api/invoices/${id}`),
      create: (invoice) => request('/api/invoices', { method: 'POST', body: JSON.stringify(invoice) }),
      generateForPickOrder: (orderId) => request(`/api/invoices/generate/${orderId}`, { method: 'POST' }),
      issue: (id) => request(`/api/invoices/${id}/issue`, { method: 'PUT' }),
      delete: (id) => request(`/api/invoices/${id}`, { method: 'DELETE' })
    },
    bills: {
      getAll: () => request('/api/bills')
    },

    // Payments & Accounting
    payments: {
      getAll: (type) => request(type ? `/api/payments?type=${encodeURIComponent(type)}` : '/api/payments'),
      process: (payment) => request('/api/payments', { method: 'POST', body: JSON.stringify(payment) }),
      delete: (id) => request(`/api/payments/${id}`, { method: 'DELETE' })
    },
    accounting: {
      getAccounts: () => request('/api/accounting/accounts'),
      getTransactions: () => request('/api/accounting/transactions'),
      getRecentTransactions: () => request('/api/accounting/transactions/recent'),
      recordTransaction: (tx) => request('/api/accounting/transactions', { method: 'POST', body: JSON.stringify(tx) })
    },

    // Budgets & Reports
    budgets: {
      getAll: (month) => request(month ? `/api/budgets?month=${encodeURIComponent(month)}` : '/api/budgets')
    },
    reports: {
      getProfitLoss: (start, end) => {
        let q = '';
        if (start && end) q = `?startDate=${start}&endDate=${end}`;
        return request(`/api/reports/profit-loss${q}`);
      },
      getBalanceSheet: () => request('/api/reports/balance-sheet'),
      getInventoryValuation: () => request('/api/reports/inventory-valuation'),
      getRobotPerformance: () => request('/api/reports/robot-performance')
    },

    // Audit Logs
    audit: {
      getRecentLogs: () => request('/api/audit/logs')
    }
  };

  window.SmartFulfill = { api };
})(window);
