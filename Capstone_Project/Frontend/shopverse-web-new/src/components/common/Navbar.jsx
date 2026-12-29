import {
  Link,
  useNavigate,
  useLocation
} from 'react-router-dom'

import {
  ShoppingBag,
  ShoppingCart,
  Search,
  UserRound,
  Heart,
  Package,
  Bell
} from 'lucide-react'

import { useWishlist } from '../../context/WishlistContext'
import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { useNotifications } from '../../context/NotificationContext'

import './NavbarCart.css'

export default function Navbar() {

  const navigate = useNavigate()
  const location = useLocation()

  const { user, loading } = useAuth()

  const {
    totalQuantity,
    loading: cartLoading
  } = useCart()

  const {
    totalItems: wishlistCount,
    loading: wishlistLoading
  } = useWishlist()

  const {
    unreadCount
  } = useNotifications()

  const keyword = new URLSearchParams(
    location.search
  ).get('keyword') || ''

  function handleSearch(event) {

    event.preventDefault()

    const value = new FormData(event.currentTarget)
      .get('keyword').trim()

    navigate(
      value
        ? `/?keyword=${encodeURIComponent(value)}`
        : '/'
    )
  }

  return (

    <header className="site-header">

      <div className="announcement-bar">

        Shop smarter. Discover something new.

      </div>

      <div className="header-inner">

        <Link to="/" className="brand">

          <span className="brand-mark">
            <ShoppingBag size={23} />
          </span>

          <span>
            Shop<span className="brand-accent">Verse</span>
          </span>

        </Link>

        <form
          key={location.search}
          className="main-search"
          onSubmit={handleSearch}
        >

          <Search size={20} />

          <input
            name="keyword"
            defaultValue={keyword}
            placeholder="Search products, brands and more..."
            aria-label="Search products"
          />

          <button type="submit">
            Search
          </button>

        </form>

        {!loading && user?.role !== 'ADMIN' && (

          <Link
            to="/wishlist"
            className="header-cart-link"
            aria-label={`Wishlist, ${wishlistCount} products`}
          >

            <span className="header-cart-icon">

              <Heart size={25} />

              {!wishlistLoading && wishlistCount > 0 && (

                <span
                  className="header-cart-count header-wishlist-count"
                >
                  {wishlistCount > 99
                    ? '99+'
                    : wishlistCount}
                </span>

              )}

            </span>

            <span className="header-cart-label">
              Wishlist
            </span>

          </Link>

        )}

        <nav className="header-actions">

          {!loading && user?.role === 'CUSTOMER' && (

            <Link
              to="/orders"
              className="header-cart-link"
              aria-label="My orders"
            >

              <span className="header-cart-icon">
                <Package size={25} />
              </span>

              <span className="header-cart-label">
                Orders
              </span>

            </Link>

          )}

          {!loading && user?.role === 'CUSTOMER' && (

            <Link
              to="/notifications"
              className="header-cart-link"
              aria-label={`Notifications, ${unreadCount} unread`}
              title="Notifications"
            >

              <span className="header-cart-icon">

                <Bell size={24} />

                {unreadCount > 0 && (

                  <span className="header-cart-count">

                    {unreadCount > 99
                      ? '99+'
                      : unreadCount}

                  </span>

                )}

              </span>

              <span className="header-cart-label">
                Alerts
              </span>

            </Link>

          )}

          {!loading && (

            <Link
              to={user ? '/account' : '/login'}
              className="header-account"
            >

              <UserRound size={23} />

              <span>

                <small>
                  {user ? 'Welcome back' : 'Hello'}
                </small>

                <strong>
                  {user
                    ? user.name?.split(' ')[0] || 'Account'
                    : 'Sign in'}
                </strong>

              </span>

            </Link>

          )}

          {!loading && user?.role !== 'ADMIN' && (

            <Link
              to="/cart"
              className="header-cart-link"
              aria-label={`Shopping cart, ${totalQuantity} items`}
            >

              <span className="header-cart-icon">

                <ShoppingCart size={25} />

                {!cartLoading && totalQuantity > 0 && (

                  <span className="header-cart-count">

                    {totalQuantity > 99
                      ? '99+'
                      : totalQuantity}

                  </span>

                )}

              </span>

              <span className="header-cart-label">
                Cart
              </span>

            </Link>

          )}

        </nav>

      </div>

    </header>
  )
}