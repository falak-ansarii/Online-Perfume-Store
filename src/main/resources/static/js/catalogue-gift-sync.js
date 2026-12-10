
(function () {
    'use strict';

    const links = [
        { label: 'Dashboard', url: '/admin', icon: 'bi-grid-1x2', group: 'MAIN MENU' },
        { label: 'User Management', url: '/admin/users', icon: 'bi-people', group: 'MAIN MENU' },
        { label: 'Perfume Management', url: '/admin/perfumes', icon: 'bi-droplet', group: 'STORE MANAGEMENT' },
        { label: 'Gift Management', url: '/admin/gifts', icon: 'bi-gift', group: 'STORE MANAGEMENT' },
        { label: 'Offers Management', url: '/admin/offers', icon: 'bi-tags', group: 'STORE MANAGEMENT' },
        { label: 'Order Management', url: '/admin/orders', icon: 'bi-box-seam', group: 'ORDERS & PAYMENTS' },
        { label: 'Track Orders', url: '/admin/track-orders', icon: 'bi-geo-alt', group: 'ORDERS & PAYMENTS' },
        { label: 'Payment Management', url: '/admin/payments', icon: 'bi-credit-card', group: 'ORDERS & PAYMENTS' },
        { label: 'Ingredient Management', url: '/admin/ingredients', icon: 'bi-flask', group: 'STORE TOOLS' }
    ];

    function buildSidebar(path) {
        let html = `
            <aside class="admin-common-sidebar" aria-label="Admin navigation">
                <div class="admin-common-brand">
                    <div class="admin-brand-icon"><i class="bi bi-droplet-half"></i></div>
                    <div>
                        <h4>Perfume &amp;<br>Gifting Hub</h4>
                        <small>ADMIN PANEL</small>
                    </div>
                </div>`;

        let lastGroup = '';

        links.forEach(function (item) {
            if (item.group !== lastGroup) {
                html += `<div class="admin-menu-label">${item.group}</div>`;
                lastGroup = item.group;
            }

            let active = false;

            if (item.label === 'Dashboard') {
                active = path === '/admin' || path === '/admin/';
            } else if (item.label === 'Track Orders') {
                active = path === '/admin/track-orders';
            } else if (item.label === 'Order Management') {
                active = path === '/admin/orders' ||
                         /^\/admin\/orders\/[^/]+$/.test(path);
            } else {
                active = path === item.url || path.startsWith(item.url + '/');
            }

            html += `
                <a class="admin-side-link${active ? ' active' : ''}"
                   href="${item.url}">
                    <i class="bi ${item.icon}"></i>
                    <span>${item.label}</span>
                </a>`;
        });

        html += `
                <div class="admin-common-bottom">
                    <a class="admin-side-link" href="/logout">
                        <i class="bi bi-box-arrow-left"></i>
                        <span>Logout</span>
                    </a>
                </div>
            </aside>`;

        return html;
    }

    function addThemeStyles() {
        if (document.getElementById('admin-common-style')) {
            return;
        }

        const style = document.createElement('style');
        style.id = 'admin-common-style';

        style.textContent = `
            body.admin-common-page {
                margin: 0 !important;
                padding-left: 255px !important;
                min-height: 100vh;
                background: #f8f2ee !important;
                color: #332126 !important;
                font-family: 'Poppins', Arial, sans-serif !important;
            }

            .admin-common-sidebar,
            .admin-common-sidebar * {
                box-sizing: border-box;
            }

            .admin-common-sidebar {
                position: fixed !important;
                top: 0 !important;
                left: 0 !important;
                bottom: 0 !important;
                width: 255px !important;
                height: 100vh !important;
                padding: 27px 17px !important;
                overflow-y: auto !important;
                overflow-x: hidden !important;
                z-index: 10000 !important;
                display: flex !important;
                flex-direction: column !important;
                align-items: stretch !important;
                background: linear-gradient(180deg, #35171d, #241014) !important;
                color: #f7e9dc !important;
                box-shadow: 5px 0 25px rgba(36,16,20,.10) !important;
            }

            .admin-common-brand {
                display: flex !important;
                align-items: center !important;
                gap: 11px !important;
                padding: 0 8px 22px !important;
                margin-bottom: 10px !important;
                border-bottom: 1px solid rgba(231,201,154,.22) !important;
                flex-shrink: 0 !important;
            }

            .admin-brand-icon {
                display: flex !important;
                align-items: center !important;
                justify-content: center !important;
                width: 43px !important;
                height: 43px !important;
                min-width: 43px !important;
                border-radius: 12px !important;
                color: #241014 !important;
                background: linear-gradient(135deg,#e7c99a,#c99a58) !important;
                font-size: 22px !important;
            }

            .admin-common-brand h4 {
                margin: 0 !important;
                color: #e7c99a !important;
                font-family: 'Cinzel', Georgia, serif !important;
                font-size: 17px !important;
                line-height: 1.4 !important;
                font-weight: 700 !important;
            }

            .admin-common-brand small {
                display: block !important;
                margin-top: 6px !important;
                color: #c8aeb0 !important;
                font-size: 9px !important;
                letter-spacing: 1.2px !important;
            }

            .admin-common-sidebar .admin-menu-label {
                display: block !important;
                visibility: visible !important;
                position: static !important;
                padding: 0 12px !important;
                margin: 18px 0 8px !important;
                color: #bd9ca2 !important;
                font-size: 10px !important;
                font-weight: 600 !important;
                letter-spacing: 1.5px !important;
                line-height: 1.5 !important;
                flex-shrink: 0 !important;
            }

            .admin-common-sidebar a.admin-side-link {
                display: flex !important;
                visibility: visible !important;
                position: static !important;
                align-items: center !important;
                gap: 13px !important;
                width: 100% !important;
                min-height: 42px !important;
                height: auto !important;
                margin: 3px 0 !important;
                padding: 11px 13px !important;
                border: 0 !important;
                border-radius: 9px !important;
                color: #e8d6d3 !important;
                background: transparent !important;
                text-decoration: none !important;
                font-family: 'Poppins', Arial, sans-serif !important;
                font-size: 11px !important;
                font-weight: 500 !important;
                line-height: 1.45 !important;
                white-space: normal !important;
                opacity: 1 !important;
                flex-shrink: 0 !important;
                transition: background .2s, color .2s !important;
            }

            .admin-common-sidebar a.admin-side-link span {
                display: inline !important;
                visibility: visible !important;
                opacity: 1 !important;
                color: inherit !important;
            }

            .admin-common-sidebar a.admin-side-link i {
                display: inline-block !important;
                visibility: visible !important;
                min-width: 20px !important;
                color: inherit !important;
                text-align: center !important;
                font-size: 17px !important;
            }

            .admin-common-sidebar a.admin-side-link:hover,
            .admin-common-sidebar a.admin-side-link.active {
                background: rgba(201,154,88,.17) !important;
                color: #e7c99a !important;
                transform: translateX(2px) !important;
            }

            .admin-common-bottom {
                display: block !important;
                visibility: visible !important;
                margin-top: 22px !important;
                padding-top: 14px !important;
                border-top: 1px solid rgba(231,201,154,.2) !important;
                flex-shrink: 0 !important;
            }

            body.admin-common-page main,
            body.admin-common-page .main,
            body.admin-common-page .main-content {
                margin-left: 0 !important;
            }

            body.admin-common-page .container-fluid,
            body.admin-common-page .container {
                max-width: 100%;
            }

            body.admin-common-page .btn-primary,
            body.admin-common-page .btn-success {
                background: #35171d !important;
                border-color: #35171d !important;
            }

            body.admin-common-page .btn-primary:hover,
            body.admin-common-page .btn-success:hover {
                background: #582a34 !important;
                border-color: #582a34 !important;
            }

            body.admin-common-page .btn-warning {
                background: #c99a58 !important;
                border-color: #c99a58 !important;
                color: #241014 !important;
            }

            @media (max-width: 850px) {
                body.admin-common-page {
                    padding-left: 220px !important;
                }

                .admin-common-sidebar {
                    width: 220px !important;
                    padding: 20px 10px !important;
                }

                .admin-common-sidebar a.admin-side-link {
                    font-size: 10px !important;
                    padding: 10px 8px !important;
                    gap: 8px !important;
                }
            }

            @media (max-width: 480px) {
                body.admin-common-page {
                    padding-left: 190px !important;
                }

                .admin-common-sidebar {
                    width: 190px !important;
                    padding: 14px 8px !important;
                }

                .admin-common-sidebar a.admin-side-link {
                    font-size: 9px !important;
                    gap: 6px !important;
                }
            }
        `;

        document.head.appendChild(style);
    }

    function applyAdminTheme() {
        if (!document.body || !document.head) {
            return;
        }

        // Remove only the sidebar that this script previously created.
        document.querySelectorAll('.admin-common-sidebar').forEach(function (sidebar) {
            sidebar.remove();
        });

        document.body.classList.add('admin-common-page');

        addThemeStyles();

        document.body.insertAdjacentHTML(
            'afterbegin',
            buildSidebar(window.location.pathname)
        );
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', applyAdminTheme, { once: true });
    } else {
        applyAdminTheme();
    }
})();

