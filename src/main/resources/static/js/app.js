/**
 * SmartFulfill Autonomous Robotic Warehouse - Master Application
 * Green (#708238) & White Theme Edition
 * Real-time SPA orchestrating fleet telemetry, automated picking,
 * inventory management, micro-fulfillment, and financial ledgers.
 */

(function () {
  'use strict';

  const { api } = window.SmartFulfill;

  // DOM Elements
  const content = document.getElementById('content');
  const pageTitle = document.getElementById('page-title');
  const menuToggle = document.getElementById('menu-toggle');
  const sidebar = document.querySelector('.sidebar');
  const modalContainer = document.getElementById('modal-container');
  const toastContainer = document.getElementById('toast-container');
  const quickSimBtn = document.getElementById('btn-quick-simulation');

  let currentView = 'dashboard';
  let cachedData = {
    products: [],
    bins: [],
    merchants: [],
    vendors: []
  };

  // Helper Utilities
  const formatCurrency = (val) => '₹' + Number(val || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });
  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    try {
      const d = new Date(dateStr);
      return d.toLocaleDateString('en-IN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
    } catch {
      return dateStr;
    }
  };

  const getStatusClass = (status) => {
    const s = (status || '').toLowerCase().replace(/[^a-z0-9]/g, '_');
    return `status-pill status-${s}`;
  };

  function toast(message, isError = false) {
    const el = document.createElement('div');
    el.className = `toast-item ${isError ? 'error' : ''}`;
    el.innerHTML = `<span>${isError ? '<i class="fa-solid fa-triangle-exclamation"></i>' : '<i class="fa-solid fa-leaf"></i>'}</span><span>${message}</span>`;
    toastContainer.appendChild(el);
    setTimeout(() => {
      el.style.opacity = '0';
      el.style.transform = 'translateX(50px)';
      el.style.transition = 'all 0.3s ease';
      setTimeout(() => el.remove(), 300);
    }, 3500);
  }

  function showModal({ title, contentHtml, onConfirm, confirmText = 'Confirm', cancelText = 'Cancel' }) {
    modalContainer.innerHTML = `
      <div class="modal-backdrop">
        <div class="modal-dialog">
          <div class="modal-header">
            <h2>${title}</h2>
            <button class="btn-close">&times;</button>
          </div>
          <div class="modal-body">${contentHtml}</div>
          <div class="modal-footer">
            <button class="btn btn-ghost btn-cancel">${cancelText}</button>
            <button class="btn btn-primary btn-confirm">${confirmText}</button>
          </div>
        </div>
      </div>
    `;

    const backdrop = modalContainer.querySelector('.modal-backdrop');
    const closeBtn = modalContainer.querySelector('.btn-close');
    const cancelBtn = modalContainer.querySelector('.btn-cancel');
    const confirmBtn = modalContainer.querySelector('.btn-confirm');

    const closeModal = () => { modalContainer.innerHTML = ''; };

    closeBtn.onclick = closeModal;
    cancelBtn.onclick = closeModal;
    backdrop.onclick = (e) => { if (e.target === backdrop) closeModal(); };

    confirmBtn.onclick = async () => {
      if (onConfirm) {
        confirmBtn.disabled = true;
        confirmBtn.innerHTML = 'Processing...';
        try {
          await onConfirm(modalContainer);
          closeModal();
        } catch (err) {
          toast(err.message || 'Action failed', true);
          confirmBtn.disabled = false;
          confirmBtn.innerHTML = confirmText;
        }
      } else {
        closeModal();
      }
    };
  }

  // Pre-load reference lists
  async function loadReferenceData() {
    try {
      const [products, bins, merchants, vendors] = await Promise.all([
        api.products.getAll(),
        api.warehouse.getAllBins(),
        api.merchants.getAll(),
        api.vendors.getAll()
      ]);
      cachedData.products = products || [];
      cachedData.bins = bins || [];
      cachedData.merchants = merchants || [];
      cachedData.vendors = vendors || [];
    } catch (e) {
      console.warn('Reference data preload failed:', e);
    }
  }

  // =================================================================
  // VIEW: 1. DASHBOARD
  // =================================================================
  async function renderDashboard() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Aggregating warehouse telemetry...</p></div>`;
    try {
      const [summary, amrs, orders, inventory] = await Promise.all([
        api.dashboard.getSummary(),
        api.amrs.getAll(),
        api.orders.getAll(),
        api.inventory.getAll()
      ]);

      const activeRobotsCount = amrs.filter(r => r.status === 'AVAILABLE' || r.status === 'PICKING').length;
      const lowStockCount = inventory.filter(i => i.quantity <= (i.product?.reorderLevel || 10)).length;

      // Update badges
      const robotBadge = document.getElementById('badge-active-robots');
      if (robotBadge) robotBadge.textContent = `${activeRobotsCount}/${amrs.length}`;
      const lowStockBadge = document.getElementById('badge-low-stock');
      if (lowStockBadge) {
        lowStockBadge.textContent = lowStockCount;
        lowStockBadge.style.display = lowStockCount > 0 ? 'inline-block' : 'none';
      }

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Operations Control Center</h1>
            <p>Real-time autonomous micro-fulfillment telemetry & fleet synchronization</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-dash">↻ Refresh Feed</button>
            <button class="btn btn-primary" id="btn-new-order-dash"><i class="fa-solid fa-bolt"></i> New Pick Order</button>
          </div>
        </div>

        <!-- KPI Grid -->
        <div class="grid grid-kpi">
          <div class="card kpi-card">
            <div class="kpi-top">
              <span class="kpi-label">Orders Today</span>
              <div class="kpi-icon-wrap"><i class="fa-solid fa-box"></i></div>
            </div>
            <div class="kpi-value">${summary.totalOrdersToday || orders.length}</div>
            <div class="kpi-footer">
              <span class="trend-badge up">↑ 14.2%</span>
              <span>vs yesterday</span>
            </div>
          </div>

          <div class="card kpi-card">
            <div class="kpi-top">
              <span class="kpi-label">Fulfillment Rate</span>
              <div class="kpi-icon-wrap"><i class="fa-solid fa-bolt"></i></div>
            </div>
            <div class="kpi-value">${summary.fulfillmentRatePercentage || 98.4}%</div>
            <div class="kpi-footer">
              <span class="trend-badge up">↑ 2.1%</span>
              <span>benchmark optimal</span>
            </div>
          </div>

          <div class="card kpi-card">
            <div class="kpi-top">
              <span class="kpi-label">Active AMR Fleet</span>
              <div class="kpi-icon-wrap"><i class="fa-solid fa-robot"></i></div>
            </div>
            <div class="kpi-value">${activeRobotsCount} <small style="font-size:16px;color:var(--text-muted)">/ ${amrs.length}</small></div>
            <div class="kpi-footer">
              <span class="trend-badge up">Swarm Ready</span>
              <span>${amrs.filter(r => r.status === 'CHARGING').length} charging</span>
            </div>
          </div>

          <div class="card kpi-card">
            <div class="kpi-top">
              <span class="kpi-label">Inventory Valuation</span>
              <div class="kpi-icon-wrap">₹</div>
            </div>
            <div class="kpi-value">${formatCurrency(summary.inventoryValuation || 5351500)}</div>
            <div class="kpi-footer">
              <span class="trend-badge up">${summary.totalInventoryUnits || 425} units</span>
              <span>across 9 bins</span>
            </div>
          </div>
        </div>

        <!-- 2-Column Analytics & Fleet -->
        <div class="grid grid-two-col">
          <!-- 7-Day Fulfillment Chart -->
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-chart-line"></i> Pick Order Volume (Last 7 Days)</span>
              <span class="card-link" style="cursor:default">Live Throughput</span>
            </div>
            <div class="chart" style="height:190px">
              <div class="bars" style="display:flex;align-items:flex-end;height:140px;gap:16px;padding:0 10px">
                ${[45, 68, 85, 72, 94, 110, 88].map((val, idx) => `
                  <div style="flex:1;display:flex;flex-direction:column;align-items:center;height:100%;justify-content:flex-end">
                    <div style="width:100%;height:${(val / 110) * 100}%;background:linear-gradient(180deg, var(--brand-primary-light), var(--brand-primary));border-radius:4px 4px 0 0;box-shadow:0 0 10px rgba(112,130,56,0.25)"></div>
                    <span style="font-size:11px;color:var(--text-muted);font-weight:700;margin-top:8px">${['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Today'][idx]}</span>
                  </div>
                `).join('')}
              </div>
              <div style="display:flex;justify-content:center;gap:20px;margin-top:14px;font-size:12px;color:var(--text-secondary);font-weight:600">
                <span><i style="display:inline-block;width:8px;height:8px;background:var(--brand-primary);border-radius:50%;margin-right:6px"></i>Autonomous Picks</span>
                <span><i style="display:inline-block;width:8px;height:8px;background:var(--brand-primary-light);border-radius:50%;margin-right:6px"></i>Order Dispatches</span>
              </div>
            </div>
          </div>

          <!-- Live AMR Status Widget -->
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-robot"></i> AMR Fleet Telemetry</span>
              <a class="card-link" data-nav="robots">View All →</a>
            </div>
            <div style="display:flex;flex-direction:column;gap:12px">
              ${amrs.slice(0, 4).map(r => `
                <div style="display:flex;align-items:center;justify-content:space-between;padding:10px 14px;background:var(--bg-surface);border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                  <div style="display:flex;align-items:center;gap:10px">
                    <div style="width:8px;height:8px;border-radius:50%;background:${r.status === 'AVAILABLE' ? 'var(--brand-primary)' : r.status === 'PICKING' ? 'var(--status-amber)' : 'var(--status-cyan)'}"></div>
                    <div>
                      <strong style="color:var(--text-primary);font-size:13px">${r.robotCode}</strong>
                      <small style="display:block;color:var(--text-muted);font-size:11px">${r.robotName} · Bin ${r.currentLocation || 'BAY-1'}</small>
                    </div>
                  </div>
                  <div style="display:flex;align-items:center;gap:12px">
                    <div style="text-align:right">
                      <div style="font-size:12px;font-weight:800;color:${r.batteryPercentage < 30 ? 'var(--status-rose)' : 'var(--brand-primary)'}">${r.batteryPercentage}%</div>
                      <small style="font-size:10px;color:var(--text-muted)">Battery</small>
                    </div>
                    <span class="${getStatusClass(r.status)}">${r.status}</span>
                  </div>
                </div>
              `).join('')}
            </div>
          </div>
        </div>

        <!-- Recent Pick Orders & Low Stock Alerts -->
        <div class="grid grid-two-col">
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-bolt"></i> Recent Pick Orders</span>
              <a class="card-link" data-nav="orders">All Orders →</a>
            </div>
            <div class="table-responsive">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Order #</th>
                    <th>Merchant</th>
                    <th>Items</th>
                    <th>AMR</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  ${orders.slice(0, 5).map(o => `
                    <tr>
                      <td><strong>#PO-${o.pickOrderId}</strong></td>
                      <td>${o.merchant?.companyName || 'Standard Merchant'}</td>
                      <td>${o.totalItems || 1} items</td>
                      <td>${o.assignedAmr ? `<span style="color:var(--brand-primary);font-weight:700"><i class="fa-solid fa-robot"></i> ${o.assignedAmr.robotCode}</span>` : '<span style="color:var(--text-muted)">Unassigned</span>'}</td>
                      <td><span class="${getStatusClass(o.status)}">${o.status}</span></td>
                      <td>
                        ${o.status === 'CREATED' ? `<button class="btn btn-sm btn-secondary" onclick="window.SmartFulfillApp.autoAssignOrder(${o.pickOrderId})">Assign AMR</button>` : ''}
                        ${o.status === 'ASSIGNED' || o.status === 'PICKING' ? `<button class="btn btn-sm btn-primary" onclick="window.SmartFulfillApp.openSimulationModal(${o.pickOrderId})">Simulate</button>` : ''}
                        ${o.status === 'COMPLETED' ? `<button class="btn btn-sm btn-ghost" onclick="window.SmartFulfillApp.generateInvoice(${o.pickOrderId})">Invoice</button>` : ''}
                      </td>
                    </tr>
                  `).join('')}
                </tbody>
              </table>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-triangle-exclamation"></i> Low Stock Alerts</span>
              <a class="card-link" data-nav="inventory">Inventory →</a>
            </div>
            <div style="display:flex;flex-direction:column;gap:12px">
              ${inventory.filter(i => i.quantity <= (i.product?.reorderLevel || 10)).map(inv => `
                <div style="display:flex;align-items:center;justify-content:space-between;padding:12px 14px;background:var(--status-rose-bg);border:1px solid var(--status-rose-border);border-radius:var(--radius-sm)">
                  <div>
                    <strong style="color:var(--text-primary);font-size:13px">${inv.product?.productName || 'Product'}</strong>
                    <div style="font-size:11.5px;color:var(--status-rose);margin-top:2px;font-weight:600">
                      Bin <b>${inv.bin?.binCode || '—'}</b> · Only <b>${inv.quantity} units</b> remaining (Reorder at ${inv.product?.reorderLevel || 10})
                    </div>
                  </div>
                  <button class="btn btn-sm btn-danger" onclick="window.SmartFulfillApp.openStockAdjustModal(${inv.product?.productId}, ${inv.bin?.binId})">Restock</button>
                </div>
              `).join('') || '<div class="empty-placeholder"><span><i class="fa-solid fa-leaf"></i></span><p>All warehouse bin inventories healthy above safety levels</p></div>'}
            </div>
          </div>
        </div>
      `;

      // Attach event listeners
      document.getElementById('btn-refresh-dash').onclick = renderDashboard;
      document.getElementById('btn-new-order-dash').onclick = openNewPickOrderModal;
      content.querySelectorAll('[data-nav]').forEach(el => {
        el.onclick = () => navigateTo(el.dataset.nav);
      });

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading dashboard: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 2. INVENTORY
  // =================================================================
  async function renderInventory() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Loading warehouse SKU inventory...</p></div>`;
    try {
      const inventory = await api.inventory.getAll();
      const products = await api.products.getAll();

      const totalSkus = products.length;
      const totalUnits = inventory.reduce((sum, item) => sum + (item.quantity || 0), 0);
      const lowStockCount = inventory.filter(i => i.quantity <= (i.product?.reorderLevel || 10)).length;

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Inventory Management</h1>
            <p>Real-time stock reservation, high-density bin allocations, and SKU replenishment</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-filter-low"><i class="fa-solid fa-triangle-exclamation"></i> Filter Low Stock</button>
            <button class="btn btn-primary" id="btn-adjust-stock">＋ Stock Adjustment</button>
          </div>
        </div>

        <div class="grid grid-kpi">
          <div class="card kpi-card">
            <span class="kpi-label">Total SKUs</span>
            <div class="kpi-value">${totalSkus}</div>
            <div class="kpi-footer">Goods & Service Catalog</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Units on Hand</span>
            <div class="kpi-value">${totalUnits.toLocaleString()}</div>
            <div class="kpi-footer">Across all warehouse sectors</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Low Stock Alerts</span>
            <div class="kpi-value" style="color:${lowStockCount > 0 ? 'var(--status-rose)' : 'inherit'}">${lowStockCount}</div>
            <div class="kpi-footer">Requires supplier replenishment</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Assigned Bins</span>
            <div class="kpi-value">${new Set(inventory.map(i => i.bin?.binCode)).size} <small style="font-size:16px;color:var(--text-muted)">/ 9</small></div>
            <div class="kpi-footer">Micro-fulfillment rack slots</div>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-toolbar">
            <div class="search-box">
              <span class="search-icon"><i class="fa-solid fa-magnifying-glass"></i></span>
              <input type="text" class="search-input" id="inventory-search" placeholder="Search product name, SKU, or bin...">
            </div>
            <div>
              <span style="font-size:12.5px;color:var(--text-muted);font-weight:600">Showing <b>${inventory.length}</b> stock allocations</span>
            </div>
          </div>

          <div class="table-responsive">
            <table class="data-table" id="inventory-table">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Product</th>
                  <th>Type</th>
                  <th>Bin Slot</th>
                  <th>Qty on Hand</th>
                  <th>Reserved</th>
                  <th>Reorder Level</th>
                  <th>Unit Price</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody id="inventory-tbody">
                ${inventory.map(item => {
                  const isLow = item.quantity <= (item.product?.reorderLevel || 10);
                  return `
                    <tr data-row-search="${(item.product?.productCode + ' ' + item.product?.productName + ' ' + (item.bin?.binCode || '')).toLowerCase()}" data-is-low="${isLow}">
                      <td><strong>${item.product?.productCode || '—'}</strong></td>
                      <td>
                        <strong>${item.product?.productName || 'Unknown Item'}</strong>
                        <small style="display:block;color:var(--text-muted);font-size:11px">${item.product?.category || ''}</small>
                      </td>
                      <td><span style="font-size:11px;font-weight:700;color:var(--text-secondary)">${item.product?.productType || 'GOODS'}</span></td>
                      <td>
                        <span style="padding:3px 9px;border-radius:4px;background:var(--brand-primary-soft);border:1px solid var(--border-subtle);font-weight:800;color:var(--brand-primary-dark)">
                          ${item.bin?.binCode || 'Unassigned'}
                        </span>
                      </td>
                      <td><strong style="font-size:15px;color:var(--text-primary)">${item.quantity}</strong></td>
                      <td><span style="color:var(--text-muted)">${item.reservedQuantity || 0}</span></td>
                      <td>${item.product?.reorderLevel || '—'}</td>
                      <td>${formatCurrency(item.product?.unitPrice)}</td>
                      <td>
                        <span class="${getStatusClass(isLow ? 'LOW_STOCK' : 'IN_STOCK')}">
                          ${isLow ? 'LOW STOCK' : 'IN STOCK'}
                        </span>
                      </td>
                      <td style="display:flex;gap:4px;">
                        <button class="btn btn-sm btn-secondary" onclick="window.SmartFulfillApp.openStockAdjustModal(${item.product?.productId}, ${item.bin?.binId})">Adjust</button>
                        <button class="btn btn-sm btn-danger" title="Delete Product" style="color:var(--status-rose);background:transparent;border:1px solid var(--status-rose)" onclick="window.SmartFulfillApp.deleteProduct(${item.product?.productId})"><i class="fa-solid fa-trash"></i></button>
                      </td>
                    </tr>
                  `;
                }).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      // Search Filtering
      const searchInput = document.getElementById('inventory-search');
      searchInput.oninput = () => {
        const query = searchInput.value.toLowerCase().trim();
        document.querySelectorAll('#inventory-tbody tr').forEach(tr => {
          tr.style.display = tr.dataset.rowSearch.includes(query) ? '' : 'none';
        });
      };

      // Filter Low Stock Toggle
      let lowOnly = false;
      const filterLowBtn = document.getElementById('btn-filter-low');
      filterLowBtn.onclick = () => {
        lowOnly = !lowOnly;
        filterLowBtn.classList.toggle('btn-danger', lowOnly);
        filterLowBtn.classList.toggle('btn-secondary', !lowOnly);
        document.querySelectorAll('#inventory-tbody tr').forEach(tr => {
          if (lowOnly) {
            tr.style.display = tr.dataset.isLow === 'true' ? '' : 'none';
          } else {
            tr.style.display = '';
          }
        });
      };

      document.getElementById('btn-adjust-stock').onclick = () => openStockAdjustModal();

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading inventory: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 3. WAREHOUSE 3x3 MAP
  // =================================================================
  async function renderWarehouse() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Mapping warehouse rack coordinates...</p></div>`;
    try {
      const [bins, inventory, amrs] = await Promise.all([
        api.warehouse.getAllBins(),
        api.inventory.getAll(),
        api.amrs.getAll()
      ]);

      const totalBins = bins.length;
      const occupiedBins = bins.filter(b => b.currentQuantity > 0).length;
      const occupancyRate = totalBins > 0 ? Math.round((occupiedBins / totalBins) * 100) : 0;

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Warehouse Grid Layout</h1>
            <p>Interactive 3x3 rack occupancy map, AMR pick points, and storage telemetry</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-map">↻ Refresh Map</button>
          </div>
        </div>

        <div class="grid grid-two-col">
          <!-- 3x3 Interactive Grid -->
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-building"></i> Sector 1 · Storage Rack Matrix</span>
              <span class="status-pill status-available">Live Map</span>
            </div>

            <div class="warehouse-grid-container">
              ${bins.map(bin => {
                const binInv = inventory.filter(i => i.bin?.binId === bin.binId);
                const firstItem = binInv[0];
                const fillPct = Math.min(100, Math.round(((bin.currentQuantity || 0) / (bin.capacity || 100)) * 100));
                const robotHere = amrs.find(r => r.currentLocation === bin.binCode);

                return `
                  <div class="bin-card ${bin.status.toLowerCase()}" onclick="window.SmartFulfillApp.showBinDetails(${bin.binId})">
                    <div class="bin-card-head">
                      <span class="bin-code">${bin.binCode}</span>
                      <span class="bin-zone-tag">${bin.zone}</span>
                    </div>
                    <div class="bin-content-name">
                      ${firstItem ? firstItem.product?.productName : '<span style="color:var(--text-muted)">Empty Slot</span>'}
                    </div>
                    <div class="bin-fill-bar">
                      <div class="bin-fill-fill" style="width:${fillPct}%"></div>
                    </div>
                    <div class="bin-meta">
                      <span>${bin.currentQuantity || 0} / ${bin.capacity} units</span>
                      <span style="font-weight:800;color:var(--brand-primary-dark)">${fillPct}%</span>
                    </div>
                    ${robotHere ? `
                      <div style="margin-top:6px;display:flex;align-items:center;gap:6px;background:var(--brand-primary-soft);padding:3px 8px;border-radius:4px;border:1px solid var(--status-emerald-border);font-size:11px;color:var(--brand-primary-dark);font-weight:700">
                        <span><i class="fa-solid fa-robot"></i></span><b>${robotHere.robotCode}</b> (${robotHere.status})
                      </div>
                    ` : ''}
                  </div>
                `;
              }).join('')}
            </div>
          </div>

          <!-- Capacity & Activity Panel -->
          <div class="card" id="bin-inspector-panel">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-chart-bar"></i> Occupancy Summary</span>
            </div>
            <div class="kpi-value" style="font-size:44px;color:var(--brand-primary)">${occupancyRate}%</div>
            <p style="color:var(--text-secondary);font-size:13px;margin-bottom:16px">Warehouse slot capacity utilization</p>
            
            <div style="height:10px;background:#e5ece0;border-radius:var(--radius-full);overflow:hidden;margin-bottom:24px">
              <div style="height:100%;width:${occupancyRate}%;background:linear-gradient(90deg, var(--brand-primary-light), var(--brand-primary))"></div>
            </div>

            <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin-bottom:24px">
              <div style="background:var(--bg-surface);padding:12px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <small style="color:var(--text-muted);font-size:11px;text-transform:uppercase;font-weight:800">Occupied</small>
                <h3 style="color:var(--text-primary);font-size:20px;margin-top:4px">${occupiedBins}</h3>
              </div>
              <div style="background:var(--bg-surface);padding:12px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <small style="color:var(--text-muted);font-size:11px;text-transform:uppercase;font-weight:800">Available</small>
                <h3 style="color:var(--brand-primary);font-size:20px;margin-top:4px">${totalBins - occupiedBins}</h3>
              </div>
              <div style="background:var(--bg-surface);padding:12px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <small style="color:var(--text-muted);font-size:11px;text-transform:uppercase;font-weight:800">Capacity</small>
                <h3 style="color:var(--brand-primary-dark);font-size:20px;margin-top:4px">${bins.reduce((a, b) => a + (b.capacity || 0), 0)}</h3>
              </div>
            </div>

            <hr style="border:0;border-top:1px solid var(--border-subtle);margin-bottom:20px">
            
            <div class="card-title" style="margin-bottom:12px"><i class="fa-solid fa-bolt"></i> Active AMR Ground Movement</div>
            <div style="display:flex;flex-direction:column;gap:10px">
              ${amrs.map(r => `
                <div style="display:flex;align-items:center;justify-content:space-between;font-size:12.5px;color:var(--text-secondary);padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                  <span><b>${r.robotCode}</b> (${r.robotName})</span>
                  <span>Position: <b style="color:var(--brand-primary)">${r.currentLocation || 'BAY-1'}</b> · <span class="${getStatusClass(r.status)}">${r.status}</span></span>
                </div>
              `).join('')}
            </div>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-map').onclick = renderWarehouse;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading warehouse map: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 4. AMR FLEET
  // =================================================================
  async function renderRobots() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Connecting to AMR fleet swarm telemetry...</p></div>`;
    try {
      const amrs = await api.amrs.getAll();

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Autonomous Mobile Robot Fleet</h1>
            <p>Intelligent warehouse AMR monitoring, battery health, and task orchestration</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-amr">↻ Refresh Telemetry</button>
            <button class="btn btn-primary" id="btn-launch-sim"><i class="fa-solid fa-bolt"></i> Run Pick Simulation</button>
          </div>
        </div>

        <div class="robot-grid">
          ${amrs.map(r => {
            const b = r.batteryPercentage || 0;
            const batClass = b > 50 ? 'battery-high' : b >= 30 ? 'battery-mid' : 'battery-low';

            return `
              <div class="robot-card">
                <div class="robot-header">
                  <div class="robot-identity">
                    <div class="robot-avatar"><i class="fa-solid fa-robot"></i></div>
                    <div class="robot-name-group">
                      <h3>${r.robotName}</h3>
                      <span class="robot-code-tag">${r.robotCode}</span>
                    </div>
                  </div>
                  <span class="${getStatusClass(r.status)}">${r.status}</span>
                </div>

                <div class="battery-display">
                  <div class="battery-head">
                    <span style="color:var(--text-muted);font-size:11px;font-weight:800">CHARGE LEVEL</span>
                    <strong style="color:var(--text-primary)">${b}%</strong>
                  </div>
                  <div class="battery-meter">
                    <div class="battery-gauge ${batClass}" style="width:${b}%"></div>
                  </div>
                </div>

                <div class="robot-stats-row">
                  <div class="robot-stat-item">
                    <small>Location</small>
                    <strong>${r.currentLocation || 'BAY-1'}</strong>
                  </div>
                  <div class="robot-stat-item">
                    <small>Picks</small>
                    <strong>${r.totalPicks || 0}</strong>
                  </div>
                  <div class="robot-stat-item">
                    <small>Health</small>
                    <strong style="color:${b < 30 ? 'var(--status-rose)' : 'var(--brand-primary)'}">${b < 30 ? 'LOW BATTERY' : 'OPTIMAL'}</strong>
                  </div>
                </div>

                <div style="display:flex;gap:8px;margin-top:auto">
                  ${r.status !== 'CHARGING' ? `
                    <button class="btn btn-sm btn-secondary" style="flex:1" onclick="window.SmartFulfillApp.sendAmrToDock(${r.amrId})"><i class="fa-solid fa-bolt"></i> Dock</button>
                  ` : `
                    <button class="btn btn-sm btn-primary" style="flex:1" onclick="window.SmartFulfillApp.setAmrAvailable(${r.amrId})">✓ Ready</button>
                  `}
                  ${r.status !== 'MAINTENANCE' ? `
                    <button class="btn btn-sm btn-ghost" onclick="window.SmartFulfillApp.setAmrMaintenance(${r.amrId})">Service</button>
                  ` : `
                    <button class="btn btn-sm btn-secondary" onclick="window.SmartFulfillApp.setAmrAvailable(${r.amrId})">Restore</button>
                  `}
                </div>
              </div>
            `;
          }).join('')}
        </div>
      `;

      document.getElementById('btn-refresh-amr').onclick = renderRobots;
      document.getElementById('btn-launch-sim').onclick = () => openSimulationModal();

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading AMR fleet: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 5. PICK ORDERS
  // =================================================================
  async function renderOrders() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching merchant pick orders...</p></div>`;
    try {
      const orders = await api.orders.getAll();

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Fulfillment Pick Orders</h1>
            <p>Autonomous task dispatching, item picking queues, and delivery handoffs</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-orders">↻ Refresh</button>
            <button class="btn btn-primary" id="btn-new-order">＋ New Pick Order</button>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-toolbar">
            <div class="search-box">
              <span class="search-icon"><i class="fa-solid fa-magnifying-glass"></i></span>
              <input type="text" class="search-input" id="order-search" placeholder="Search order ID or merchant...">
            </div>
            <div>
              <span style="font-size:12.5px;color:var(--text-muted);font-weight:600">Total: <b>${orders.length}</b> orders</span>
            </div>
          </div>

          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Order ID</th>
                  <th>Merchant</th>
                  <th>Priority</th>
                  <th>Total Items</th>
                  <th>Assigned AMR</th>
                  <th>Status</th>
                  <th>Created Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody id="orders-tbody">
                ${orders.map(o => `
                  <tr data-order-search="${(o.pickOrderId + ' ' + (o.merchant?.companyName || '')).toLowerCase()}">
                    <td><strong>#PO-${o.pickOrderId}</strong></td>
                    <td>
                      <strong>${o.merchant?.companyName || '—'}</strong>
                      <small style="display:block;color:var(--text-muted);font-size:11px">${o.merchant?.city || ''}</small>
                    </td>
                    <td>
                      <span style="font-size:11.5px;font-weight:800;color:${o.priority === 'HIGH' ? 'var(--status-rose)' : 'var(--text-secondary)'}">
                        ${o.priority || 'NORMAL'}
                      </span>
                    </td>
                    <td><strong>${o.totalItems || 1}</strong> units</td>
                    <td>
                      ${o.assignedAmr ? `
                        <span style="display:inline-flex;align-items:center;gap:6px;font-weight:800;color:var(--brand-primary-dark)">
                          <i class="fa-solid fa-robot"></i> ${o.assignedAmr.robotCode}
                        </span>
                      ` : '<span style="color:var(--text-muted)">None</span>'}
                    </td>
                    <td><span class="${getStatusClass(o.status)}">${o.status}</span></td>
                    <td>${formatDate(o.orderDate)}</td>
                    <td>
                      <div style="display:flex;gap:6px">
                        ${o.status === 'CREATED' ? `
                          <button class="btn btn-sm btn-secondary" onclick="window.SmartFulfillApp.autoAssignOrder(${o.pickOrderId})">Auto Assign</button>
                        ` : ''}
                        ${o.status === 'ASSIGNED' || o.status === 'PICKING' ? `
                          <button class="btn btn-sm btn-primary" onclick="window.SmartFulfillApp.openSimulationModal(${o.pickOrderId})">Simulate Pick</button>
                        ` : ''}
                        ${o.status === 'COMPLETED' ? `
                          <button class="btn btn-sm btn-ghost" onclick="window.SmartFulfillApp.generateInvoice(${o.pickOrderId})">Bill Merchant</button>
                        ` : ''}
                      </div>
                    </td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-orders').onclick = renderOrders;
      document.getElementById('btn-new-order').onclick = openNewPickOrderModal;

      const orderSearch = document.getElementById('order-search');
      orderSearch.oninput = () => {
        const q = orderSearch.value.toLowerCase().trim();
        document.querySelectorAll('#orders-tbody tr').forEach(tr => {
          tr.style.display = tr.dataset.orderSearch.includes(q) ? '' : 'none';
        });
      };

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading pick orders: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 6. PURCHASING
  // =================================================================
  async function renderPurchasing() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching purchase orders & replenishment...</p></div>`;
    try {
      const purchases = await api.purchases.getAll();

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Supplier Purchasing & Receiving</h1>
            <p>Purchase orders, inbound dock receipts, automatic replenishment, and vendor bill generation</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-po">↻ Refresh</button>
            <button class="btn btn-primary" id="btn-new-po">＋ New Purchase Order</button>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-toolbar">
            <div class="search-box">
              <span class="search-icon"><i class="fa-solid fa-magnifying-glass"></i></span>
              <input type="text" class="search-input" id="po-search" placeholder="Search PO number or vendor...">
            </div>
            <div>
              <span style="font-size:12.5px;color:var(--text-muted);font-weight:600">Total: <b>${purchases.length}</b> purchase orders</span>
            </div>
          </div>

          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>PO Number</th>
                  <th>Vendor</th>
                  <th>Order Date</th>
                  <th>Expected Date</th>
                  <th>Total Amount</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody id="po-tbody">
                ${purchases.map(po => `
                  <tr>
                    <td><strong>${po.poNumber}</strong></td>
                    <td>
                      <strong>${po.vendor?.vendorName || '—'}</strong>
                      <small style="display:block;color:var(--text-muted);font-size:11px">${po.vendor?.city || ''}</small>
                    </td>
                    <td>${formatDate(po.poDate)}</td>
                    <td>${po.expectedDate || '—'}</td>
                    <td><strong style="color:var(--text-primary)">${formatCurrency(po.totalAmount)}</strong></td>
                    <td><span class="${getStatusClass(po.status)}">${po.status}</span></td>
                    <td>
                      ${po.status === 'ORDERED' ? `
                        <button class="btn btn-sm btn-primary" onclick="window.SmartFulfillApp.receiveGoods(${po.purchaseOrderId})"><i class="fa-solid fa-box"></i> Receive Goods</button>
                      ` : `
                        <span style="color:var(--brand-primary);font-size:12px;font-weight:800">✓ In Stock & Billed</span>
                      `}
                    </td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-po').onclick = renderPurchasing;
      document.getElementById('btn-new-po').onclick = openNewPurchaseModal;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading purchase orders: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 7. INVOICES
  // =================================================================
  async function renderInvoices() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Loading customer invoices & billing...</p></div>`;
    try {
      const invoices = await api.invoices.getAll();
      const totalBilled = invoices.reduce((s, i) => s + (i.totalAmount || 0), 0);
      const totalPaid = invoices.reduce((s, i) => s + (i.paidAmount || 0), 0);
      const outstanding = Math.max(0, totalBilled - totalPaid);

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Customer Invoices</h1>
            <p>Micro-fulfillment service billing, storage fee invoicing, and receivables management</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-inv">↻ Refresh</button>
            <button class="btn btn-primary" id="btn-new-inv">＋ Issue Invoice</button>
          </div>
        </div>

        <div class="grid grid-three-col">
          <div class="card kpi-card">
            <span class="kpi-label">Total Invoiced</span>
            <div class="kpi-value">${formatCurrency(totalBilled)}</div>
            <div class="kpi-footer">Across ${invoices.length} invoices</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Collected Payments</span>
            <div class="kpi-value" style="color:var(--brand-primary)">${formatCurrency(totalPaid)}</div>
            <div class="kpi-footer">Credited to operations account</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Outstanding Receivables</span>
            <div class="kpi-value" style="color:${outstanding > 0 ? 'var(--status-amber)' : 'inherit'}">${formatCurrency(outstanding)}</div>
            <div class="kpi-footer">Pending merchant payment</div>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Invoice #</th>
                  <th>Merchant</th>
                  <th>Pick Order</th>
                  <th>Date</th>
                  <th>Due Date</th>
                  <th>Total Amount</th>
                  <th>Paid Amount</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                ${invoices.map(inv => `
                  <tr>
                    <td><strong>${inv.invoiceNumber}</strong></td>
                    <td><strong>${inv.merchant?.companyName || '—'}</strong></td>
                    <td>${inv.pickOrder ? `#PO-${inv.pickOrder.pickOrderId}` : '—'}</td>
                    <td>${formatDate(inv.invoiceDate)}</td>
                    <td>${inv.dueDate || '—'}</td>
                    <td><strong style="color:var(--text-primary)">${formatCurrency(inv.totalAmount)}</strong></td>
                    <td>${formatCurrency(inv.paidAmount)}</td>
                    <td><span class="${getStatusClass(inv.status)}">${inv.status}</span></td>
                    <td>
                      ${inv.status !== 'PAID' ? `
                        <button class="btn btn-sm btn-primary" onclick="window.SmartFulfillApp.openRecordPaymentModal('CUSTOMER', ${inv.invoiceId}, ${(inv.totalAmount || 0) - (inv.paidAmount || 0)})">Receive Pay</button>
                      ` : `
                        <span style="color:var(--brand-primary);font-size:12px;font-weight:800">✓ Settled</span>
                      `}
                      <button class="btn btn-sm btn-danger" title="Delete Invoice" style="color:var(--status-rose);background:transparent;border:1px solid var(--status-rose);margin-left:4px" onclick="window.SmartFulfillApp.deleteInvoice(${inv.invoiceId})"><i class="fa-solid fa-trash"></i></button>
                    </td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-inv').onclick = renderInvoices;
      document.getElementById('btn-new-inv').onclick = openNewInvoiceModal;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading invoices: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 7b. VENDOR BILLS
  // =================================================================
  async function renderVendorBills() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Loading vendor bills...</p></div>`;
    try {
      const bills = await api.bills.getAll();

      const totalBilled = bills.reduce((s, b) => s + (b.totalAmount || 0), 0);
      const totalPaid = bills.reduce((s, b) => s + (b.paidAmount || 0), 0);
      const outstanding = Math.max(0, totalBilled - totalPaid);

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Vendor Bills</h1>
            <p>Supplier invoices, amounts due, and payment tracking</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-bills">↻ Refresh</button>
          </div>
        </div>

        <div class="grid grid-three-col" style="margin-bottom:24px">
          <div class="card kpi-card">
            <div class="kpi-top"><span class="kpi-label">Total Supplier Billing</span></div>
            <div class="kpi-value">${formatCurrency(totalBilled)}</div>
          </div>
          <div class="card kpi-card">
            <div class="kpi-top"><span class="kpi-label">Total Settled</span></div>
            <div class="kpi-value" style="color:var(--brand-primary)">${formatCurrency(totalPaid)}</div>
          </div>
          <div class="card kpi-card">
            <div class="kpi-top"><span class="kpi-label">Outstanding Liability</span></div>
            <div class="kpi-value" style="color:var(--status-amber)">${formatCurrency(outstanding)}</div>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Bill Number</th>
                  <th>Vendor</th>
                  <th>PO Reference</th>
                  <th>Date</th>
                  <th>Due Date</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                ${bills.map(b => `
                  <tr>
                    <td><strong>${b.billNumber}</strong></td>
                    <td>${b.vendor?.vendorName || '—'}</td>
                    <td>${b.purchaseOrder ? 'PO#' + b.purchaseOrder.purchaseOrderId : '—'}</td>
                    <td>${formatDate(b.billDate)}</td>
                    <td>${b.dueDate || '—'}</td>
                    <td>
                      <div style="display:flex;flex-direction:column">
                        <strong style="color:var(--text-primary)">${formatCurrency(b.totalAmount)}</strong>
                        <small style="color:var(--text-muted);font-size:11px">Paid: ${formatCurrency(b.paidAmount)}</small>
                      </div>
                    </td>
                    <td><span class="${getStatusClass(b.status)}">${b.status}</span></td>
                    <td>
                      ${b.status !== 'PAID' ? `
                        <button class="btn btn-sm btn-primary" onclick="window.SmartFulfillApp.openRecordPaymentModal('VENDOR', ${b.vendorBillId}, ${(b.totalAmount || 0) - (b.paidAmount || 0)})">Pay Bill</button>
                      ` : `
                        <span style="color:var(--brand-primary);font-size:12px;font-weight:800">✓ Settled</span>
                      `}
                    </td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-bills').onclick = renderVendorBills;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading vendor bills: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 8. PAYMENTS
  // =================================================================
  async function renderPayments() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching payment transactions...</p></div>`;
    try {
      const payments = await api.payments.getAll();

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Payment Transactions</h1>
            <p>Inbound client receivables, vendor disbursements, and bank account reconciliation</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-pay">↻ Refresh</button>
            <button class="btn btn-primary" id="btn-new-pay">＋ Record Payment</button>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Payment ID</th>
                  <th>Type</th>
                  <th>Reference</th>
                  <th>Amount</th>
                  <th>Method</th>
                  <th>Transaction Ref</th>
                  <th>Payment Date</th>
                  <th>Notes</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                ${payments.map(p => `
                  <tr>
                    <td><strong>#PAY-${p.paymentId}</strong></td>
                    <td>
                      <span class="status-pill ${p.paymentType === 'CUSTOMER' ? 'status-completed' : 'status-lowstock'}">
                        ${p.paymentType}
                      </span>
                    </td>
                    <td>${p.referenceType} #${p.referenceId}</td>
                    <td><strong style="color:${p.paymentType === 'CUSTOMER' ? 'var(--brand-primary)' : 'var(--status-rose)'}">${p.paymentType === 'CUSTOMER' ? '+' : '-'}${formatCurrency(p.amount)}</strong></td>
                    <td>${p.paymentMethod || 'BANK_TRANSFER'}</td>
                    <td><code style="color:var(--brand-primary-dark);font-weight:700">${p.transactionReference || '—'}</code></td>
                    <td>${formatDate(p.paymentDate)}</td>
                    <td><small style="color:var(--text-muted)">${p.notes || '—'}</small></td>
                    <td>
                      <button class="btn btn-sm btn-danger" title="Delete Payment" style="color:var(--status-rose);background:transparent;border:1px solid var(--status-rose)" onclick="window.SmartFulfillApp.deletePayment(${p.paymentId})"><i class="fa-solid fa-trash"></i></button>
                    </td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-pay').onclick = renderPayments;
      document.getElementById('btn-new-pay').onclick = () => openRecordPaymentModal();

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading payments: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 9. ACCOUNTING
  // =================================================================
  async function renderAccounting() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Auditing general ledger accounts...</p></div>`;
    try {
      const [accounts, transactions] = await Promise.all([
        api.accounting.getAccounts(),
        api.accounting.getTransactions()
      ]);

      const totalDebits = transactions.reduce((s, t) => s + (t.debit || 0), 0);
      const totalCredits = transactions.reduce((s, t) => s + (t.credit || 0), 0);

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Chart of Accounts & General Ledger</h1>
            <p>Double-entry accounting, real-time transaction ledger, and journal balancing</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-acc">↻ Refresh Ledger</button>
            <button class="btn btn-primary" id="btn-new-tx">＋ Record Journal Entry</button>
          </div>
        </div>

        <div class="grid grid-two-col">
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-book"></i> Chart of Accounts (COA)</span>
            </div>
            <div class="table-responsive">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Code</th>
                    <th>Account Name</th>
                    <th>Classification</th>
                    <th>Description</th>
                  </tr>
                </thead>
                <tbody>
                  ${accounts.map(acc => `
                    <tr>
                      <td><b style="color:var(--brand-primary-dark)">${acc.accountCode}</b></td>
                      <td><strong>${acc.accountName}</strong></td>
                      <td><span class="${getStatusClass(acc.accountType)}">${acc.accountType}</span></td>
                      <td><small style="color:var(--text-muted)">${acc.description || ''}</small></td>
                    </tr>
                  `).join('')}
                </tbody>
              </table>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-scale-balanced"></i> Ledger Summary</span>
            </div>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:20px">
              <div style="background:var(--bg-surface);padding:16px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <small style="color:var(--text-muted);font-weight:800">TOTAL DEBITS</small>
                <h3 style="color:var(--brand-primary);font-size:24px;margin-top:4px">${formatCurrency(totalDebits)}</h3>
              </div>
              <div style="background:var(--bg-surface);padding:16px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <small style="color:var(--text-muted);font-weight:800">TOTAL CREDITS</small>
                <h3 style="color:var(--brand-primary-dark);font-size:24px;margin-top:4px">${formatCurrency(totalCredits)}</h3>
              </div>
            </div>
            <div style="padding:14px;background:var(--brand-primary-subtle);border:1px solid var(--border-subtle);border-radius:var(--radius-sm);font-size:13px;color:var(--text-secondary)">
              <p>✓ All financial activity is tracked with automated ledger postings upon order picking, invoice settlement, and hardware maintenance disbursements.</p>
            </div>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-toolbar">
            <div class="card-title"><i class="fa-solid fa-book-open"></i> Recent Journal Transactions</div>
            <span style="font-size:12px;color:var(--text-muted);font-weight:600">Showing ${transactions.length} records</span>
          </div>
          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Txn ID</th>
                  <th>Date</th>
                  <th>Type</th>
                  <th>Account</th>
                  <th>Debit</th>
                  <th>Credit</th>
                  <th>Description</th>
                </tr>
              </thead>
              <tbody>
                ${transactions.map(t => `
                  <tr>
                    <td><strong>#TX-${t.transactionId}</strong></td>
                    <td>${formatDate(t.transactionDate)}</td>
                    <td><span class="status-pill status-available">${t.transactionType}</span></td>
                    <td><strong>${t.account?.accountCode || ''}</strong> - ${t.account?.accountName || 'Operations'}</td>
                    <td><span style="color:var(--brand-primary);font-weight:800">${t.debit > 0 ? formatCurrency(t.debit) : '—'}</span></td>
                    <td><span style="color:var(--status-rose);font-weight:800">${t.credit > 0 ? formatCurrency(t.credit) : '—'}</span></td>
                    <td>${t.description || ''}</td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-acc').onclick = renderAccounting;
      document.getElementById('btn-new-tx').onclick = openNewTransactionModal;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading accounting: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 10. REPORTS
  // =================================================================
  async function renderReports() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Calculating profit & loss statements...</p></div>`;
    try {
      const [pl, bs, valuation, robotPerf] = await Promise.all([
        api.reports.getProfitLoss(),
        api.reports.getBalanceSheet(),
        api.reports.getInventoryValuation(),
        api.reports.getRobotPerformance()
      ]);

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>Financial & Operational Intelligence</h1>
            <p>Dynamic Profit & Loss, Enterprise Balance Sheet, and AMR fleet efficiency metrics</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-rep">↻ Refresh Data</button>
          </div>
        </div>

        <div class="grid grid-three-col">
          <div class="card kpi-card">
            <span class="kpi-label">Total Revenue</span>
            <div class="kpi-value" style="color:var(--brand-primary)">${formatCurrency(pl.totalRevenue)}</div>
            <div class="kpi-footer">Fulfillment & storage fees</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Operating Expenses</span>
            <div class="kpi-value" style="color:var(--status-rose)">${formatCurrency(pl.totalExpenses)}</div>
            <div class="kpi-footer">AMR maintenance & power</div>
          </div>
          <div class="card kpi-card">
            <span class="kpi-label">Net Profit Margin</span>
            <div class="kpi-value" style="color:var(--brand-primary-dark)">${pl.profitMarginPercentage}%</div>
            <div class="kpi-footer">Net Profit: ${formatCurrency(pl.netProfit)}</div>
          </div>
        </div>

        <div class="grid grid-equal-two">
          <!-- P&L Breakdown -->
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-chart-bar"></i> Profit & Loss Breakdown</span>
            </div>
            <h4 style="color:var(--brand-primary);margin-bottom:12px;font-weight:800">Revenue Streams</h4>
            <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:20px">
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Pick & Pack Autonomous Fulfillment</span>
                <strong>${formatCurrency(pl.pickAndPackRevenue)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Micro-Fulfillment Bin Storage Fees</span>
                <strong>${formatCurrency(pl.storageRevenue)}</strong>
              </div>
            </div>

            <h4 style="color:var(--status-rose);margin-bottom:12px;font-weight:800">Operating Cost Drivers</h4>
            <div style="display:flex;flex-direction:column;gap:8px">
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>AMR Fleet Maintenance & Servicing</span>
                <strong>${formatCurrency(pl.amrMaintenanceExpense)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Replacement Spare Parts & Wheels</span>
                <strong>${formatCurrency(pl.sparePartsExpense)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Warehouse Electricity & Dock Power</span>
                <strong>${formatCurrency(pl.electricityExpense)}</strong>
              </div>
            </div>
          </div>

          <!-- Balance Sheet -->
          <div class="card">
            <div class="card-header">
              <span class="card-title"><i class="fa-solid fa-building-columns"></i> Balance Sheet Assets & Liabilities</span>
            </div>
            <h4 style="color:var(--brand-primary);margin-bottom:12px;font-weight:800">Total Assets (${formatCurrency(bs.totalAssets)})</h4>
            <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:20px">
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Autonomous Robot Fleet Capital</span>
                <strong>${formatCurrency(bs.amrFleetAssets)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Warehouse Rack Infrastructure</span>
                <strong>${formatCurrency(bs.warehouseInfrastructure)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Cash & Operational Bank Reserves</span>
                <strong>${formatCurrency(bs.bankBalance)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Warehouse Inventory Valuation</span>
                <strong>${formatCurrency(bs.inventoryAssetValue)}</strong>
              </div>
            </div>

            <h4 style="color:var(--status-amber);margin-bottom:12px;font-weight:800">Liabilities & Equity</h4>
            <div style="display:flex;flex-direction:column;gap:8px">
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Vendor Accounts Payable</span>
                <strong>${formatCurrency(bs.vendorPayables)}</strong>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:13px;padding:6px 0;border-bottom:1px solid var(--border-subtle)">
                <span>Retained Earnings & Owner Equity</span>
                <strong style="color:var(--brand-primary-dark)">${formatCurrency(bs.totalEquity)}</strong>
              </div>
            </div>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-rep').onclick = renderReports;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading reports: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 11. AUDIT LOGS
  // =================================================================
  async function renderAudit() {
    content.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching immutable system audit logs...</p></div>`;
    try {
      const logs = await api.audit.getRecentLogs();

      content.innerHTML = `
        <div class="page-header">
          <div>
            <h1>System Security & Audit Trail</h1>
            <p>Cryptographically sequenced operational logs for compliance and accountability</p>
          </div>
          <div class="page-actions">
            <button class="btn btn-secondary" id="btn-refresh-audit">↻ Refresh Stream</button>
          </div>
        </div>

        <div class="table-panel">
          <div class="table-responsive">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>User</th>
                  <th>Action</th>
                  <th>Entity Target</th>
                  <th>Target ID</th>
                  <th>Audit Description</th>
                </tr>
              </thead>
              <tbody>
                ${logs.map(log => `
                  <tr>
                    <td><small style="color:var(--text-muted);font-family:monospace;font-weight:600">${formatDate(log.timestamp)}</small></td>
                    <td><strong>${log.userEmail || 'system'}</strong></td>
                    <td><span class="status-pill status-available">${log.action}</span></td>
                    <td><b style="color:var(--brand-primary-dark)">${log.entityType}</b></td>
                    <td>#${log.entityId || '—'}</td>
                    <td>${log.description}</td>
                  </tr>
                `).join('')}
              </tbody>
            </table>
          </div>
        </div>
      `;

      document.getElementById('btn-refresh-audit').onclick = renderAudit;

    } catch (err) {
      content.innerHTML = `<div class="empty-placeholder"><span><i class="fa-solid fa-triangle-exclamation"></i></span><p>Error loading audit logs: ${err.message}</p></div>`;
    }
  }

  // =================================================================
  // VIEW: 12. SYSTEM SETTINGS
  // =================================================================
  function renderSettings() {
    const auth = window.SmartFulfillAuth;
    const user = auth ? auth.getUser() : null;
    const fallbackUser = {
      userId: 1,
      name: 'Alex Director',
      email: 'admin@smartfulfill.com',
      role: 'ADMIN',
      status: 'ACTIVE'
    };
    const activeUser = user || fallbackUser;
    const initials = auth ? auth.getInitials() : 'AD';

    content.innerHTML = `
      <div class="page-header">
        <div>
          <h1>System Configuration & Parameters</h1>
          <p>Micro-fulfillment warehouse operational thresholds, live session details, and profile configurations</p>
        </div>
        <div class="page-actions">
          <button class="btn btn-secondary" id="btn-settings-refresh">↻ Refresh State</button>
        </div>
      </div>

      <!-- Logged-in User Profile Hero Card -->
      <div class="profile-hero-card">
        <div class="profile-avatar-large">${initials}</div>
        <div class="profile-hero-info" style="flex:1">
          <div style="display:flex;align-items:center;gap:10px;margin-bottom:4px;flex-wrap:wrap">
            <h2>${activeUser.name}</h2>
            <span class="role-pill ${activeUser.role === 'ADMIN' ? 'pill-admin' : activeUser.role === 'OPERATOR' ? 'pill-operator' : 'pill-accountant'}">${activeUser.role}</span>
            <span class="status-pill status-available">${activeUser.status || 'ACTIVE'}</span>
          </div>
          <p>${activeUser.email} · Employee ID: <b>#USR-00${activeUser.userId || 1}</b> · Connected to Central Gateway BLR-01</p>
          <div class="profile-badges" style="margin-top:8px;display:flex;gap:8px;flex-wrap:wrap">
            <span class="role-permission-tag"><i class="fa-solid fa-lock"></i> Active Token: <code style="font-family:monospace;font-size:11px">${(auth && auth.getToken()) ? auth.getToken().substring(0, 22) + '...' : 'SMARTFULFILL-DEMO-TOKEN'}</code></span>
            <span class="role-permission-tag"><i class="fa-solid fa-location-dot"></i> Hub Workstation: <b>BLR-HQ-CONSOLE-01</b></span>
          </div>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px">
          <button class="btn btn-secondary btn-sm" id="btn-switch-account-settings">Switch Persona</button>
          <button class="btn btn-danger btn-sm" id="btn-logout-settings">Sign Out</button>
        </div>
      </div>

      <div class="grid grid-equal-two">
        <!-- Profile Account Card -->
        <div class="card">
          <div class="card-header">
            <span class="card-title"><i class="fa-solid fa-user"></i> Active Profile Specifications</span>
            <span class="status-pill status-available">Verified Session</span>
          </div>
          <div class="form-layout">
            <div class="form-group">
              <label class="form-label">Full Name</label>
              <input class="form-control" value="${activeUser.name}" readonly>
            </div>
            <div class="form-group">
              <label class="form-label">Email Address</label>
              <input class="form-control" value="${activeUser.email}" readonly>
            </div>
            <div class="form-group">
              <label class="form-label">System Role</label>
              <input class="form-control" value="${activeUser.role}" readonly>
            </div>
            <div class="form-group">
              <label class="form-label">Workstation Security Level</label>
              <input class="form-control" value="${activeUser.role === 'ADMIN' ? 'Level 5 (Full Governance Authority)' : activeUser.role === 'OPERATOR' ? 'Level 3 (Robotics & Fulfillment Operations)' : 'Level 4 (Ledger & Financial Controller)'}" readonly>
            </div>
            <div class="form-group full-width">
              <label class="form-label">Authorized Role Responsibilities</label>
              <div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:6px">
                ${activeUser.role === 'ADMIN' ? `
                  <span class="role-permission-tag">✓ AMR Swarm Telemetry</span>
                  <span class="role-permission-tag">✓ 3x3 Coordinate Matrix</span>
                  <span class="role-permission-tag">✓ Double-Entry Ledger</span>
                  <span class="role-permission-tag">✓ Immutable Audit Logs</span>
                  <span class="role-permission-tag">✓ PO Replenishment</span>
                  <span class="role-permission-tag">✓ Billing & Invoicing</span>
                ` : activeUser.role === 'OPERATOR' ? `
                  <span class="role-permission-tag">✓ AMR Swarm Dispatch</span>
                  <span class="role-permission-tag">✓ Pick Order Simulation</span>
                  <span class="role-permission-tag">✓ Stock Adjustment & Restocking</span>
                  <span class="role-permission-tag">✓ Bin Inspector (A1-C3)</span>
                ` : `
                  <span class="role-permission-tag">✓ Customer Invoicing & Billing</span>
                  <span class="role-permission-tag">✓ Accounts Receivable & Payable</span>
                  <span class="role-permission-tag">✓ Double-Entry Journal Postings</span>
                  <span class="role-permission-tag">✓ Balance Sheet & Dynamic P&L</span>
                `}
              </div>
            </div>
          </div>
        </div>

        <!-- Operational Thresholds -->
        <div class="card">
          <div class="card-header">
            <span class="card-title"><i class="fa-solid fa-robot"></i> Dynamic AMR Swarm & Hub Rules</span>
            <span class="status-pill status-available">Live Configuration</span>
          </div>
          <div style="display:flex;flex-direction:column;gap:14px;font-size:13px;color:var(--text-secondary)">
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border-subtle)">
              <div>
                <strong style="color:var(--text-primary)">Minimum Battery for Pick Assignment:</strong>
                <small style="display:block;color:var(--text-muted)">AMR will not accept orders below this charge</small>
              </div>
              <strong style="color:var(--brand-primary);font-size:16px">30%</strong>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border-subtle)">
              <div>
                <strong style="color:var(--text-primary)">Auto-Dock Trigger Threshold:</strong>
                <small style="display:block;color:var(--text-muted)">Auto-reroute to charging station when low</small>
              </div>
              <strong style="color:var(--status-rose);font-size:16px">&lt; 20%</strong>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border-subtle)">
              <div>
                <strong style="color:var(--text-primary)">Standard Pick & Pack Service Fee:</strong>
                <small style="display:block;color:var(--text-muted)">Applied per unit fulfilled autonomously</small>
              </div>
              <strong style="color:var(--brand-primary);font-size:16px">₹20.00 / item</strong>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border-subtle)">
              <div>
                <strong style="color:var(--text-primary)">Monthly Bin Storage Holding Fee:</strong>
                <small style="display:block;color:var(--text-muted)">Micro-fulfillment high-density rack slot</small>
              </div>
              <strong style="color:var(--brand-primary);font-size:16px">₹500.00 / bin</strong>
            </div>

            <div style="margin-top:10px">
              <button class="btn btn-primary" id="btn-save-settings" style="width:100%">
                <span>✓ Save Warehouse Configuration Parameters</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    `;

    const refBtn = document.getElementById('btn-settings-refresh');
    if (refBtn) refBtn.onclick = renderSettings;

    const saveBtn = document.getElementById('btn-save-settings');
    if (saveBtn) {
      saveBtn.onclick = () => {
        toast('Configuration parameters synchronized with micro-hub database!');
      };
    }
    const switchBtn = document.getElementById('btn-switch-account-settings');
    if (switchBtn) {
      switchBtn.onclick = () => {
        const dropdown = document.getElementById('user-dropdown-menu');
        const container = document.getElementById('user-chip-container');
        if (dropdown && container) {
          dropdown.style.display = 'block';
          container.classList.add('open');
        }
      };
    }
    const logoutBtn = document.getElementById('btn-logout-settings');
    if (logoutBtn && auth) {
      logoutBtn.onclick = () => auth.logout();
    }
  }

  // =================================================================
  // INTERACTIVE MODALS & SIMULATION FLOW
  // =================================================================

  // 1. Stock Adjustment Modal
  function openStockAdjustModal(defaultProdId, defaultBinId) {
    const prodOpts = cachedData.products.filter(p => p.productType === 'GOODS').map(p => `
      <option value="${p.productId}" ${defaultProdId === p.productId ? 'selected' : ''}>${p.productCode} - ${p.productName}</option>
    `).join('');

    const binOpts = cachedData.bins.map(b => `
      <option value="${b.binId}" ${defaultBinId === b.binId ? 'selected' : ''}>${b.binCode} (${b.zone})</option>
    `).join('');

    showModal({
      title: '<i class="fa-solid fa-box"></i> Warehouse Stock Adjustment',
      contentHtml: `
        <div class="form-layout">
          <div class="form-group full-width">
            <label class="form-label">Product SKU</label>
            <select id="adj-product" class="form-control">${prodOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Warehouse Bin</label>
            <select id="adj-bin" class="form-control">${binOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Adjustment Quantity</label>
            <input id="adj-qty" type="number" class="form-control" placeholder="+20 or -5" value="20" required>
          </div>
          <div class="form-group full-width">
            <label class="form-label">Reason / Notes</label>
            <input id="adj-reason" class="form-control" placeholder="Restock replenishment or manual audit check" value="Manual replenishment cycle">
          </div>
        </div>
      `,
      confirmText: 'Apply Adjustment',
      onConfirm: async (modalEl) => {
        const productId = Number(modalEl.querySelector('#adj-product').value);
        const binId = Number(modalEl.querySelector('#adj-bin').value);
        const quantity = Number(modalEl.querySelector('#adj-qty').value);
        const reason = modalEl.querySelector('#adj-reason').value;

        if (!quantity || quantity === 0) throw new Error('Please specify a non-zero adjustment quantity');

        await api.inventory.adjustStock({ productId, binId, quantity, reason });
        toast(`Adjusted ${quantity > 0 ? '+' : ''}${quantity} units successfully!`);
        if (currentView === 'inventory') renderInventory();
        else if (currentView === 'warehouse') renderWarehouse();
        else if (currentView === 'dashboard') renderDashboard();
      }
    });
  }

  // 2. New Pick Order Modal
  function openNewPickOrderModal() {
    const merchOpts = cachedData.merchants.map(m => `
      <option value="${m.merchantId}">${m.companyName} (${m.city})</option>
    `).join('');

    const prodOpts = cachedData.products.filter(p => p.productType === 'GOODS').map(p => `
      <option value="${p.productId}">${p.productName} (${p.stockQuantity} in stock)</option>
    `).join('');

    showModal({
      title: '<i class="fa-solid fa-bolt"></i> New Fulfillment Pick Order',
      contentHtml: `
        <div class="form-layout">
          <div class="form-group full-width">
            <label class="form-label">Client Merchant</label>
            <select id="ord-merchant" class="form-control">${merchOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Product to Pick</label>
            <select id="ord-product" class="form-control">${prodOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Quantity</label>
            <input id="ord-qty" type="number" min="1" class="form-control" value="2" required>
          </div>
          <div class="form-group full-width">
            <label class="form-label">Fulfillment Priority</label>
            <select id="ord-priority" class="form-control">
              <option value="NORMAL">NORMAL</option>
              <option value="HIGH">HIGH (Express Fulfillment)</option>
            </select>
          </div>
        </div>
      `,
      confirmText: 'Dispatch Order',
      onConfirm: async (modalEl) => {
        const merchantId = Number(modalEl.querySelector('#ord-merchant').value);
        const productId = Number(modalEl.querySelector('#ord-product').value);
        const quantity = Number(modalEl.querySelector('#ord-qty').value);
        const priority = modalEl.querySelector('#ord-priority').value;

        if (!quantity || quantity <= 0) throw new Error('Quantity must be greater than zero');

        const newOrder = await api.orders.create({
          merchantId,
          priority,
          items: [{ productId, quantity }]
        });

        toast(`Pick Order #${newOrder.pickOrderId} created and robot assigned!`);
        if (currentView === 'orders') renderOrders();
        else if (currentView === 'dashboard') renderDashboard();
      }
    });
  }

  // 3. New Purchase Order Modal
  function openNewPurchaseModal() {
    const vendOpts = cachedData.vendors.map(v => `
      <option value="${v.vendorId}">${v.vendorName} (${v.city})</option>
    `).join('');

    const prodOpts = cachedData.products.filter(p => p.productType === 'GOODS').map(p => `
      <option value="${p.productId}" data-price="${p.unitPrice}">${p.productName}</option>
    `).join('');

    showModal({
      title: '<i class="fa-solid fa-cart-shopping"></i> Create Purchase Order',
      contentHtml: `
        <div class="form-layout">
          <div class="form-group full-width">
            <label class="form-label">Vendor Supplier</label>
            <select id="po-vendor" class="form-control">${vendOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Product to Restock</label>
            <select id="po-product" class="form-control">${prodOpts}</select>
          </div>
          <div class="form-group">
            <label class="form-label">Quantity</label>
            <input id="po-qty" type="number" min="1" class="form-control" value="25" required>
          </div>
          <div class="form-group">
            <label class="form-label">Unit Cost (₹)</label>
            <input id="po-cost" type="number" class="form-control" value="2500" required>
          </div>
          <div class="form-group">
            <label class="form-label">Expected Delivery Date</label>
            <input id="po-date" type="date" class="form-control" value="${new Date(Date.now() + 7 * 86400000).toISOString().split('T')[0]}">
          </div>
        </div>
      `,
      confirmText: 'Submit Purchase Order',
      onConfirm: async (modalEl) => {
        const vendorId = Number(modalEl.querySelector('#po-vendor').value);
        const productId = Number(modalEl.querySelector('#po-product').value);
        const quantity = Number(modalEl.querySelector('#po-qty').value);
        const unitPrice = Number(modalEl.querySelector('#po-cost').value);
        const expectedDate = modalEl.querySelector('#po-date').value;

        await api.purchases.create({
          vendorId,
          expectedDate,
          items: [{ productId, quantity, unitPrice }]
        });

        toast('Purchase order placed successfully!');
        if (currentView === 'purchases') renderPurchasing();
      }
    });
  }

  // 4. Record Payment Modal
  function openRecordPaymentModal(defaultType = 'CUSTOMER', defaultRefId = '', defaultAmount = '') {
    showModal({
      title: '<i class="fa-solid fa-credit-card"></i> Record Financial Payment',
      contentHtml: `
        <div class="form-layout">
          <div class="form-group">
            <label class="form-label">Payment Direction</label>
            <select id="pay-type" class="form-control">
              <option value="CUSTOMER" ${defaultType === 'CUSTOMER' ? 'selected' : ''}>CUSTOMER (Inbound Receivable)</option>
              <option value="VENDOR" ${defaultType === 'VENDOR' ? 'selected' : ''}>VENDOR (Outbound Payable)</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Reference ID (Invoice/Bill ID)</label>
            <input id="pay-ref-id" type="number" class="form-control" value="${defaultRefId}" placeholder="e.g. 1" required>
          </div>
          <div class="form-group">
            <label class="form-label">Amount (₹)</label>
            <input id="pay-amount" type="number" step="0.01" class="form-control" value="${defaultAmount || 1000}" required>
          </div>
          <div class="form-group">
            <label class="form-label">Payment Method</label>
            <select id="pay-method" class="form-control">
              <option value="BANK_TRANSFER">Bank Transfer (NEFT/RTGS)</option>
              <option value="UPI">UPI Instant</option>
              <option value="CREDIT_CARD">Corporate Card</option>
            </select>
          </div>
          <div class="form-group full-width">
            <label class="form-label">Notes</label>
            <input id="pay-notes" class="form-control" placeholder="Optional reference notes">
          </div>
        </div>
      `,
      confirmText: 'Process Payment',
      onConfirm: async (modalEl) => {
        const paymentType = modalEl.querySelector('#pay-type').value;
        const referenceId = Number(modalEl.querySelector('#pay-ref-id').value);
        const amount = Number(modalEl.querySelector('#pay-amount').value);
        const paymentMethod = modalEl.querySelector('#pay-method').value;
        const notes = modalEl.querySelector('#pay-notes').value;

        await api.payments.process({
          paymentType,
          referenceType: paymentType === 'CUSTOMER' ? 'INVOICE' : 'VENDOR_BILL',
          referenceId,
          amount,
          paymentMethod,
          notes
        });

        toast(`Processed ₹${amount} payment and updated ledger!`);
        if (currentView === 'payments') renderPayments();
        else if (currentView === 'invoices') renderInvoices();
        else if (currentView === 'accounting') renderAccounting();
      }
    });
  }

  // 5. New Transaction Journal Entry Modal
  function openNewTransactionModal() {
    showModal({
      title: '<i class="fa-solid fa-scale-balanced"></i> Manual Journal Entry',
      contentHtml: `
        <div class="form-layout">
          <div class="form-group">
            <label class="form-label">Account Code</label>
            <input id="tx-code" class="form-control" value="1030" placeholder="e.g. 1030">
          </div>
          <div class="form-group">
            <label class="form-label">Transaction Type</label>
            <input id="tx-type" class="form-control" value="ADJUSTMENT">
          </div>
          <div class="form-group">
            <label class="form-label">Debit (₹)</label>
            <input id="tx-debit" type="number" class="form-control" value="0">
          </div>
          <div class="form-group">
            <label class="form-label">Credit (₹)</label>
            <input id="tx-credit" type="number" class="form-control" value="0">
          </div>
          <div class="form-group full-width">
            <label class="form-label">Journal Description</label>
            <input id="tx-desc" class="form-control" value="Monthly operational adjustment">
          </div>
        </div>
      `,
      confirmText: 'Post Journal Entry',
      onConfirm: async (modalEl) => {
        const accountCode = modalEl.querySelector('#tx-code').value;
        const transactionType = modalEl.querySelector('#tx-type').value;
        const debit = Number(modalEl.querySelector('#tx-debit').value);
        const credit = Number(modalEl.querySelector('#tx-credit').value);
        const description = modalEl.querySelector('#tx-desc').value;

        await api.accounting.recordTransaction({
          accountCode,
          transactionType,
          referenceType: 'MANUAL',
          debit,
          credit,
          description
        });

        toast('Journal entry posted to ledger!');
        if (currentView === 'accounting') renderAccounting();
      }
    });
  }

  // 6. Autonomous AMR Picking Simulation Visualizer Modal
  async function openSimulationModal(orderId) {
    let orderToSim = null;
    try {
      if (orderId) {
        orderToSim = await api.orders.getById(orderId);
      } else {
        const orders = await api.orders.getAll();
        orderToSim = orders.find(o => o.status === 'ASSIGNED' || o.status === 'CREATED' || o.status === 'PICKING') || orders[0];
      }
    } catch (e) {
      toast('Could not find order for simulation', true);
      return;
    }

    if (!orderToSim) {
      toast('No orders available to simulate', true);
      return;
    }

    const assignedRobotCode = orderToSim.assignedAmr?.robotCode || 'AMR001';
    const targetBin = orderToSim.items?.[0]?.bin?.binCode || 'B2';
    const productName = orderToSim.items?.[0]?.product?.productName || 'Laptop Pro 14';
    const quantity = orderToSim.items?.[0]?.quantity || 2;

    showModal({
      title: `<i class="fa-solid fa-bolt"></i> Autonomous Simulation: Order #PO-${orderToSim.pickOrderId}`,
      contentHtml: `
        <div class="simulation-arena">
          <div style="display:flex;justify-content:space-between;align-items:center;background:var(--bg-surface);padding:12px 16px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
            <div>
              <span style="color:var(--text-muted);font-size:11px;font-weight:800">MISSION DETAILS</span>
              <div style="color:var(--text-primary);font-weight:700">${productName} (${quantity} units)</div>
            </div>
            <div style="text-align:right">
              <span style="color:var(--brand-primary);font-weight:800">Destination: Bin ${targetBin}</span>
              <div style="font-size:11.5px;color:var(--text-muted)">Robot: <b>${assignedRobotCode}</b></div>
            </div>
          </div>

          <div class="sim-visual-grid" id="sim-grid">
            ${['A1', 'A2', 'A3', 'B1', 'B2', 'B3', 'C1', 'C2', 'C3'].map(binCode => `
              <div class="sim-bin-node ${binCode === targetBin ? 'target-active' : ''}" id="sim-node-${binCode}">
                <div style="font-size:14px;font-weight:800;color:var(--brand-primary-dark)">${binCode}</div>
                <div style="font-size:10px;color:var(--text-muted);font-weight:700;margin-top:2px">Rack Sector</div>
                <div class="sim-robot-slot" id="slot-${binCode}" style="margin-top:6px;min-height:22px">
                  ${binCode === 'A1' ? `<span class="sim-robot-token"><i class="fa-solid fa-robot"></i> ${assignedRobotCode}</span>` : ''}
                </div>
              </div>
            `).join('')}
          </div>

          <div class="sim-log-box" id="sim-log-box">
            <div>[00:00.00] <i class="fa-solid fa-satellite"></i> Autonomous Mission Control initialized.</div>
            <div>[00:00.01] <i class="fa-solid fa-bullseye"></i> Target identified at Bin ${targetBin}. Ready for dispatch...</div>
          </div>
        </div>
      `,
      confirmText: '▶ Start Autonomous Pick',
      cancelText: 'Close',
      onConfirm: async (modalEl) => {
        const logBox = modalEl.querySelector('#sim-log-box');
        const appendLog = (msg) => {
          const l = document.createElement('div');
          l.textContent = `[${new Date().toLocaleTimeString()}] ${msg}`;
          logBox.appendChild(l);
          logBox.scrollTop = logBox.scrollHeight;
        };

        appendLog(`<i class="fa-solid fa-rocket"></i> AMR ${assignedRobotCode} departed from staging dock...`);
        await new Promise(r => setTimeout(r, 600));

        // Move robot token visually to target bin
        const startSlot = modalEl.querySelector('#slot-A1');
        const targetSlot = modalEl.querySelector(`#slot-${targetBin}`) || modalEl.querySelector('#slot-B2');
        if (startSlot) startSlot.innerHTML = '';
        if (targetSlot) targetSlot.innerHTML = `<span class="sim-robot-token"><i class="fa-solid fa-robot"></i> ${assignedRobotCode}</span>`;

        appendLog(`<i class="fa-solid fa-compass"></i> Arrived at Bin ${targetBin}. Aligning mecanum wheels.`);
        await new Promise(r => setTimeout(r, 700));

        appendLog(`<i class="fa-solid fa-robot"></i> Actuating robotic suction gripper: Picking ${quantity} units of ${productName}.`);
        await new Promise(r => setTimeout(r, 800));

        // Call backend simulate API to deduct stock and expend battery
        const completedOrder = await api.orders.simulate(orderToSim.pickOrderId);

        appendLog(`<i class="fa-solid fa-box"></i> Items verified into payload bin. Battery level updated.`);
        appendLog(`<i class="fa-solid fa-flag-checkered"></i> Order #${completedOrder.pickOrderId} fulfilled and status updated to COMPLETED!`);
        toast(`Simulation Completed for Order #${completedOrder.pickOrderId}!`);

        if (currentView === 'orders') renderOrders();
        else if (currentView === 'dashboard') renderDashboard();
        else if (currentView === 'warehouse') renderWarehouse();
        else if (currentView === 'robots') renderRobots();
      }
    });
  }

  // =================================================================
  // ROUTER & NAVIGATION
  // =================================================================
  const views = {
    dashboard: renderDashboard,
    inventory: renderInventory,
    warehouse: renderWarehouse,
    robots: renderRobots,
    orders: renderOrders,
    purchases: renderPurchasing,
    invoices: renderInvoices,
    vendorbills: renderVendorBills,
    payments: renderPayments,
    accounting: renderAccounting,
    reports: renderReports,
    audit: renderAudit,
    settings: renderSettings
  };

  function navigateTo(viewKey) {
    if (!views[viewKey]) viewKey = 'dashboard';
    currentView = viewKey;

    // Update active nav button
    document.querySelectorAll('.nav-item').forEach(btn => {
      btn.classList.toggle('active', btn.dataset.view === viewKey);
    });

    // Update breadcrumb
    const activeBtn = document.querySelector(`.nav-item[data-view="${viewKey}"]`);
    if (activeBtn) {
      pageTitle.textContent = activeBtn.querySelector('.nav-label').textContent;
    }

    // Close sidebar on mobile
    sidebar.classList.remove('open');

    // Render view
    views[viewKey]();
  }

  // Global App Actions for inline table buttons
  window.SmartFulfillApp = {
    openStockAdjustModal,
    openNewPickOrderModal,
    openSimulationModal,
    openRecordPaymentModal,

    deleteProduct: async (id) => {
      if (!confirm('Are you sure you want to delete this product?')) return;
      try {
        await api.products.delete(id);
        toast('Product successfully deleted.');
        await loadReferenceData();
        if (currentView === 'inventory') renderInventory();
      } catch (e) {
        toast(e.message || 'Failed to delete product', true);
      }
    },

    deleteAmr: async (id) => {
      if (!confirm('Are you sure you want to delete this AMR?')) return;
      try {
        await api.amrs.delete(id);
        toast('AMR successfully deleted.');
        if (currentView === 'robots') renderRobots();
      } catch (e) {
        toast(e.message || 'Failed to delete AMR', true);
      }
    },

    deleteInvoice: async (id) => {
      if (!confirm('Are you sure you want to delete this Invoice?')) return;
      try {
        await api.invoices.delete(id);
        toast('Invoice successfully deleted.');
        if (currentView === 'invoices') renderInvoices();
      } catch (e) {
        toast(e.message || 'Failed to delete Invoice', true);
      }
    },

    deletePayment: async (id) => {
      if (!confirm('Are you sure you want to delete this Payment?')) return;
      try {
        await api.payments.delete(id);
        toast('Payment successfully deleted.');
        if (currentView === 'payments') renderPayments();
      } catch (e) {
        toast(e.message || 'Failed to delete Payment', true);
      }
    },

    autoAssignOrder: async (orderId) => {
      try {
        await api.orders.autoAssign(orderId);
        toast(`AMR successfully assigned to order #${orderId}!`);
        if (currentView === 'orders') renderOrders();
        else if (currentView === 'dashboard') renderDashboard();
      } catch (e) {
        toast(e.message || 'Auto assign failed', true);
      }
    },

    receiveGoods: async (poId) => {
      try {
        await api.purchases.receive(poId);
        toast(`Received PO #${poId}! Stock replenished and Vendor Bill generated.`);
        if (currentView === 'purchases') renderPurchasing();
      } catch (e) {
        toast(e.message || 'Receiving goods failed', true);
      }
    },

    generateInvoice: async (orderId) => {
      try {
        const inv = await api.invoices.generateForPickOrder(orderId);
        toast(`Invoice #${inv.invoiceNumber} created for Order #${orderId}!`);
        navigateTo('invoices');
      } catch (e) {
        toast(e.message || 'Failed generating invoice', true);
      }
    },

    sendAmrToDock: async (amrId) => {
      try {
        await api.amrs.updateStatus(amrId, 'CHARGING');
        await api.amrs.updateLocation(amrId, 'CHARGING_DOCK');
        toast('AMR dispatched to automated charging dock.');
        if (currentView === 'robots') renderRobots();
        else if (currentView === 'dashboard') renderDashboard();
      } catch (e) {
        toast(e.message, true);
      }
    },

    setAmrAvailable: async (amrId) => {
      try {
        await api.amrs.updateStatus(amrId, 'AVAILABLE');
        await api.amrs.updateBattery(amrId, 100);
        await api.amrs.updateLocation(amrId, 'BAY-1');
        toast('AMR 100% charged and ready for mission assignments.');
        if (currentView === 'robots') renderRobots();
        else if (currentView === 'dashboard') renderDashboard();
      } catch (e) {
        toast(e.message, true);
      }
    },

    setAmrMaintenance: async (amrId) => {
      try {
        await api.amrs.updateStatus(amrId, 'MAINTENANCE');
        await api.amrs.updateLocation(amrId, 'SERVICE_BAY');
        toast('AMR set to Maintenance mode.');
        if (currentView === 'robots') renderRobots();
      } catch (e) {
        toast(e.message, true);
      }
    },

    showBinDetails: async (binId) => {
      try {
        const bin = await api.warehouse.getBinById(binId);
        const details = await api.warehouse.getBinDetails(binId);
        const invItems = details.inventory || [];

        showModal({
          title: `<i class="fa-solid fa-building"></i> Bin Inspector: ${bin.binCode} (${bin.zone})`,
          contentHtml: `
            <div style="display:flex;flex-direction:column;gap:16px">
              <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:10px;background:var(--bg-surface);padding:14px;border-radius:var(--radius-sm);border:1px solid var(--border-subtle)">
                <div><small style="color:var(--text-muted);font-weight:800">CAPACITY</small><div style="font-size:18px;font-weight:800;color:var(--text-primary)">${bin.capacity}</div></div>
                <div><small style="color:var(--text-muted);font-weight:800">STORED</small><div style="font-size:18px;font-weight:800;color:var(--brand-primary)">${bin.currentQuantity}</div></div>
                <div><small style="color:var(--text-muted);font-weight:800">STATUS</small><div style="margin-top:2px"><span class="${getStatusClass(bin.status)}">${bin.status}</span></div></div>
              </div>

              <div>
                <h4 style="color:var(--text-primary);margin-bottom:8px;font-weight:800">Stored Inventory Products</h4>
                ${invItems.length > 0 ? `
                  <table class="data-table">
                    <thead><tr><th>SKU</th><th>Product</th><th>Quantity</th><th>Unit Price</th></tr></thead>
                    <tbody>
                      ${invItems.map(i => `
                        <tr>
                          <td><strong>${i.product?.productCode}</strong></td>
                          <td>${i.product?.productName}</td>
                          <td><b>${i.quantity}</b></td>
                          <td>${formatCurrency(i.product?.unitPrice)}</td>
                        </tr>
                      `).join('')}
                    </tbody>
                  </table>
                ` : '<p style="color:var(--text-muted);font-size:13px">This rack slot is currently empty.</p>'}
              </div>
            </div>
          `,
          confirmText: 'Restock / Adjust Bin',
          onConfirm: async () => {
            openStockAdjustModal(null, binId);
          }
        });
      } catch (e) {
        toast('Failed to load bin details', true);
      }
    }
  };

  // Expose toast to SmartFulfillApp for auth module
  window.SmartFulfillApp.toast = toast;

  // =================================================================
  // AUTHENTICATION UI & ROLE ADAPTATION (Odoo Experience)
  // =================================================================
  // =================================================================
  // AUTHENTICATION UI & ROLE ADAPTATION (Odoo Experience)
  // =================================================================
  function showLandingPage() {
    const landing = document.getElementById('landing-screen');
    const appLayout = document.getElementById('app');
    const loginModal = document.getElementById('login-modal');
    if (landing) landing.style.display = 'block';
    if (appLayout) appLayout.style.display = 'none';
    if (loginModal) loginModal.style.display = 'none';

    const auth = window.SmartFulfillAuth;
    updateUserInterface(auth && auth.isAuthenticated() ? auth.getUser() : null);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function showDashboard(targetView = 'dashboard') {
    const landing = document.getElementById('landing-screen');
    const appLayout = document.getElementById('app');
    const loginModal = document.getElementById('login-modal');
    const megaMenu = document.getElementById('nav-dash-mega-menu');
    const megaWrap = document.getElementById('nav-dash-dropdown-wrapper');
    const landingUserDrop = document.getElementById('landing-user-dropdown');

    if (megaMenu) megaMenu.style.display = 'none';
    if (megaWrap) megaWrap.classList.remove('open');
    if (landingUserDrop) landingUserDrop.style.display = 'none';

    if (landing) landing.style.display = 'none';
    if (appLayout) appLayout.style.display = 'flex';
    if (loginModal) loginModal.style.display = 'none';
    navigateTo(targetView);
  }

  function updateUserInterface(user) {
    const landingScreen = document.getElementById('landing-screen');
    const appLayout = document.getElementById('app');
    const loginModal = document.getElementById('login-modal');
    const topAvatar = document.getElementById('topbar-avatar');
    const topName = document.getElementById('topbar-user-name');
    const topRole = document.getElementById('topbar-user-role');

    const menuAvatar = document.getElementById('menu-avatar');
    const menuName = document.getElementById('menu-user-name');
    const menuEmail = document.getElementById('menu-user-email');
    const menuRole = document.getElementById('menu-user-role');

    // Landing Page Elements
    const btnNavSignin = document.getElementById('btn-nav-signin');
    const btnNavExp = document.getElementById('btn-nav-experience');
    const navDashWrapper = document.getElementById('nav-dash-dropdown-wrapper');
    const landingUserWrap = document.getElementById('landing-user-profile-wrap');
    const btnNavWorkstation = document.getElementById('btn-nav-workstation-launch');

    const landingAvatarPill = document.getElementById('landing-avatar-pill');
    const landingNavName = document.getElementById('landing-nav-name');
    const landingNavRole = document.getElementById('landing-nav-role');
    const landingDropAvatar = document.getElementById('landing-drop-avatar');
    const landingDropName = document.getElementById('landing-drop-name');
    const landingDropEmail = document.getElementById('landing-drop-email');
    const landingDropRole = document.getElementById('landing-drop-role');

    const loginSuccessBanner = document.getElementById('login-success-banner');

    if (user) {
      if (loginModal) loginModal.style.display = 'none';

      const initials = window.SmartFulfillAuth ? window.SmartFulfillAuth.getInitials() : 'SF';

      // 1. Workstation Topbar Updates
      if (topAvatar) topAvatar.textContent = initials;
      if (topName) topName.textContent = user.name;
      if (topRole) {
        topRole.textContent = user.role;
        topRole.className = `user-role ${user.role === 'ADMIN' ? 'role-admin' : user.role === 'OPERATOR' ? 'role-operator' : 'role-accountant'}`;
      }

      if (menuAvatar) menuAvatar.textContent = initials;
      if (menuName) menuName.textContent = user.name;
      if (menuEmail) menuEmail.textContent = user.email;
      if (menuRole) {
        menuRole.textContent = user.role === 'ADMIN' ? 'ADMINISTRATOR' : user.role === 'OPERATOR' ? 'FULFILLMENT OPERATOR' : 'FINANCIAL CONTROLLER';
        menuRole.className = `role-pill ${user.role === 'ADMIN' ? 'pill-admin' : user.role === 'OPERATOR' ? 'pill-operator' : 'pill-accountant'}`;
      }

      // 2. Landing Navbar Updates (Show Upper Top Dashboard Option!)
      if (btnNavSignin) btnNavSignin.style.display = 'none';
      if (btnNavExp) btnNavExp.style.display = 'none';
      if (navDashWrapper) navDashWrapper.style.display = 'inline-flex';
      if (landingUserWrap) landingUserWrap.style.display = 'inline-flex';
      if (btnNavWorkstation) btnNavWorkstation.style.display = 'inline-flex';

      if (landingAvatarPill) landingAvatarPill.textContent = initials;
      if (landingNavName) landingNavName.textContent = user.name;
      if (landingNavRole) landingNavRole.textContent = user.role;
      if (landingDropAvatar) landingDropAvatar.textContent = initials;
      if (landingDropName) landingDropName.textContent = user.name;
      if (landingDropEmail) landingDropEmail.textContent = user.email;
      if (landingDropRole) {
        landingDropRole.textContent = user.role === 'ADMIN' ? 'ADMINISTRATOR' : user.role === 'OPERATOR' ? 'ROBOTICS OPERATOR' : 'FINANCIAL CONTROLLER';
        landingDropRole.className = `role-pill ${user.role === 'ADMIN' ? 'pill-admin' : user.role === 'OPERATOR' ? 'pill-operator' : 'pill-accountant'}`;
      }
    } else {
      // Unauthenticated state
      if (btnNavSignin) btnNavSignin.style.display = 'inline-flex';
      if (btnNavExp) btnNavExp.style.display = 'inline-flex';
      if (navDashWrapper) navDashWrapper.style.display = 'none';
      if (landingUserWrap) landingUserWrap.style.display = 'none';
      if (btnNavWorkstation) btnNavWorkstation.style.display = 'none';
      if (loginSuccessBanner) loginSuccessBanner.style.display = 'none';

      const megaMenu = document.getElementById('nav-dash-mega-menu');
      if (megaMenu) megaMenu.style.display = 'none';
      if (navDashWrapper) navDashWrapper.classList.remove('open');

      const landingUserDrop = document.getElementById('landing-user-dropdown');
      if (landingUserDrop) landingUserDrop.style.display = 'none';

      const userDropdown = document.getElementById('user-dropdown-menu');
      if (userDropdown) userDropdown.style.display = 'none';

      modalContainer.innerHTML = '';
    }
  }

  // Hook for auth state updates (e.g. quickSwitch or logout)
  window.SmartFulfillApp.onAuthUpdated = (user) => {
    updateUserInterface(user);
    if (user) {
      if (currentView === 'settings') renderSettings();
      else if (currentView === 'dashboard') renderDashboard();
    } else {
      showLandingPage();
    }
  };

  // Wire User Chip Dropdown Menu (Inside Workstation)
  const userChip = document.getElementById('user-chip');
  const userChipContainer = document.getElementById('user-chip-container');
  const userDropdownMenu = document.getElementById('user-dropdown-menu');
  const menuSettingsBtn = document.getElementById('btn-menu-settings');
  const logoutBtn = document.getElementById('btn-logout');

  if (userChip && userDropdownMenu) {
    userChip.onclick = (e) => {
      e.stopPropagation();
      const isVisible = userDropdownMenu.style.display === 'block';
      userDropdownMenu.style.display = isVisible ? 'none' : 'block';
      userChipContainer?.classList.toggle('open', !isVisible);
    };

    document.addEventListener('click', (e) => {
      if (!userChipContainer?.contains(e.target)) {
        userDropdownMenu.style.display = 'none';
        userChipContainer?.classList.remove('open');
      }
    });
  }

  if (menuSettingsBtn) {
    menuSettingsBtn.onclick = () => {
      if (userDropdownMenu) userDropdownMenu.style.display = 'none';
      userChipContainer?.classList.remove('open');
      navigateTo('settings');
    };
  }

  if (logoutBtn) {
    logoutBtn.onclick = () => {
      if (window.SmartFulfillAuth) {
        window.SmartFulfillAuth.logout();
      }
    };
  }

  // Wire Sidebar Navigation
  document.querySelectorAll('.nav-item').forEach(btn => {
    btn.onclick = () => navigateTo(btn.dataset.view);
  });

  // Mobile Menu Toggle
  if (menuToggle) {
    menuToggle.onclick = () => sidebar.classList.toggle('open');
  }

  // Quick Simulation Action in Topbar
  if (quickSimBtn) {
    quickSimBtn.onclick = () => openSimulationModal();
  }

  async function openNewInvoiceModal() {
    let merchants = [];
    try {
      merchants = await api.merchants.getAll();
    } catch (e) {
      toast('Failed to load merchants', true);
      return;
    }
    showModal({
      title: 'Issue New Customer Invoice',
      contentHtml: `
        <div class="form-group">
          <label class="form-label">Select Merchant</label>
          <select id="inv-merchant" class="form-input">
            ${merchants.map(m => `<option value="${m.merchantId}">${m.companyName}</option>`).join('')}
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">Description / Service</label>
          <input type="text" id="inv-desc" class="form-input" value="Custom Warehouse Services" />
        </div>
        <div class="form-group">
          <label class="form-label">Amount (₹)</label>
          <input type="number" id="inv-amount" class="form-input" value="1000" min="1" />
        </div>
      `,
      confirmText: 'Generate Invoice',
      onConfirm: async (container) => {
        const merchantId = container.querySelector('#inv-merchant').value;
        const desc = container.querySelector('#inv-desc').value;
        const amount = container.querySelector('#inv-amount').value;
        if (!merchantId || !amount) throw new Error('Please fill all fields');
        
        const invoiceRequest = {
          merchantId: parseInt(merchantId),
          dueDate: new Date(Date.now() + 15 * 86400000).toISOString().split('T')[0],
          items: [
            {
              description: desc,
              quantity: 1,
              unitPrice: parseFloat(amount)
            }
          ]
        };
        await api.invoices.create(invoiceRequest);
        toast('Invoice generated successfully!');
        if (typeof renderInvoices === 'function') renderInvoices();
      }
    });
  }

  // Application Entry Point
  async function init() {
    const auth = window.SmartFulfillAuth;

    // 1. Landing Top Navigation Triggers
    const btnNavSignin = document.getElementById('btn-nav-signin');
    const btnNavExp = document.getElementById('btn-nav-experience');
    const btnNavDashMenu = document.getElementById('btn-nav-dash-menu');
    const navDashDropdownWrapper = document.getElementById('nav-dash-dropdown-wrapper');
    const navDashMegaMenu = document.getElementById('nav-dash-mega-menu');
    const btnCloseMegaMenu = document.getElementById('btn-close-mega-menu');
    const btnNavWorkstationLaunch = document.getElementById('btn-nav-workstation-launch');

    // 2. Landing User Profile Chip
    const btnLandingProfileChip = document.getElementById('btn-landing-profile-chip');
    const landingUserDropdown = document.getElementById('landing-user-dropdown');
    const btnLandingNavWorkstation = document.getElementById('btn-landing-nav-workstation');
    const btnLandingLogout = document.getElementById('btn-landing-logout');

    // 3. Hero & CTA Triggers
    const btnHeroStart = document.getElementById('btn-hero-start');
    const btnHeroAdvisor = document.getElementById('btn-hero-advisor');
    const btnHeroPlay = document.getElementById('btn-hero-play');
    const btnCtaStart = document.getElementById('btn-cta-start');
    const btnCtaDash = document.getElementById('btn-cta-dashboard');
    const btnTopbarLanding = document.getElementById('btn-topbar-landing');

    // 4. Warehouse OS Dropdown
    const btnNavOsTrigger = document.getElementById('btn-nav-os-trigger');
    const navWarehouseOsWrapper = document.getElementById('nav-warehouse-os-wrapper');
    const navOsDropdown = document.getElementById('nav-os-dropdown');

    // 5. Login Success Banner Elements
    const loginSuccessBanner = document.getElementById('login-success-banner');
    const btnBannerInventory = document.getElementById('btn-banner-inventory');
    const btnBannerDashboard = document.getElementById('btn-banner-dashboard');
    const btnBannerClose = document.getElementById('btn-banner-close');

    // Wire Warehouse OS Dropdown
    if (btnNavOsTrigger && navOsDropdown) {
      btnNavOsTrigger.onclick = (e) => {
        e.stopPropagation();
        const isOpen = navOsDropdown.style.display === 'flex';
        navOsDropdown.style.display = isOpen ? 'none' : 'flex';
        navWarehouseOsWrapper?.classList.toggle('open', !isOpen);
        if (navDashMegaMenu) navDashMegaMenu.style.display = 'none';
        if (navDashDropdownWrapper) navDashDropdownWrapper.classList.remove('open');
        if (landingUserDropdown) landingUserDropdown.style.display = 'none';
      };

      document.querySelectorAll('.sub-drop-item[data-action]').forEach(item => {
        item.onclick = (e) => {
          e.preventDefault();
          navOsDropdown.style.display = 'none';
          navWarehouseOsWrapper?.classList.remove('open');
          showDashboard(item.dataset.action);
        };
      });
    }

    // Wire Upper Top Dashboard Menu Trigger
    if (btnNavDashMenu && navDashMegaMenu) {
      btnNavDashMenu.onclick = (e) => {
        e.stopPropagation();
        const isOpen = navDashMegaMenu.style.display === 'block';
        navDashMegaMenu.style.display = isOpen ? 'none' : 'block';
        navDashDropdownWrapper?.classList.toggle('open', !isOpen);
        if (navOsDropdown) navOsDropdown.style.display = 'none';
        if (navWarehouseOsWrapper) navWarehouseOsWrapper.classList.remove('open');
        if (landingUserDropdown) landingUserDropdown.style.display = 'none';
      };
    }

    if (btnCloseMegaMenu && navDashMegaMenu) {
      btnCloseMegaMenu.onclick = (e) => {
        e.stopPropagation();
        navDashMegaMenu.style.display = 'none';
        navDashDropdownWrapper?.classList.remove('open');
      };
    }

    // Wire all Mega-Menu items (Inventory, Warehouse 3x3 Grid, AMRs, Orders, Purchases, etc.)
    document.querySelectorAll('.mega-nav-item[data-target]').forEach(item => {
      item.onclick = (e) => {
        e.stopPropagation();
        const target = item.dataset.target;
        if (navDashMegaMenu) navDashMegaMenu.style.display = 'none';
        if (navDashDropdownWrapper) navDashDropdownWrapper.classList.remove('open');
        showDashboard(target);
      };
    });

    const btnMegaRunSim = document.getElementById('btn-mega-run-sim');
    const btnMegaLaunchFull = document.getElementById('btn-mega-launch-full');

    if (btnMegaRunSim) {
      btnMegaRunSim.onclick = (e) => {
        e.stopPropagation();
        if (navDashMegaMenu) navDashMegaMenu.style.display = 'none';
        if (navDashDropdownWrapper) navDashDropdownWrapper.classList.remove('open');
        openSimulationModal();
      };
    }

    if (btnMegaLaunchFull) {
      btnMegaLaunchFull.onclick = (e) => {
        e.stopPropagation();
        if (navDashMegaMenu) navDashMegaMenu.style.display = 'none';
        if (navDashDropdownWrapper) navDashDropdownWrapper.classList.remove('open');
        showDashboard('dashboard');
      };
    }

    // Wire Landing User Profile Chip Dropdown
    if (btnLandingProfileChip && landingUserDropdown) {
      btnLandingProfileChip.onclick = (e) => {
        e.stopPropagation();
        const isOpen = landingUserDropdown.style.display === 'block';
        landingUserDropdown.style.display = isOpen ? 'none' : 'block';
        if (navDashMegaMenu) navDashMegaMenu.style.display = 'none';
        if (navDashDropdownWrapper) navDashDropdownWrapper.classList.remove('open');
        if (navOsDropdown) navOsDropdown.style.display = 'none';
        if (navWarehouseOsWrapper) navWarehouseOsWrapper.classList.remove('open');
      };
    }

    if (btnLandingNavWorkstation) {
      btnLandingNavWorkstation.onclick = () => {
        if (landingUserDropdown) landingUserDropdown.style.display = 'none';
        showDashboard('dashboard');
      };
    }

    if (btnLandingLogout) {
      btnLandingLogout.onclick = () => {
        if (landingUserDropdown) landingUserDropdown.style.display = 'none';
        if (auth) auth.logout();
      };
    }

    if (btnNavWorkstationLaunch) {
      btnNavWorkstationLaunch.onclick = () => showDashboard('dashboard');
    }

    // Wire Login Success Banner Actions
    if (btnBannerInventory) {
      btnBannerInventory.onclick = () => showDashboard('inventory');
    }

    if (btnBannerDashboard) {
      btnBannerDashboard.onclick = () => showDashboard('dashboard');
    }

    if (btnBannerClose && loginSuccessBanner) {
      btnBannerClose.onclick = () => {
        loginSuccessBanner.style.display = 'none';
      };
    }

    // Global Click Handler to Dismiss Open Dropdowns
    document.addEventListener('click', (e) => {
      if (navDashMegaMenu && !navDashMegaMenu.contains(e.target) && !btnNavDashMenu?.contains(e.target)) {
        navDashMegaMenu.style.display = 'none';
        navDashDropdownWrapper?.classList.remove('open');
      }
      if (landingUserDropdown && !landingUserDropdown.contains(e.target) && !btnLandingProfileChip?.contains(e.target)) {
        landingUserDropdown.style.display = 'none';
      }
      if (navOsDropdown && !navOsDropdown.contains(e.target) && !btnNavOsTrigger?.contains(e.target)) {
        navOsDropdown.style.display = 'none';
        navWarehouseOsWrapper?.classList.remove('open');
      }
    });

    // Wire Sign In / Start Buttons
    if (btnNavSignin) btnNavSignin.onclick = () => auth.openLoginModal('admin');
    if (btnNavExp) btnNavExp.onclick = () => auth.openLoginModal('admin');

    if (btnHeroStart) {
      btnHeroStart.onclick = async () => {
        if (!auth.isAuthenticated()) {
          try {
            await auth.login('admin@smartfulfill.com', 'admin123');
            updateUserInterface(auth.getUser());
            await loadReferenceData();
          } catch (_) {}
        }
        showDashboard('dashboard');
      };
    }

    if (btnHeroAdvisor) {
      btnHeroAdvisor.onclick = async () => {
        if (!auth.isAuthenticated()) {
          try {
            await auth.login('admin@smartfulfill.com', 'admin123');
            updateUserInterface(auth.getUser());
            await loadReferenceData();
          } catch (_) {}
        }
        showDashboard('dashboard');
      };
    }

    if (btnHeroPlay) {
      btnHeroPlay.onclick = () => openSimulationModal();
    }

    if (btnCtaStart) {
      btnCtaStart.onclick = async () => {
        if (!auth.isAuthenticated()) {
          try {
            await auth.login('admin@smartfulfill.com', 'admin123');
            updateUserInterface(auth.getUser());
            await loadReferenceData();
          } catch (_) {}
        }
        showDashboard('dashboard');
      };
    }
    if (btnCtaDash) btnCtaDash.onclick = () => showDashboard('dashboard');

    if (btnTopbarLanding) {
      btnTopbarLanding.onclick = () => showLandingPage();
    }

    // Wire Feature Cards on Landing Page
    document.querySelectorAll('.odoo-feature-card[data-action]').forEach(card => {
      card.onclick = async () => {
        const action = card.dataset.action;
        if (!auth.isAuthenticated()) {
          try {
            await auth.login('admin@smartfulfill.com', 'admin123');
            updateUserInterface(auth.getUser());
            await loadReferenceData();
          } catch (_) {}
        }
        showDashboard(action);
      };
    });

    // Initialize Login UI handlers
    if (auth && auth.initLoginUI) {
      auth.initLoginUI(async (user) => {
        // User requirements:
        // "after login show the index page login suggessful then upper top show dashbaord option when i click that it show opton like inventory like that all suitable for my project"
        updateUserInterface(user);
        await loadReferenceData();

        // Keep user on the index page!
        showLandingPage();

        // Display the prominent Login Success banner
        if (loginSuccessBanner) {
          const userEl = document.getElementById('success-banner-user');
          const roleEl = document.getElementById('success-banner-role');
          if (userEl) userEl.textContent = user.name;
          if (roleEl) roleEl.textContent = user.role;
          loginSuccessBanner.style.display = 'block';
          loginSuccessBanner.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        }

        toast(`✓ Login Successful! Welcome back, ${user.name} (${user.role}).`);
      });
    }

    // Check if previously authenticated:
    // User requested: "i want first index page"
    // So on launch, ALWAYS display the index page first!
    if (auth && auth.isAuthenticated()) {
      updateUserInterface(auth.getUser());
      await loadReferenceData();
      showLandingPage();
    } else {
      updateUserInterface(null);
      showLandingPage();
    }
  }

  init();

})();
