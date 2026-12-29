import {
  useEffect,
  useRef,
  useState
} from 'react'

import {
  Link,
  useParams
} from 'react-router-dom'

import {
  ArrowLeft,
  MapPin,
  Package,
  RefreshCw,
  Truck,
  CheckCircle2
} from 'lucide-react'

import { orderApi } from '../../api/orderApi'
import ExpectedDeliveryCard from '../../components/delivery/ExpectedDeliveryCard'
import { getErrorMessage } from '../../api/client'

import { formatPrice } from '../../utils/format'

import ProductImage from '../../components/product/ProductImage'

import PaymentPanel from '../../components/payment/PaymentPanel'

import { orderDate } from './orderPresentation'
import { StatusBadge } from './MyOrdersPage'

import './OrdersPage.css'

export default function OrderDetailsPage() {
  const { id } = useParams()

  const [revision, setRevision] = useState(0)

  const [result, setResult] = useState(null)

  const [cancelBusy, setCancelBusy] =
    useState(false)

  const [cancelError, setCancelError] =
    useState('')

  const [paymentBusy, setPaymentBusy] =
    useState(false)

  const cancelLock = useRef(false)

  const requestKey =
    `${id}-${revision}`

  const loading =
    result?.key !== requestKey

  const order = loading
    ? null
    : result?.order

  const error = loading
    ? ''
    : result?.error

  useEffect(() => {

    const controller =
      new AbortController()

    orderApi
      .getOrder(id, controller.signal)

      .then(response => {

        if (controller.signal.aborted) return

        setResult({
          key: requestKey,
          order: response.data,
          error: ''
        })

      })

      .catch(requestError => {

        if (controller.signal.aborted) return

        setResult({
          key: requestKey,
          order: null,
          error: getErrorMessage(requestError)
        })

      })

    return () => controller.abort()

  }, [id, requestKey])

  function refreshOrder() {
    setRevision(value => value + 1)
  }

  async function handleCancelOrder() {

    if (
      !order ||
      paymentBusy ||
      cancelLock.current
    ) {
      return
    }

    if (
      order.paymentStatus !== 'PENDING' ||

      ![
        'PENDING_PAYMENT',
        'RELEASE_PENDING'
      ].includes(order.status)
    ) {

      setCancelError(
        'This order cannot be cancelled in its current state.'
      )

      return
    }

    const confirmed = window.confirm(
      'Are you sure you want to cancel this order?'
    )

    if (!confirmed) return

    cancelLock.current = true

    setCancelBusy(true)

    setCancelError('')

    try {

      const response =
        await orderApi.cancelOrder(
          order.id,
          'Cancelled by customer'
        )

      if (
        response.data.status !== 'CANCELLED'
      ) {

        throw new Error(
          'Cancellation is not yet complete.'
        )

      }

    } catch (requestError) {

      setCancelError(
        getErrorMessage(requestError)
      )

    } finally {

      cancelLock.current = false

      setCancelBusy(false)

      refreshOrder()

    }
  }

  if (loading) {

    return (

      <div className="orders-empty">

        Loading order details...

      </div>

    )
  }

  if (!order) {

    return (

      <main className="storefront orders-page">

        <div className="orders-empty">

          <p role="alert">
            {error}
          </p>

          <Link to="/orders">

            Back to my orders

          </Link>

          <button
            type="button"
            className="orders-secondary-button"
            onClick={refreshOrder}
          >

            Try again

          </button>

        </div>

      </main>

    )
  }

  const address = order.shippingAddress

  const canTrack =

    order.status !== 'CANCELLED' &&

    (
      order.paymentStatus === 'PAID' ||

      [
        'CONFIRMED',
        'PROCESSING',
        'SHIPPED',
        'OUT_FOR_DELIVERY',
        'DELIVERED'
      ].includes(order.status)
    )

  const canCancel =

    order.paymentStatus === 'PENDING' &&

    [
      'PENDING_PAYMENT',
      'RELEASE_PENDING'
    ].includes(order.status)

  const canPay =

    order.paymentStatus === 'PENDING' &&

    [
      'PENDING_PAYMENT',
      'PAYMENT_IN_PROGRESS'
    ].includes(order.status)

  return (

    <main className="storefront orders-page">

      <Link
        to="/orders"
        className="orders-back"
      >

        <ArrowLeft size={18} />

        Back to my orders

      </Link>

      <div className="orders-heading">

        <div>

          <h1>Order #{order.id}</h1>

          <p>

            Placed on {orderDate(order.createdAt)}

          </p>

          <p>

            {order.orderNumber}

          </p>

        </div>

        <StatusBadge
          status={order.status}
        />

      </div>

      <div className="order-detail-layout">

        <section className="order-detail-main">

          <div className="order-detail-panel">

            <h2>

              <Package size={22} />

              Purchased products

            </h2>

            {order.items?.map(item => (

              <div
                className="ordered-product"
                key={item.id}
              >

                <ProductImage

                  key={item.productId}

                  product={{
                    id: item.productId,
                    sku: item.sku,
                    name: item.productName,
                    imageUrl: item.imageUrl
                  }}

                />

                <div className="ordered-product-info">

                  <small>
                    {item.brand}
                  </small>

                  <Link
                    to={`/products/${item.productId}`}
                  >

                    {item.productName}

                  </Link>

                  <p>

                    Quantity: {item.quantity}

                  </p>

                  <small>

                    {formatPrice(item.unitPrice)} each

                  </small>

                </div>

                <strong>

                  {formatPrice(item.subtotal)}

                </strong>

              </div>

            ))}

          </div>

          {address && (

            <div className="order-detail-panel">

              <h2>

                <MapPin size={22} />

                Delivery address

              </h2>

              <div className="order-address">

                <strong>

                  {address.fullName}

                </strong>

                <p>

                  {address.addressLine}

                </p>

                <p>

                  {address.city}, {address.state}

                  {' – '}

                  {address.postalCode}

                </p>

                <p>

                  {address.country}

                </p>

                <p>

                  {address.phone}

                </p>

              </div>

            </div>

          )}

        </section>

        <aside className="order-detail-summary">

          <div className="order-detail-panel">

            <h2>Order summary</h2>

            <div className="order-summary-row">

              <span>Order status</span>

              <StatusBadge
                status={order.status}
              />

            </div>

            <div className="order-summary-row">

              <span>Payment status</span>

              <StatusBadge
                status={order.paymentStatus}
              />

            </div>

            <div className="order-summary-row">

              <span>Products</span>

              <strong>
                {order.totalItems}
              </strong>

            </div>

            <div className="order-summary-row">

              <span>Total quantity</span>

              <strong>
                {order.totalQuantity}
              </strong>

            </div>

            <div className="order-summary-row">

              <span>Subtotal</span>

              <strong>

                {formatPrice(order.subtotal)}

              </strong>

            </div>

            <div className="order-summary-row">

              <span>Delivery charges</span>

              <strong>

                {Number(order.shippingCharge) === 0
                  ? 'FREE'
                  : formatPrice(order.shippingCharge)
                }

              </strong>

            </div>

            <div className="order-summary-total">

              <span>Total amount</span>

              <strong>

                {formatPrice(order.totalAmount)}

              </strong>

            </div>

            {order.paymentStatus === 'PAID' && (

              <div className="order-paid-message">

                <CheckCircle2 size={17} />

                {' '}

                {order.inventoryConfirmed

                  ? 'Payment verified successfully'

                  : 'Payment received. Order confirmation pending.'

                }

              </div>

            )}

          </div>

<ExpectedDeliveryCard order={order} />


          {canTrack && (

            <Link

              to={`/orders/${order.id}/tracking`}

              className="orders-primary-button"

              style={{
                width: '100%',
                boxSizing: 'border-box',
                marginTop: '15px'
              }}

            >

              <Truck size={20} />

              Track order

            </Link>

          )}

          {canPay && !cancelBusy && (

            <PaymentPanel

              key={order.id}

              order={order}

              onPaymentVerified={refreshOrder}

              onBusyChange={setPaymentBusy}

            />

          )}

          {canCancel && (

            <button

              type="button"

              className="order-cancel-button"

              disabled={
                cancelBusy || paymentBusy
              }

              onClick={handleCancelOrder}

            >

              {cancelBusy

                ? 'Cancelling order...'

                : order.status === 'RELEASE_PENDING'

                  ? 'Retry cancellation'

                  : 'Cancel order'

              }

            </button>

          )}

          {cancelError && (

            <div
              className="order-cancel-error"
              role="alert"
            >

              {cancelError}

            </div>

          )}

          {order.status === 'CANCELLED' && (

            <div className="order-cancel-message">

              This order has been cancelled.

              {order.cancellationReason && (

                <p>

                  {order.cancellationReason}

                </p>

              )}

            </div>

          )}

          <button

            type="button"

            className="orders-secondary-button"

            onClick={refreshOrder}

            disabled={
              cancelBusy || paymentBusy
            }

          >

            <RefreshCw size={17} />

            Refresh order status

          </button>

        </aside>

      </div>

    </main>

  )
}