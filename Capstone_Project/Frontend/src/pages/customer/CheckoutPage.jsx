import {
  useEffect,
  useRef,
  useState
} from 'react'
import PaymentPanel from '../../components/payment/PaymentPanel'
import { Link, useNavigate } from 'react-router-dom'


import { paymentApi } from '../../api/paymentApi'
import {
  ArrowLeft,
  ArrowRight,
  MapPin,
  PackageCheck,
  ShoppingBag,
  CheckCircle2,
  AlertCircle,
  Lock,
  RefreshCw,
} from 'lucide-react'

import { toast } from 'sonner'

import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import ExpectedDeliveryCard from '../../components/delivery/ExpectedDeliveryCard'
import { cartApi } from '../../api/cartApi'
import { userApi } from '../../api/userApi'
import { orderApi } from '../../api/orderApi'

import { getErrorMessage } from '../../api/client'
import { formatPrice } from '../../utils/format'
import { estimateShippingCharge } from '../../utils/shipping'

import ProductImage from '../../components/product/ProductImage'

import './CheckoutPage.css'

function readCheckoutSession(key) {
  try {
    return JSON.parse(
      sessionStorage.getItem(key) || 'null'
    )
  } catch {
    return null
  }
}

function cartSignature(validation) {
  return JSON.stringify({
    totalAmount: Number(validation.totalAmount),

    items: validation.items
      .map(item => ({
        productId: Number(item.productId),

        quantity: item.requestedQuantity,

        unitPrice: Number(item.unitPrice)
      }))
      .sort(
        (first, second) =>
          first.productId - second.productId
      )
  })
}

export default function CheckoutPage() {
  const { user } = useAuth()

  const navigate = useNavigate()

  const [paymentBusy, setPaymentBusy] =
    useState(false)

  const {
    items: cartItems,
    busy: cartBusy,
    loading: cartLoading
  } = useCart()

  const checkoutKey =
    `shopverse_checkout_${user.userId}`

  const [marker, setMarker] = useState(
    () => readCheckoutSession(checkoutKey)
  )

  const [result, setResult] = useState(null)

  const [revision, setRevision] = useState(0)

  const [selectedId, setSelectedId] = useState('')

  const [busy, setBusy] = useState(false)

  const [error, setError] = useState('')

  const [placedOrder, setPlacedOrder] = useState(null)

  const [orderLoadError, setOrderLoadError] =
    useState('')

  const [orderRevision, setOrderRevision] = useState(0)

  const operationLock = useRef(false)

  const loading = result?.revision !== revision

  const validation = loading
    ? null
    : result?.validation

  const addresses = loading
    ? []
    : result?.addresses || []

  const selectedAddress =
    addresses.find(
      address =>
        String(address.id) === selectedId
    ) ||
    addresses.find(
      address => address.defaultAddress
    ) ||
    addresses[0]

  const subtotal = Number(
    validation?.totalAmount || 0
  )

  const shippingCharge =
    estimateShippingCharge(subtotal)

  const totalAmount = subtotal + shippingCharge

  const canPlaceOrder = Boolean(
    validation?.valid &&
    validation.items.length > 0 &&
    selectedAddress &&
    !busy &&
    !loading &&
    !cartBusy &&
    !cartLoading &&
    !marker
  )

  useEffect(() => {
    if (marker) return

    const controller = new AbortController()

    Promise.all([
      cartApi.validateCheckout(
        controller.signal
      ),

      userApi.getAddresses(
        controller.signal
      )
    ])
      .then(([cartResponse, addressResponse]) => {
        if (controller.signal.aborted) return

        setResult({
          revision,
          validation: cartResponse.data,
          addresses: addressResponse.data,
          error: ''
        })
      })
      .catch(requestError => {
        if (controller.signal.aborted) return

        setResult({
          revision,
          validation: null,
          addresses: [],
          error: getErrorMessage(requestError)
        })
      })

    return () => controller.abort()

  }, [revision, marker])

  const existingOrderId = marker?.orderId

  useEffect(() => {
    if (!existingOrderId) return

    const controller = new AbortController()

    orderApi
      .getOrder(
        existingOrderId,
        controller.signal
      )
      .then(response => {
        if (controller.signal.aborted) return

        setPlacedOrder(response.data)
        setOrderLoadError('')
      })
      .catch(requestError => {
        if (controller.signal.aborted) return

        setOrderLoadError(
          getErrorMessage(requestError)
        )
      })

    return () => controller.abort()

  }, [existingOrderId, orderRevision])

  function refreshCheckout() {
    setError('')
    setRevision(value => value + 1)
  }

  function saveMarker(value) {
    sessionStorage.setItem(
      checkoutKey,
      JSON.stringify(value)
    )

    setMarker(value)
  }

  function resetCheckout() {
  sessionStorage.removeItem(checkoutKey)

  setMarker(null)
  setPlacedOrder(null)
  setResult(null)
  setSelectedId('')
  setError('')
  setOrderLoadError('')

  setRevision(value => value + 1)

  navigate('/cart')
}

async function handleCancelOrder() {
  if (
    !placedOrder ||
    busy ||
    paymentBusy ||
    operationLock.current
  ) {
    return
  }

  const confirmed = window.confirm(
    'Cancel this order and return to your shopping cart?'
  )

  if (!confirmed) return

  operationLock.current = true

  setBusy(true)
  setError('')

  try {
    const latestResponse = await orderApi.getOrder(
      placedOrder.id
    )

    const latestOrder = latestResponse.data

    if (latestOrder.status === 'CANCELLED') {
      resetCheckout()
      return
    }

    if (
      latestOrder.paymentStatus !== 'PENDING' ||
      ![
        'PENDING_PAYMENT',
        'RELEASE_PENDING'
      ].includes(latestOrder.status)
    ) {
      throw new Error(
        'This order cannot be cancelled in its current state.'
      )
    }

    const response = await orderApi.cancelOrder(
      latestOrder.id,
      'Customer requested to modify cart items'
    )

    const cancelledOrder = response.data

    setPlacedOrder(cancelledOrder)

    if (
      cancelledOrder.status !== 'CANCELLED' ||
      cancelledOrder.inventoryReserved === true
    ) {
      throw new Error(
        'Order cancellation is not yet complete.'
      )
    }

    toast.success(
      'Order cancelled and inventory released.'
    )

    resetCheckout()

  } catch (requestError) {
    const message = getErrorMessage(requestError)

    setError(message)
    toast.error(message)

    setOrderRevision(value => value + 1)

  } finally {
    operationLock.current = false
    setBusy(false)
  }
}

async function handleSeparateCheckout() {
  if (
    !placedOrder ||
    busy ||
    paymentBusy ||
    operationLock.current
  ) {
    return
  }

  const confirmed = window.confirm(
    'Start a separate checkout? Your previous order ' +
    'will remain pending with its inventory reserved. ' +
    'It will not be cancelled or changed.'
  )

  if (!confirmed) return

  operationLock.current = true

  setBusy(true)
  setError('')

  try {
    const latestResponse = await orderApi.getOrder(
      placedOrder.id
    )

    const latestOrder = latestResponse.data

    if (
      latestOrder.status !== 'PAYMENT_IN_PROGRESS' ||
      latestOrder.paymentStatus !== 'PENDING'
    ) {
      throw new Error(
        'Order status has changed. Refresh before continuing.'
      )
    }

    const proofKey =
      `shopverse_payment_${user.userId}_${latestOrder.id}`

    if (sessionStorage.getItem(proofKey)) {
      throw new Error(
        'Complete payment verification before starting another checkout.'
      )
    }

    const paymentResponse = await paymentApi.getPayment(
      latestOrder.id
    )

    const payment = paymentResponse.data

    if (
      payment.status !== 'PENDING' ||
      payment.razorpayPaymentId
    ) {
      throw new Error(
        'Check the existing payment before starting another checkout.'
      )
    }

    toast.info(
      'Previous order retained. You can now prepare a new checkout.'
    )

    resetCheckout()

  } catch (requestError) {
    const message = getErrorMessage(requestError)

    setError(message)
    toast.error(message)

    setOrderRevision(value => value + 1)

  } finally {
    operationLock.current = false
    setBusy(false)
  }
}

  async function handlePlaceOrder() {
    if (!canPlaceOrder || operationLock.current) {
      return
    }

    operationLock.current = true

    setBusy(true)
    setError('')

    try {
      // Validate cart immediately before order placement

      const validationResponse =
        await cartApi.validateCheckout()

      const latest = validationResponse.data

      if (
        !latest.valid ||
        cartSignature(latest) !== cartSignature(validation)
      ) {
        setResult(previous => ({
          ...previous,
          validation: latest
        }))

        setError(
          'Your cart has changed. ' +
          'Please review the updated checkout details.'
        )

        return
      }

      // Record a pending submission before sending POST

      saveMarker({
        state: 'SUBMITTING',
        startedAt: new Date().toISOString()
      })

      // Backend creates the order and reserves inventory

      const response = await orderApi.placeOrder(
        selectedAddress.id
      )

      const order = response.data

      setPlacedOrder(order)

      saveMarker({
        state: 'PLACED',
        orderId: order.id
      })

      toast.success(
        'Order created successfully'
      )

    } catch (requestError) {
      setError(getErrorMessage(requestError))

      toast.error(
        getErrorMessage(requestError)
      )

    } finally {
      operationLock.current = false

      setBusy(false)
    }
  }

  // A previous submission must not be blindly repeated

  if (marker && !existingOrderId) {
    return (
      <main className="storefront checkout-page">

        <section className="checkout-result-panel">

          <AlertCircle size={50} />

          <h1>
            {busy
              ? 'Creating your order...'
              : 'Order submission requires verification'}
          </h1>

          <p>
            {busy
              ? 'Please wait while the server reserves your products.'
              : 'A previous order request may have reached the server. Check its status before submitting another order.'}
          </p>

          {error && (
            <div
              className="checkout-error"
              role="alert"
            >
              {error}
            </div>
          )}

          {!busy && (
            <p>
              Contact the developer or inspect recent
              orders before retrying.
            </p>
          )}

        </section>

      </main>
    )
  }

  // Show the confirmed order and actual server billing

  if (existingOrderId) {
    return (
      <main className="storefront checkout-page">

        <section className="checkout-result-panel">

          {placedOrder ? (
            <>
              <div className="checkout-success-icon">
                <CheckCircle2 size={58} />
              </div>

              <h1>Order details</h1>

              <p>
                {placedOrder.orderNumber}
              </p>

              <div className="checkout-order-details">

                <div>
                  <span>Order ID</span>
                  <strong>{placedOrder.id}</strong>
                </div>

                <div>
                  <span>Order status</span>
                  <strong>{placedOrder.status}</strong>
                </div>

                <div>
                  <span>Payment status</span>
                  <strong>
                    {placedOrder.paymentStatus}
                  </strong>
                </div>

                <div>
                  <span>Subtotal</span>
                  <strong>
                    {formatPrice(placedOrder.subtotal)}
                  </strong>
                </div>

                <div>
                  <span>Delivery charges</span>
                  <strong>
                    {Number(placedOrder.shippingCharge) === 0
                      ? 'FREE'
                      : formatPrice(
                          placedOrder.shippingCharge
                        )}
                  </strong>
                </div>

                <div className="checkout-created-total">
                  <span>Total amount</span>
                  <strong>
                    {formatPrice(placedOrder.totalAmount)}
                  </strong>
                </div>

              </div>
{placedOrder.paymentStatus === 'PENDING' &&
  [
    'PENDING_PAYMENT',
    'PAYMENT_IN_PROGRESS'
  ].includes(placedOrder.status) &&
  !busy && (
    <PaymentPanel
      key={placedOrder.id}

      order={placedOrder}

      onBusyChange={setPaymentBusy}

      onPaymentVerified={() => {
        setOrderRevision(
          previous => previous + 1
        )
      }}
    />
)}

{placedOrder.paymentStatus === 'PAID' && (
  <div className="payment-completed">

    <CheckCircle2 size={23} />

    <span>
      {placedOrder.inventoryConfirmed
        ? 'Payment successful and order confirmed.'
        : 'Payment received. Order confirmation pending.'
      }
    </span>

  </div>
)}

<ExpectedDeliveryCard order={placedOrder} />

{placedOrder.status === 'CANCELLED' && (
  <div className="checkout-payment-notice">
    <AlertCircle size={22} />

    <p>
      This order has been cancelled.
      You can safely start a new checkout.
    </p>
  </div>
)}

<div className="checkout-order-actions">

  {placedOrder.paymentStatus === 'PENDING' &&
    [
      'PENDING_PAYMENT',
      'RELEASE_PENDING'
    ].includes(placedOrder.status) && (

      <button
        type="button"
        className="checkout-cancel-button"
        disabled={busy || paymentBusy}
        onClick={handleCancelOrder}
      >
        {busy
          ? 'Cancelling order...'
          : placedOrder.status === 'RELEASE_PENDING'
            ? 'Retry cancellation'
            : 'Cancel order and return to cart'
        }
      </button>

  )}

  {placedOrder.status === 'PAYMENT_IN_PROGRESS' &&
    placedOrder.paymentStatus === 'PENDING' && (

      <>
        <button
          type="button"
          className="checkout-secondary-button"
          disabled={busy || paymentBusy}
          onClick={handleSeparateCheckout}
        >
          <ShoppingBag size={18} />

          Start separate checkout
        </button>

        <p className="checkout-action-note">
          Your existing unpaid order will be retained.
          Starting a separate checkout will not cancel it
          or release its reserved inventory.
        </p>
      </>

  )}

  {(
    placedOrder.status === 'CANCELLED' ||
    (
      placedOrder.paymentStatus === 'PAID' &&
      placedOrder.inventoryConfirmed
    )
  ) && (

    <button
      type="button"
      className="checkout-primary-button"
      disabled={busy || paymentBusy}
      onClick={resetCheckout}
    >
      <ShoppingBag size={18} />

      Return to shopping cart
    </button>

  )}

  {error && (
    <div
      className="checkout-error"
      role="alert"
    >
      {error}
    </div>
  )}

</div>


              <button
                type="button"
                className="checkout-secondary-button"
                onClick={() =>
                  setOrderRevision(value => value + 1)
                }
              >
                <RefreshCw size={18} />
                Refresh order status
              </button>

              {orderLoadError && (
                <p className="checkout-error">
                  {orderLoadError}
                </p>
              )}

            </>
          ) : (
            <>
              <h2>
                {orderLoadError
                  ? 'Unable to load order details'
                  : 'Loading your order...'}
              </h2>

              {orderLoadError && (
                <>
                  <p>{orderLoadError}</p>

                  <button
                    type="button"
                    className="checkout-secondary-button"
                    onClick={() =>
                      setOrderRevision(value => value + 1)
                    }
                  >
                    Try again
                  </button>
                </>
              )}
            </>
          )}

        </section>

      </main>
    )
  }

  if (loading) {
    return (
      <div className="empty-state">
        Validating checkout...
      </div>
    )
  }

  if (result?.error) {
    return (
      <main className="storefront checkout-page">

        <section className="checkout-result-panel">

          <AlertCircle size={48} />

          <h2>Unable to prepare checkout</h2>

          <p>{result.error}</p>

          <button
            type="button"
            className="checkout-primary-button"
            onClick={refreshCheckout}
          >
            Try again
          </button>

          <Link to="/account">
            Manage your profile and addresses
          </Link>

          <Link to="/cart">Return to cart</Link>

        </section>

      </main>
    )
  }

  return (
    <main className="storefront checkout-page">

      <Link
        to="/cart"
        className="text-link back-link"
      >
        <ArrowLeft size={19} />
        Back to shopping cart
      </Link>

      <div className="checkout-steps">

        <span className="checkout-step-complete">
          <CheckCircle2 size={20} />
          Cart
        </span>

        <ArrowRight size={16} />

        <span className="checkout-step-active">
          Checkout
        </span>

        <ArrowRight size={16} />

        <span>Payment</span>

      </div>

      <div className="checkout-heading">

        <h1>Checkout</h1>

        <p>
          Select a delivery address
          and review your order.
        </p>

      </div>

      {error && (
        <div
          className="checkout-error"
          role="alert"
        >
          <AlertCircle size={19} />
          {error}
        </div>
      )}

      <div className="checkout-grid">

        <div className="checkout-content">

          <section className="checkout-panel">

            <div className="checkout-panel-heading">

              <MapPin size={25} />

              <div>
                <h2>Delivery Address</h2>

                <p>
                  Choose where to receive
                  your order.
                </p>
              </div>

            </div>

            {addresses.length === 0 ? (
              <div className="checkout-address-empty">

                <p>No delivery addresses available.</p>

                <Link
                  to="/account#saved-addresses"
                  className="checkout-secondary-button"
                >
                  Add delivery address
                </Link>

              </div>
            ) : (
              <div className="checkout-address-list">

                {addresses.map(address => (
                  <label
                    key={address.id}
                    className={
                      `checkout-address-card ${
                        selectedAddress?.id === address.id
                          ? 'selected'
                          : ''
                      }`
                    }
                  >

                    <input
                      type="radio"
                      name="deliveryAddress"
                      value={address.id}
                      checked={
                        selectedAddress?.id === address.id
                      }
                      disabled={busy}
                      onChange={event =>
                        setSelectedId(event.target.value)
                      }
                    />

                    <div className="checkout-address-content">

                      <div className="checkout-address-type">

                        <strong>
                          {address.addressType}
                        </strong>

                        {address.defaultAddress && (
                          <span>Default</span>
                        )}

                      </div>

                      <h3>{address.fullName}</h3>

                      <p>{address.addressLine}</p>

                      <p>
                        {address.city}, {address.state}
                        {' – '}{address.postalCode}
                      </p>

                      <p>{address.country}</p>

                      <strong className="checkout-phone">
                        {address.phone}
                      </strong>

                    </div>

                  </label>
                ))}

              </div>
            )}

            <Link
              to="/account#saved-addresses"
              className="checkout-manage-link"
            >
              Manage delivery addresses
            </Link>

          </section>

          <section className="checkout-panel">

            <div className="checkout-panel-heading">

              <ShoppingBag size={25} />

              <div>
                <h2>Review Your Order</h2>

                <p>
                  {validation.totalItems} products ·
                  {' '}{validation.totalQuantity} units
                </p>
              </div>

            </div>

            {validation.items.map(item => {

              const cartProduct = cartItems.find(
                product =>
                  product.productId === item.productId
              )

              return (
                <article
                  className="checkout-product"
                  key={item.productId}
                >

                  <div className="checkout-product-image">

                    <ProductImage
                      product={{
                        name: item.productName,
                        sku: cartProduct?.sku,
                        imageUrl: cartProduct?.imageUrl
                      }}
                    />

                  </div>

                  <div className="checkout-product-info">

                    <Link
                      to={`/products/${item.productId}`}
                    >
                      <h3>{item.productName}</h3>
                    </Link>

                    <p>
                      Quantity: {item.requestedQuantity}
                    </p>

                    <p>
                      {formatPrice(item.unitPrice)}
                      {' '}per unit
                    </p>

                    <span className={
                      item.valid
                        ? 'checkout-stock-valid'
                        : 'checkout-stock-invalid'
                    }>
                      {item.valid
                        ? 'Ready for checkout'
                        : item.message}
                    </span>

                  </div>

                  <strong>
                    {formatPrice(item.subtotal)}
                  </strong>

                </article>
              )
            })}

            {!validation.valid && (
              <div className="checkout-error">

                <div>
                  <strong>Checkout validation failed</strong>

                  {validation.errors.map((message, index) => (
                    <p key={index}>{message}</p>
                  ))}

                  <Link to="/cart">
                    Return to cart and resolve issues
                  </Link>
                </div>

              </div>
            )}

          </section>

        </div>

        <aside className="checkout-summary-panel">

          <h2>Billing Summary</h2>

          <div className="checkout-summary-row">
            <span>Total quantity</span>
            <strong>{validation.totalQuantity}</strong>
          </div>

          <div className="checkout-summary-row">

            <span>Items subtotal</span>

            <strong>{formatPrice(subtotal)}</strong>

          </div>

          <div className="checkout-summary-row">

            <span>Delivery charges</span>

            {shippingCharge === 0 && subtotal > 0 ? (
              <span className="checkout-free-delivery">
                FREE
              </span>
            ) : (
              <strong>
                {formatPrice(shippingCharge)}
              </strong>
            )}

          </div>

          <div className="checkout-summary-total">

            <span>Estimated total</span>

            <strong>
              {formatPrice(totalAmount)}
            </strong>

          </div>

          <p className="checkout-billing-note">
            Free delivery on orders of ₹500 or more.
            Final pricing is confirmed by the server.
          </p>

          {validation.valid && (
            <div className="checkout-ready">

              <PackageCheck size={19} />

              All products are ready for checkout.

            </div>
          )}

          <button
            type="button"
            className="checkout-primary-button"
            disabled={!canPlaceOrder}
            onClick={handlePlaceOrder}
          >
            {busy
              ? 'Creating order...'
              : 'Place Order'}

            <ArrowRight size={18} />
          </button>

          <button
            type="button"
            className="checkout-secondary-button"
            disabled={busy}
            onClick={refreshCheckout}
          >
            <RefreshCw size={17} />
            Revalidate checkout
          </button>

          <div className="checkout-security">

            <Lock size={16} />

            Payment will use Razorpay Test Mode.

          </div>

        </aside>

      </div>

    </main>
  )
}