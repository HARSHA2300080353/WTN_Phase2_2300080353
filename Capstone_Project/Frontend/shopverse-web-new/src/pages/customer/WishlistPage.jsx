import { Link } from 'react-router-dom'

import {
  Heart,
  Trash2,
  ShoppingCart,
  ArrowLeft,
  AlertCircle,
  RefreshCw
} from 'lucide-react'

import { toast } from 'sonner'

import { useWishlist } from '../../context/WishlistContext'
import { useCart } from '../../context/CartContext'

import ProductImage from '../../components/product/ProductImage'

import { formatPrice } from '../../utils/format'

import './WishlistPage.css'

export default function WishlistPage() {
  const {
    wishlist,
    items,
    totalItems,
    loading,
    busy,
    error,
    refreshWishlist,
    removeItem,
    clearWishlist,
    moveToCart
  } = useWishlist()

  const {
    busy: cartBusy,
    loading: cartLoading
  } = useCart()

  async function handleRefresh() {
    try {
      await refreshWishlist()

      toast.success('Wishlist refreshed')

    } catch (error) {
      toast.error(error.message)
    }
  }

  async function handleRemove(item) {
    if (busy) return

    try {
      await removeItem(item.id)

      toast.success('Product removed from wishlist')

    } catch (error) {
      toast.error(error.message)
    }
  }

  async function handleMoveToCart(item) {
    if (busy || cartBusy || cartLoading) return

    try {
      await moveToCart(item.id, 1)

      toast.success(
        `${item.productName} moved to your cart`
      )

    } catch (error) {
      toast.error(error.message)
    }
  }

  async function handleClearWishlist() {
    if (busy) return

    if (!window.confirm('Clear your entire wishlist?')) {
      return
    }

    try {
      await clearWishlist()

      toast.success('Wishlist cleared successfully')

    } catch (error) {
      toast.error(error.message)
    }
  }

  if (loading) {
    return (
      <div className="empty-state">
        Loading your wishlist...
      </div>
    )
  }

  if (!wishlist) {
    return (
      <main className="storefront wishlist-page">

        <div className="wishlist-empty">

          <AlertCircle size={45} />

          <h2>Unable to load wishlist</h2>

          <p>{error || 'Please try again.'}</p>

          <button
            type="button"
            className="wishlist-primary-button"
            disabled={busy}
            onClick={handleRefresh}
          >
            Try again
          </button>

        </div>
      </main>
    )
  }

  return (
    <main className="storefront wishlist-page">

      <Link to="/" className="text-link back-link">
        <ArrowLeft size={19} />
        Continue shopping
      </Link>

      <div className="wishlist-heading">

        <div>
          <h1>My Wishlist</h1>

          <p>{totalItems} saved products</p>
        </div>

        {items.length > 0 && (
          <div className="wishlist-heading-actions">

            <button
              type="button"
              className="wishlist-secondary-button"
              disabled={busy}
              onClick={handleRefresh}
            >
              <RefreshCw size={17} />
              Refresh
            </button>

            <button
              type="button"
              className="wishlist-clear-button"
              disabled={busy}
              onClick={handleClearWishlist}
            >
              <Trash2 size={17} />
              Clear wishlist
            </button>

          </div>
        )}

      </div>

      {error && (
        <div className="wishlist-error" role="alert">
          {error}
        </div>
      )}

      {items.length === 0 ? (
        <div className="wishlist-empty">

          <div className="wishlist-empty-icon">
            <Heart size={52} />
          </div>

          <h2>Your wishlist is empty</h2>

          <p>
            Save the products you love
            and find them here whenever you want.
          </p>

          <Link
            to="/"
            className="wishlist-primary-button"
          >
            Explore products
          </Link>

        </div>
      ) : (
        <div className="wishlist-grid">

          {items.map(item => (
            <article
              className="wishlist-product-card"
              key={item.id}
            >

              <div className="wishlist-image-wrap">

                <Link to={`/products/${item.productId}`}>

                  <ProductImage
                    key={`${item.productId}-${item.imageUrl}`}
                    product={{
                      sku: item.sku,
                      name: item.productName,
                      imageUrl: item.imageUrl
                    }}
                  />

                </Link>

                <button
                  type="button"
                  className="wishlist-remove-heart"
                  disabled={busy}
                  onClick={() => handleRemove(item)}
                  aria-label={`Remove ${item.productName}`}
                  title="Remove from wishlist"
                >
                  <Heart
                    size={22}
                    fill="currentColor"
                  />
                </button>

              </div>

              <div className="wishlist-product-body">

                <span className="wishlist-brand">
                  {item.brand}
                </span>

                <Link to={`/products/${item.productId}`}>
                  <h3>{item.productName}</h3>
                </Link>

                <p className="wishlist-product-price">
                  {formatPrice(item.price)}
                </p>

                <span
                  className={
                    item.active && item.inStock
                      ? 'wishlist-stock available'
                      : 'wishlist-stock unavailable'
                  }
                >
                  {!item.active
                    ? 'Product unavailable'
                    : item.inStock
                      ? 'In stock'
                      : 'Out of stock'}
                </span>

                <button
                  type="button"
                  className="wishlist-primary-button"
                  disabled={
                    busy ||
                    cartBusy ||
                    cartLoading ||
                    !item.active ||
                    !item.inStock ||
                    item.availableQuantity < 1
                  }
                  onClick={() => handleMoveToCart(item)}
                >
                  <ShoppingCart size={18} />
                  Move to Cart
                </button>

              </div>

            </article>
          ))}

        </div>
      )}

      {items.length > 0 && (
        <div className="wishlist-view-cart">

          <Link
            to="/cart"
            className="wishlist-secondary-button"
          >
            <ShoppingCart size={18} />
            View Shopping Cart
          </Link>

        </div>
      )}

    </main>
  )
}