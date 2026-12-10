(function () {
'use strict';

const path = window.location.pathname;

// IMPORTANT:
// Admin sidebar sirf admin pages par chalega.
// Customer pages par admin sidebar inject nahi hoga.
const isAdminPage =
    path === '/admin' ||
    path === '/admin/' ||
    path.startsWith('/admin/');

// Admin login/register pages par sidebar nahi dikhana.
const isAdminAuthPage =
    path === '/admin/login' ||
    path === '/admin/register';

if (!isAdminPage || isAdminAuthPage) {
    document.body.classList.remove('admin-common-page');
    return;
}

const links = [
    {
        label: 'Dashboard',
        url: '/admin',
        icon: 'bi-grid-1x2',
        group: 'MAIN MENU'
    },
    {
        label: 'User Management',
        url: '/admin/users',
        icon: 'bi-people',
        group: 'MAIN MENU'
    },
    {
        label: 'Perfume Management',
        url: '/admin/perfumes',
        icon: 'bi-droplet',
        group: 'STORE MANAGEMENT'
    },
    {
        label: 'Gift Management',
        url: '/admin/gifts',
        icon: 'bi-gift',
        group: 'STORE MANAGEMENT'
    },
    {
        label: 'Offers Management',
        url: '/admin/offers',
        icon: 'bi-tags',
        group: 'STORE MANAGEMENT'
    },
    {
        label: 'Order Management',
        url: '/admin/orders',
        icon: 'bi-box-seam',
        group: 'ORDERS & PAYMENTS'
    },
    {
        label: 'Track Orders',
        url: '/admin/track-orders',
        icon: 'bi-geo-alt',
        group: 'ORDERS & PAYMENTS'
    },
    {
        label: 'Payment Management',
        url: '/admin/payments',
        icon: 'bi-credit-card',
        group: 'ORDERS & PAYMENTS'
    },
    {
        label: 'Ingredient Management',
        url: '/admin/ingredients',
        icon: 'bi-flask',
        group: 'STORE TOOLS'
    },
    {
        label: 'Custom Hamper Requests',
        url: '/admin/customer-requests',
        icon: 'bi-gift',
        group: 'CUSTOMER MESSAGES'
    },
    {
        label: 'Contact Messages',
        url: '/admin/contact-messages',
        icon: 'bi-envelope',
        group: 'CUSTOMER MESSAGES'
    }
];

function buildSidebar(currentPath) {
    let html = `
        <aside class="admin-common-sidebar">

            <div class="admin-common-brand">
                <div class="admin-brand-icon">
                    <i class="bi bi-droplet-half"></i>
                </div>

                <div>
                    <h4>Perfume &amp;<br>Gifting Hub</h4>
                    <small>ADMIN PANEL</small>
                </div>
            </div>
    `;

    let lastGroup = '';

    links.forEach(function (item) {
        if (item.group !== lastGroup) {
            html += `
                <div class="admin-menu-label">
                    ${item.group}
                </div>
            `;

            lastGroup = item.group;
        }

        let active = false;

        if (item.label === 'Dashboard') {
            active =
                currentPath === '/admin' ||
                currentPath === '/admin/';
        } else {
            active =
                currentPath === item.url ||
                currentPath.startsWith(item.url + '/');
        }

        html += `
            <a
                class="admin-side-link ${active ? 'active' : ''}"
                href="${item.url}"
            >
                <i class="bi ${item.icon}"></i>
                <span>${item.label}</span>
            </a>
        `;
    });

    html += `
            <div class="admin-common-bottom">
                <a class="admin-side-link" href="/logout">
                    <i class="bi bi-box-arrow-left"></i>
                    <span>Logout</span>
                </a>
            </div>

        </aside>
    `;

    return html;
}

function addAdminStyles() {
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
            font-family: 'Poppins', Arial, sans-serif !important;
        }

        .admin-common-sidebar {
            position: fixed !important;
            top: 0 !important;
            left: 0 !important;
            bottom: 0 !important;
            width: 255px !important;
            height: 100vh !important;
            padding: 24px 16px !important;
            overflow-y: auto !important;
            overflow-x: hidden !important;
            z-index: 99999 !important;
            display: flex !important;
            flex-direction: column !important;
            align-items: stretch !important;
            background: linear-gradient(
                180deg,
                #35171d,
                #241014
            ) !important;
            color: #f7e9dc !important;
            box-shadow: 5px 0 25px rgba(36, 16, 20, 0.12) !important;
            box-sizing: border-box !important;
        }

        .admin-common-sidebar * {
            box-sizing: border-box;
        }

        .admin-common-brand {
            display: flex !important;
            align-items: center !important;
            gap: 11px !important;
            padding: 0 8px 22px !important;
            margin-bottom: 17px !important;
            border-bottom: 1px solid rgba(231, 201, 154, 0.22) !important;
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
            background: linear-gradient(
                135deg,
                #e7c99a,
                #c99a58
            ) !important;
            font-size: 22px !important;
        }

        .admin-common-brand h4 {
            margin: 0 !important;
            color: #e7c99a !important;
            font-family: 'Cinzel', Georgia, serif !important;
            font-size: 16px !important;
            line-height: 1.4 !important;
        }

        .admin-common-brand small {
            display: block !important;
            margin-top: 6px !important;
            color: #c8aeb0 !important;
            font-size: 8px !important;
            letter-spacing: 1.2px !important;
        }

        .admin-common-sidebar .admin-menu-label {
            display: block !important;
            visibility: visible !important;
            position: static !important;
            padding: 0 10px !important;
            margin: 17px 0 8px !important;
            color: #bd9ca2 !important;
            font-size: 9px !important;
            font-weight: 700 !important;
            letter-spacing: 1.2px !important;
            line-height: 1.5 !important;
            flex-shrink: 0 !important;
        }

        .admin-common-sidebar a.admin-side-link {
            display: flex !important;
            visibility: visible !important;
            position: static !important;
            align-items: center !important;
            gap: 12px !important;
            width: 100% !important;
            min-height: 43px !important;
            height: auto !important;
            margin: 3px 0 !important;
            padding: 11px 12px !important;
            border: none !important;
            border-radius: 9px !important;
            color: #e8d6d3 !important;
            background: transparent !important;
            text-decoration: none !important;
            font-family: 'Poppins', Arial, sans-serif !important;
            font-size: 11px !important;
            font-weight: 500 !important;
            line-height: 1.5 !important;
            white-space: normal !important;
            opacity: 1 !important;
            flex-shrink: 0 !important;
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
            min-width: 19px !important;
            color: inherit !important;
            text-align: center !important;
            font-size: 16px !important;
        }

        .admin-common-sidebar a.admin-side-link:hover,
        .admin-common-sidebar a.admin-side-link.active {
            background: #50302b !important;
            color: #e7c99a !important;
        }

        .admin-common-bottom {
            display: block !important;
            visibility: visible !important;
            margin-top: 20px !important;
            padding-top: 14px !important;
            border-top: 1px solid rgba(231, 201, 154, 0.2) !important;
            flex-shrink: 0 !important;
        }

        body.admin-common-page main,
        body.admin-common-page .main,
        body.admin-common-page .main-content {
            margin-left: 0 !important;
        }

        @media (max-width: 850px) {
            body.admin-common-page {
                padding-left: 220px !important;
            }

            .admin-common-sidebar {
                width: 220px !important;
                padding: 18px 10px !important;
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
            }
        }
    `;

    document.head.appendChild(style);
}

function applyAdminTheme() {
    if (!document.body || !document.head) {
        return;
    }

    // Extra safety: never add the admin sidebar to customer pages.
    const currentPath = window.location.pathname;

    if (
        !currentPath.startsWith('/admin') ||
        currentPath === '/admin/login' ||
        currentPath === '/admin/register'
    ) {
        return;
    }

    // Remove duplicate copies of this sidebar only.
    const existingSidebars = document.querySelectorAll(
        '.admin-common-sidebar'
    );

    existingSidebars.forEach(function (sidebar, index) {
        if (index > 0) {
            sidebar.remove();
        }
    });

    // Create the sidebar only if it does not already exist.
    if (!document.querySelector('.admin-common-sidebar')) {
        document.body.insertAdjacentHTML(
            'afterbegin',
            buildSidebar(currentPath)
        );
    }

    document.body.classList.add('admin-common-page');

    addAdminStyles();
}

if (document.readyState === 'loading') {
    document.addEventListener(
        'DOMContentLoaded',
        applyAdminTheme
    );
} else {
    applyAdminTheme();
}

})();
