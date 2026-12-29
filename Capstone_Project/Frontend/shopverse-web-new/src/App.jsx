import { lazy, Suspense } from 'react'

import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  Outlet
} from 'react-router-dom'

import { Toaster } from 'sonner'

// CONTEXT PROVIDERS

import AuthProvider from './context/AuthProvider'
import CartProvider from './context/CartProvider'
import WishlistProvider from './context/WishlistProvider'
import NotificationProvider from './context/NotificationProvider'

// ROUTE PROTECTION

import ProtectedRoute from './routes/ProtectedRoute'

// COMMON COMPONENTS

import Navbar from './components/common/Navbar'
import Footer from './components/common/Footer'

// HOME PAGE — INITIAL LOADING

import HomePage from './pages/customer/HomePage'

// AUTH PAGES — LAZY LOADING

const AuthPage = lazy(
  () => import('./pages/auth/AuthPage')
)

const ForgotPasswordPage = lazy(
  () => import('./pages/auth/ForgotPasswordPage')
)

const ResetPasswordPage = lazy(
  () => import('./pages/auth/ResetPasswordPage')
)

// CUSTOMER PAGES — LAZY LOADING

const ProductDetailsPage = lazy(
  () => import('./pages/customer/ProductDetailsPage')
)

const AccountPage = lazy(
  () => import('./pages/customer/AccountPage')
)

const CartPage = lazy(
  () => import('./pages/customer/CartPage')
)

const WishlistPage = lazy(
  () => import('./pages/customer/WishlistPage')
)

const CheckoutPage = lazy(
  () => import('./pages/customer/CheckoutPage')
)

const MyOrdersPage = lazy(
  () => import('./pages/customer/MyOrdersPage')
)

const OrderDetailsPage = lazy(
  () => import('./pages/customer/OrderDetailsPage')
)

const OrderTrackingPage = lazy(
  () => import('./pages/customer/OrderTrackingPage')
)

const NotificationsPage = lazy(
  () => import('./pages/customer/NotificationsPage')
)

// ADMIN LAYOUT

const AdminLayout = lazy(
  () => import('./layouts/AdminLayout')
)

// ADMIN PAGES — LAZY LOADING

const AdminDashboardPage = lazy(
  () => import('./pages/admin/AdminDashboardPage')
)

const AdminProductsPage = lazy(
  () => import('./pages/admin/AdminProductsPage')
)

const AdminCategoriesPage = lazy(
  () => import('./pages/admin/AdminCategoriespage')
)

const AdminInventoryPage = lazy(
  () => import('./pages/admin/AdminInventoryPage')
)

const AdminOrdersPage = lazy(
  () => import('./pages/admin/AdminOrdersPage')
)

const AdminOrderDetailsPage = lazy(
  () => import('./pages/admin/AdminOrderDetailsPage')
)

const AdminPaymentsPage = lazy(
  () => import('./pages/admin/AdminPaymentsPage')
)

const AdminPaymentDetailsPage = lazy(
  () => import('./pages/admin/AdminPaymentDetailsPage')
)

const AdminShipmentsPage = lazy(
  () => import('./pages/admin/AdminShipmentsPage')
)

const AdminShipmentDetailsPage = lazy(
  () => import('./pages/admin/AdminShipmentDetailsPage')
)

const AdminCustomersPage = lazy(
  () => import('./pages/admin/AdminCustomersPage')
)

const AdminNotificationsPage = lazy(
  () => import('./pages/admin/AdminNotificationsPage')
)

// PAGE LOADING COMPONENT

function PageLoading() {
  return (
    <div
      className="sv-page-loading"
      role="status"
      aria-live="polite"
    >
      <div
        className="sv-page-loading-spinner"
        aria-hidden="true"
      />

      <p>Loading page...</p>
    </div>
  )
}

// LAZY ROUTE OUTLET

function PageOutlet() {
  return (
    <Suspense fallback={<PageLoading />}>
      <Outlet />
    </Suspense>
  )
}

// CUSTOMER WEBSITE LAYOUT

function StoreLayout() {
  return (
    <div className="site-shell">

      <Navbar />

      <div className="site-main">

        <PageOutlet />

      </div>

      <Footer />

    </div>
  )
}

// MAIN APPLICATION

export default function App() {
  return (
    <BrowserRouter>

      <AuthProvider>

        <CartProvider>

          <WishlistProvider>

            <NotificationProvider>

              <Toaster
                position="top-right"
                richColors
                closeButton
              />

              <Suspense fallback={<PageLoading />}>

                <Routes>

                  {/* ADMIN PORTAL */}

                  <Route
                    path="/admin"
                    element={
                      <ProtectedRoute requiredRole="ADMIN">
                        <AdminLayout />
                      </ProtectedRoute>
                    }
                  >

                    <Route element={<PageOutlet />}>

                      <Route
                        index
                        element={<AdminDashboardPage />}
                      />

                      <Route
                        path="products"
                        element={<AdminProductsPage />}
                      />

                      <Route
                        path="categories"
                        element={<AdminCategoriesPage />}
                      />

                      <Route
                        path="inventory"
                        element={<AdminInventoryPage />}
                      />

                      <Route
                        path="orders"
                        element={<AdminOrdersPage />}
                      />

                      <Route
                        path="orders/:id"
                        element={<AdminOrderDetailsPage />}
                      />

                      <Route
                        path="payments"
                        element={<AdminPaymentsPage />}
                      />

                      <Route
                        path="payments/:id"
                        element={<AdminPaymentDetailsPage />}
                      />

                      <Route
                        path="shipments"
                        element={<AdminShipmentsPage />}
                      />

                      <Route
                        path="shipments/:id"
                        element={<AdminShipmentDetailsPage />}
                      />

                      <Route
                        path="customers"
                        element={<AdminCustomersPage />}
                      />

                      <Route
                        path="notifications"
                        element={<AdminNotificationsPage />}
                      />

                      <Route
                        path="*"
                        element={
                          <Navigate to="/admin" replace />
                        }
                      />

                    </Route>

                  </Route>

                  {/* CUSTOMER WEBSITE */}

                  <Route element={<StoreLayout />}>

                    <Route
                      path="/"
                      element={<HomePage />}
                    />

                    <Route
                      path="/products/:id"
                      element={<ProductDetailsPage />}
                    />

                    <Route
                      path="/login"
                      element={
                        <AuthPage
                          key="login"
                          mode="login"
                        />
                      }
                    />

                    <Route
                      path="/register"
                      element={
                        <AuthPage
                          key="register"
                          mode="register"
                        />
                      }
                    />

                    <Route
                      path="/forgot-password"
                      element={<ForgotPasswordPage />}
                    />

                    <Route
                      path="/reset-password"
                      element={<ResetPasswordPage />}
                    />

                    <Route
                      path="/account"
                      element={
                        <ProtectedRoute>
                          <AccountPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/cart"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <CartPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/wishlist"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <WishlistPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/checkout"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <CheckoutPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/orders"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <MyOrdersPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/orders/:id"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <OrderDetailsPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/orders/:id/tracking"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <OrderTrackingPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="/notifications"
                      element={
                        <ProtectedRoute requiredRole="CUSTOMER">
                          <NotificationsPage />
                        </ProtectedRoute>
                      }
                    />

                    <Route
                      path="*"
                      element={<Navigate to="/" replace />}
                    />

                  </Route>

                </Routes>

              </Suspense>

            </NotificationProvider>

          </WishlistProvider>

        </CartProvider>

      </AuthProvider>

    </BrowserRouter>
  )
}