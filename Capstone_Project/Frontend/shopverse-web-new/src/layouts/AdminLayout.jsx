import {
  NavLink,
  Outlet,
  useNavigate
} from 'react-router-dom'

import {
  ShoppingBag,
  LayoutDashboard,
  Package,
  Layers,
  Warehouse,
  ShoppingCart,
  CreditCard,
  Truck,
  Users,
  Bell,
  LogOut,
  ShieldCheck,
  UserRound,
  Menu,
  X
} from 'lucide-react'

import { useState } from 'react'
import { useAuth } from '../context/AuthContext'

import './AdminLayout.css'

const managementModules = [
  {
    label: 'Products',
    icon: Package,
    path: '/admin/products'
  },
  {
    label: 'Categories',
    icon: Layers,
    path: '/admin/categories'
  },
  {
    label: 'Inventory',
    icon: Warehouse,
    path: '/admin/inventory'
  },
  {
    label: 'Orders',
    icon: ShoppingCart,
    path: '/admin/orders'
  },
  {
    label: 'Payments',
    icon: CreditCard,
    path: '/admin/payments'
  },
  {
    label: 'Shipments',
    icon: Truck,
    path: '/admin/shipments'
  },
  {
    label: 'Customers',
    icon: Users,
    path: '/admin/customers'
  },
  {
    label: 'Notifications',
    icon: Bell,
    path: '/admin/notifications'
  }
]

export default function AdminLayout() {

  const { user, logout } = useAuth()

  const navigate = useNavigate()

  const [menuOpen, setMenuOpen] = useState(false)

  function handleLogout() {

    logout()

    navigate('/login', { replace: true })
  }

  return (

    <div className="sv-admin-shell">

      {menuOpen && (

        <button
          type="button"
          className="sv-admin-overlay"
          onClick={() => setMenuOpen(false)}
          aria-label="Close navigation"
        />

      )}

      <aside
        className={`sv-admin-sidebar ${
          menuOpen ? 'open' : ''
        }`}
      >

        <div className="sv-admin-brand">

          <div className="sv-admin-brand-icon">
            <ShoppingBag size={24} />
          </div>

          <div>

            <strong>ShopVerse</strong>

            <small>Administration</small>

          </div>

          <button
            type="button"
            className="sv-admin-close-menu"
            onClick={() => setMenuOpen(false)}
            aria-label="Close menu"
          >
            <X size={22} />
          </button>

        </div>

        <nav className="sv-admin-nav">

          <p className="sv-admin-nav-heading">
            OVERVIEW
          </p>

          <NavLink
            to="/admin"
            end
            onClick={() => setMenuOpen(false)}
            className={({ isActive }) =>
              `sv-admin-nav-link ${
                isActive ? 'active' : ''
              }`
            }
          >

            <LayoutDashboard size={20} />

            Dashboard

          </NavLink>

          <p className="sv-admin-nav-heading">
            MANAGEMENT
          </p>

          {managementModules.map(
            ({ label, icon: Icon, path }) =>

              path ? (

                <NavLink
                  key={label}
                  to={path}
                  onClick={() => setMenuOpen(false)}
                  className={({ isActive }) =>
                    `sv-admin-nav-link ${
                      isActive ? 'active' : ''
                    }`
                  }
                >

                  <Icon size={20} />

                  {label}

                </NavLink>

              ) : (

                <span
                  key={label}
                  className="sv-admin-nav-link pending"
                  aria-disabled="true"
                  title="Module not yet implemented"
                >

                  <Icon size={20} />

                  {label}

                </span>

              )
          )}

        </nav>

        <div className="sv-admin-sidebar-bottom">

          <div className="sv-admin-secure">

            <ShieldCheck size={18} />

            Administrator access

          </div>

          <button
            type="button"
            className="sv-admin-logout"
            onClick={handleLogout}
          >

            <LogOut size={19} />

            Sign out

          </button>

        </div>

      </aside>

      <div className="sv-admin-workspace">

        <header className="sv-admin-header">

          <div className="sv-admin-header-left">

            <button
              type="button"
              className="sv-admin-menu-button"
              onClick={() => setMenuOpen(true)}
              aria-label="Open navigation"
              aria-expanded={menuOpen}
            >

              <Menu size={25} />

            </button>

            <span>Administration Portal</span>

          </div>

          <div className="sv-admin-profile">

            <div className="sv-admin-avatar">

              <UserRound size={22} />

            </div>

            <div>

              <strong>
                {user?.name || 'Administrator'}
              </strong>

              <small>Admin</small>

            </div>

          </div>

        </header>

        <main className="sv-admin-main">

          <Outlet />

        </main>

        {/* ADMIN COPYRIGHT FOOTER */}

        <footer
          style={{
            padding: '20px 16px',
            textAlign: 'center',
            backgroundColor: '#ffffff',
            borderTop: '1px solid #e2e8f0',
            color: '#64748b',
            fontSize: '13px',
            lineHeight: '1.8',
            flexShrink: 0
          }}
        >

          <div>

            &copy; {new Date().getFullYear()} ShopVerse

            {' | Developed by '}

            <strong style={{ color: '#2563eb' }}>
              Amara Sri Harsha
            </strong>

          </div>

          <div style={{ fontSize: '12px' }}>
            All rights reserved.
          </div>

        </footer>

      </div>

    </div>

  )
}