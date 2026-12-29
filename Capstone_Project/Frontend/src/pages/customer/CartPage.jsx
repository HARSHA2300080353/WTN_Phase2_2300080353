import { Link } from 'react-router-dom'

import {
  ShoppingCart,
  ArrowLeft,
  Plus,
  Minus,
  Trash2,
  RefreshCw,
  PackageCheck,
  AlertCircle
} from 'lucide-react'

import { toast } from 'sonner'

import { useCart } from '../../context/CartContext'

import ProductImage from '../../components/product/ProductImage'

import { formatPrice } from '../../utils/format'

import './CartPage.css'

export default function CartPage() {
  const {
    cart,
    items,
    totalItems,
    totalQuantity,
    totalAmount,
    checkoutEligible,
    loading,
    busy,
    error,

    refreshCart,
    updateQuantity,
    removeItem,
    clearCart
  } = useCart()

  async function handleQuantity(item, nextQuantity) {
    if (
      busy ||
      nextQuantity < 1 ||
      nextQuantity > 100
    ) {
      return
    }

    try {
      await updateQuantity(
        item.id,
        nextQuantity
      )

      toast.success('Cart quantity updated')

    } catch (requestError) {
      toast.error(requestError.message)
    }
  }

  async function handleRemove(item) {
    if (busy) return

    const confirmed = window.confirm(
      `Remove ${item.productName} from your cart?`
    )

    if (!confirmed) return

    try {
      await removeItem(item.id)

      toast.success('Product removed from cart')

    } catch (requestError) {
      toast.error(requestError.message)
    }
  }

  async function handleClear() {
    if (busy) return

    const confirmed = window.confirm(
      'Are you sure you want to clear your cart?'
    )

    if (!confirmed) return

    try {
      await clearCart()

      toast.success('Your cart has been cleared')

    } catch (requestError) {
      toast.error(requestError.message)
    }
  }

  async function handleRefresh() {
    try {
      await refreshCart()

      toast.success('Cart refreshed')

    } catch (requestError) {
      toast.error(requestError.message)
    }
  }

  if (loading) {
    return (
      <div className="empty-state">
        Loading your shopping cart...
      </div>
    )
  }

  if (!cart) {
    return (
      <main className="storefront shopping-cart-page">

        <div className="cart-empty-panel">

          <AlertCircle size={52} />

          <h2>Unable to load your cart</h2>

          <p>
            {error || 'Please refresh your shopping cart.'}
          </p>

          <button
            type="button"
            className="cart-primary-button"
            disabled={busy}
            onClick={handleRefresh}
          >
            <RefreshCw size={18} />
            {busy ? 'Refreshing...' : 'Try again'}
          </button>

        </div>

      </main>
    )
  }

  return (
    <main className="storefront shopping-cart-page">

      <Link to="/" className="text-link back-link">
        <ArrowLeft size={19} />
        Continue shopping
      </Link>

      <div className="cart-page-heading">

        <div>
          <h1>Shopping Cart</h1>

          <p>
            {totalItems} products · {totalQuantity} units
          </p>
        </div>

        {items.length > 0 && (
          <button
            type="button"
            className="cart-clear-button"
            onClick={handleClear}
            disabled={busy}
          >
            <Trash2 size={17} />
            Clear cart
          </button>
        )}

      </div>

      {error && (
        <div className="cart-page-error" role="alert">
          <AlertCircle size={20} />
          {error}
        </div>
      )}

      {items.length === 0 ? (
        <div className="cart-empty-panel">

          <div className="cart-empty-icon">
            <ShoppingCart size={52} />
          </div>

          <h2>Your shopping cart is empty</h2>

          <p>
            Explore our collections and add your
            favourite products to your cart.
          </p>

          <Link
            to="/"
            className="cart-primary-button"
          >
            Explore products
          </Link>

        </div>
      ) : (
        <div className="cart-page-grid">

          <section className="cart-items-panel">

            <div className="cart-panel-heading">

              <h2>Your products</h2>

              <button
                type="button"
                className="cart-refresh-button"
                onClick={handleRefresh}
                disabled={busy}
                aria-label="Refresh cart"
              >
                <RefreshCw size={18} />
                Refresh
              </button>

            </div>

            {items.map(item => {

              const canIncrease =
                !busy &&
                item.active &&
                item.quantity < 100 &&
                item.quantity < item.availableQuantity

              return (
                <article
                  className="cart-product-row"
                  key={item.id}
                >

                  <Link
                    to={`/products/${item.productId}`}
                    className="cart-item-image"
                  >
                    <ProductImage
                      key={`${item.productId}-${item.imageUrl}`}
                      product={{
                        sku: item.sku,
                        name: item.productName,
                        imageUrl: item.imageUrl
                      }}
                    />
                  </Link>

                  <div className="cart-item-description">

                    <p className="cart-item-brand">
                      {item.brand}
                    </p>

                    <Link to={`/products/${item.productId}`}>
                      <h3>{item.productName}</h3>
                    </Link>

                    <p className="cart-item-sku">
                      SKU: {item.sku}
                    </p>

                    <strong className="cart-unit-price">
                      {formatPrice(item.unitPrice)}
                    </strong>

                    <div
                      className={
                        item.active && item.available
                          ? 'cart-stock-status available'
                          : 'cart-stock-status unavailable'
                      }
                    >
                      {item.active && item.available ? (
                        <>
                          <PackageCheck size={15} />
                          In stock
                        </>
                      ) : (
                        <>
                          <AlertCircle size={15} />
                          {item.message ||
                            'Product unavailable'}
                        </>
                      )}
                    </div>

                    <div className="cart-item-actions">

                      <div
                        className="cart-quantity-control"
                        aria-label={`Quantity of ${item.productName}`}
                      >

                        <button
                          type="button"
                          aria-label="Decrease quantity"
                          disabled={
                            busy || item.quantity <= 1
                          }
                          onClick={() =>
                            handleQuantity(
                              item,
                              item.quantity - 1
                            )
                          }
                        >
                          <Minus size={17} />
                        </button>

                        <span aria-live="polite">
                          {item.quantity}
                        </span>

                        <button
                          type="button"
                          aria-label="Increase quantity"
                          disabled={!canIncrease}
                          onClick={() =>
                            handleQuantity(
                              item,
                              item.quantity + 1
                            )
                          }
                        >
                          <Plus size={17} />
                        </button>

                      </div>

                      <button
                        type="button"
                        className="cart-remove-button"
                        disabled={busy}
                        onClick={() =>
                          handleRemove(item)
                        }
                      >
                        <Trash2 size={16} />
                        Remove
                      </button>

                    </div>

                  </div>

                  <div className="cart-item-total">

                    <span>Subtotal</span>

                    <strong>
                      {formatPrice(item.subtotal)}
                    </strong>

                  </div>

                </article>
              )
            })}

          </section>

          <aside className="cart-summary-panel">

            <h2>Order Summary</h2>

            <div className="cart-summary-line">
              <span>Products</span>
              <strong>{totalItems}</strong>
            </div>

            <div className="cart-summary-line">
              <span>Total quantity</span>
              <strong>{totalQuantity}</strong>
            </div>

            <div className="cart-summary-line">
              <span>Subtotal</span>

              <strong>
                {formatPrice(totalAmount)}
              </strong>
            </div>

            <div className="cart-summary-line">

              <span>Delivery charges</span>

              <small>
                Calculated at checkout
              </small>

            </div>

            <div
              className="cart-summary-total"
              aria-live="polite"
            >
              <span>Cart subtotal</span>

              <strong>
                {formatPrice(totalAmount)}
              </strong>
            </div>

            {checkoutEligible ? (
              <div className="cart-checkout-ready">
                <PackageCheck size={18} />
                Your cart is ready for checkout.
              </div>
            ) : (
              <div className="cart-checkout-warning">
                <AlertCircle size={18} />
                Resolve unavailable items before checkout.
              </div>
            )}

            {checkoutEligible && !busy ? (
  <Link
    to="/checkout"
    className="cart-primary-button"
  >
    Proceed to Checkout
  </Link>
) : (
  <button
    type="button"
    className="cart-primary-button"
    disabled
  >
    Proceed to Checkout
  </button>
)}

<p className="cart-summary-note">
  Delivery charges and final billing
  are calculated during checkout.
</p>

            <Link
              to="/"
              className="cart-continue-link"
            >
              Continue shopping
            </Link>

          </aside>

        </div>
      )}

    </main>
  )
}