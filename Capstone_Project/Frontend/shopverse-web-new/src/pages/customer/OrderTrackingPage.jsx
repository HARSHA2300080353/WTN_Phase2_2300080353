import { useEffect, useState } from 'react'

import { Link, useParams } from 'react-router-dom'

import {
  ArrowLeft,
  CheckCircle2,
  Package,
  Truck,
  MapPin,
  PackageCheck,
  RefreshCw,
  Clock3,
  CalendarDays,
  AlertCircle
} from 'lucide-react'

import { orderApi } from '../../api/orderApi'
import { deliveryApi } from '../../api/deliveryApi'
import { getErrorMessage } from '../../api/client'
import { formatPrice } from '../../utils/format'

import ProductImage from '../../components/product/ProductImage'

import { statusLabel, orderDate } from './orderPresentation'
import { StatusBadge } from './MyOrdersPage'

import './OrdersPage.css'
import './OrderTrackingPage.css'

const stages = [

  {
    status: 'CONFIRMED',
    label: 'Order confirmed',
    icon: CheckCircle2
  },

  {
    status: 'PROCESSING',
    label: 'Processing',
    icon: Package
  },

  {
    status: 'SHIPPED',
    label: 'Shipped',
    icon: Truck
  },

  {
    status: 'OUT_FOR_DELIVERY',
    label: 'Out for delivery',
    icon: MapPin
  },

  {
    status: 'DELIVERED',
    label: 'Delivered',
    icon: PackageCheck
  }
]

function formatTrackingTime(value) {
  if (!value) return ''

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return ''
  }

  return date.toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit'
  })
}

export default function OrderTrackingPage() {
  const { id } = useParams()

  const [revision, setRevision] = useState(0)

  const [result, setResult] = useState(null)

  const requestKey = `${id}-${revision}`

  const loading = result?.key !== requestKey

  const order = loading ? null : result?.order

  const shipment = loading ? null : result?.shipment

  const history = loading
    ? []
    : result?.history || []

  const error = loading ? '' : result?.error

  const shipmentError = loading
    ? ''
    : result?.shipmentError

  const historyError = loading
    ? ''
    : result?.historyError

  useEffect(() => {
    const controller = new AbortController()

    async function loadTracking() {
      try {
        const orderResponse = await orderApi.getOrder(
          id,
          controller.signal
        )

        if (controller.signal.aborted) return

        const currentOrder = orderResponse.data

        let currentShipment = null
        let currentHistory = []
        let shipmentMessage = ''
        let historyMessage = ''

        if (currentOrder.paymentStatus === 'PAID') {

          try {
            const shipmentResponse =
              await deliveryApi.getShipment(
                id,
                controller.signal
              )

            currentShipment = shipmentResponse.data

          } catch (requestError) {

            if (controller.signal.aborted) return

            if (requestError.response?.status !== 404) {
              shipmentMessage =
                getErrorMessage(requestError)
            }
          }

          if (currentShipment) {

            try {
              const historyResponse =
                await deliveryApi.getTrackingHistory(
                  id,
                  controller.signal
                )

              currentHistory = Array.isArray(
                historyResponse.data
              )
                ? historyResponse.data
                : []

            } catch (requestError) {

              if (controller.signal.aborted) return

              historyMessage =
                getErrorMessage(requestError)
            }
          }
        }

        if (controller.signal.aborted) return

        setResult({
          key: requestKey,
          order: currentOrder,
          shipment: currentShipment,
          history: currentHistory,
          error: '',
          shipmentError: shipmentMessage,
          historyError: historyMessage
        })

      } catch (requestError) {

        if (controller.signal.aborted) return

        setResult({
          key: requestKey,
          order: null,
          shipment: null,
          history: [],
          error: getErrorMessage(requestError)
        })
      }
    }

    loadTracking()

    return () => controller.abort()

  }, [id, requestKey])

  function refreshTracking() {
    setRevision(value => value + 1)
  }

  if (loading) {
    return (
      <div className="orders-empty">
        Loading order tracking...
      </div>
    )
  }

  if (!order) {
    return (
      <main className="storefront tracking-page">

        <div className="orders-empty">

          <p role="alert">{error}</p>

          <Link to="/orders">
            Back to my orders
          </Link>

        </div>

      </main>
    )
  }

  const currentStatus =
    shipment?.status || order.status

  const currentStage = stages.findIndex(
    stage => stage.status === currentStatus
  )

  const sortedHistory = [...history].sort(
    (first, second) =>
      new Date(second.createdAt).getTime() -
      new Date(first.createdAt).getTime()
  )

  return (
    <main className="storefront tracking-page">

      <Link
        to={`/orders/${order.id}`}
        className="orders-back"
      >
        <ArrowLeft size={18} />
        Back to order details
      </Link>

      <div className="orders-heading">

        <div>
          <h1>Track your order</h1>

          <p>
            Order #{order.id} · {order.orderNumber}
          </p>
        </div>

        <button
          type="button"
          className="orders-secondary-button"
          onClick={refreshTracking}
        >
          <RefreshCw size={17} />
          Refresh tracking
        </button>

      </div>

      <div className="tracking-layout">

        <section className="tracking-main">

          <div className="tracking-panel">

            <div className="tracking-panel-heading">

              <h2>Delivery progress</h2>

              <StatusBadge status={currentStatus} />

            </div>

            {shipmentError && (

              <div
                className="tracking-notice"
                role="alert"
              >
                <AlertCircle size={21} />

                <span>
                  Unable to retrieve shipment details:
                  {' '}{shipmentError}.
                  Showing order status instead.
                </span>
              </div>

            )}

            {order.paymentStatus !== 'PAID' ? (

              <div className="tracking-notice">

                <Clock3 size={22} />

                <span>
                  Delivery tracking will be available
                  after successful payment.
                </span>

              </div>

            ) : currentStage === -1 ? (

              <div className="tracking-notice">
                <AlertCircle size={22} />

                <span>
                  Your order is awaiting confirmation.
                </span>
              </div>

            ) : (

              <div className="tracking-timeline">

                {stages.map((stage, index) => {

                  const Icon = stage.icon

                  const completed =
                    index <= currentStage

                  const current =
                    index === currentStage

                  const event = sortedHistory.find(
                    item => item.status === stage.status
                  )

                  const timestamp =
                    event?.createdAt ||
                    (
                      stage.status === 'CONFIRMED'
                        ? order.confirmedAt
                        : null
                    )

                  return (

                    <div
                      key={stage.status}
                      className={
                        `tracking-step ${
                          completed
                            ? 'tracking-step-complete'
                            : ''
                        } ${
                          current
                            ? 'tracking-step-current'
                            : ''
                        }`
                      }
                    >

                      <div className="tracking-step-icon">
                        <Icon size={23} />
                      </div>

                      <div className="tracking-step-content">

                        <h3>{stage.label}</h3>

                        <p>
                          {completed
                            ? event?.description ||
                              'Stage completed'
                            : 'Awaiting update'}
                        </p>

                        {event?.location && (
                          <small>{event.location}</small>
                        )}

                        {timestamp && (
                          <small>
                            {formatTrackingTime(timestamp)}
                          </small>
                        )}

                      </div>

                      <span className="tracking-step-state">

                        {current
                          ? 'Current status'
                          : completed
                            ? 'Completed'
                            : 'Pending'}

                      </span>

                    </div>

                  )
                })}

              </div>

            )}

            {!shipment &&
              !shipmentError &&
              order.paymentStatus === 'PAID' && (

              <div className="tracking-notice">

                <Package size={22} />

                <span>
                  Shipment details are not available yet.
                  Tracking information will appear
                  when a shipment is created.
                </span>

              </div>

            )}

            {shipment?.synchronizationPending && (

              <div className="tracking-notice">

                <Clock3 size={22} />

                <span>
                  A delivery update is awaiting
                  synchronization with the order service.
                </span>

              </div>

            )}

          </div>

          <div className="tracking-panel">

            <h2>Tracking history</h2>

            {historyError ? (

              <p role="alert">{historyError}</p>

            ) : sortedHistory.length === 0 ? (

              <p className="tracking-muted">
                No shipment updates recorded yet.
              </p>

            ) : (

              <div className="tracking-history-list">

                {sortedHistory.map(event => (

                  <div
                    key={event.id}
                    className="tracking-history-item"
                  >

                    <span className="tracking-history-dot" />

                    <div>

                      <strong>
                        {statusLabel(event.status)}
                      </strong>

                      <p>
                        {event.description}
                      </p>

                      <small>
                        {event.location}
                      </small>

                      <small>
                        {formatTrackingTime(
                          event.createdAt
                        )}
                      </small>

                    </div>

                  </div>

                ))}

              </div>

            )}

          </div>

          <div className="tracking-panel">

            <h2>Products in this order</h2>

            {order.items?.map(item => (

              <div
                className="ordered-product"
                key={item.id}
              >

                <ProductImage
                  product={{
                    id: item.productId,
                    name: item.productName,
                    sku: item.sku,
                    imageUrl: item.imageUrl
                  }}
                />

                <div className="ordered-product-info">

                  <Link
                    to={`/products/${item.productId}`}
                  >
                    {item.productName}
                  </Link>

                  <small>{item.brand}</small>

                  <p>Quantity: {item.quantity}</p>

                </div>

                <strong>
                  {formatPrice(item.subtotal)}
                </strong>

              </div>

            ))}

            <div className="order-summary-total">

              <span>Total amount</span>

              <strong>
                {formatPrice(order.totalAmount)}
              </strong>

            </div>

          </div>

        </section>

        <aside className="tracking-sidebar">

          <div className="tracking-panel">

            <div className="tracking-delivery-icon">
              <Truck size={34} />
            </div>

            <h2>Shipment details</h2>

            <div className="tracking-estimate">

              <CalendarDays size={22} />

              <div>

                <small>Estimated delivery</small>

                <strong>
                  {shipment?.estimatedDeliveryDate
                    ? orderDate(
                        `${shipment.estimatedDeliveryDate}T00:00:00`
                      )
                    : 'Not scheduled yet'}
                </strong>

              </div>

            </div>

            <div className="shipment-detail">

              <small>Tracking number</small>

              <strong>
                {shipment?.trackingNumber || 'Not assigned'}
              </strong>

            </div>

            <div className="shipment-detail">

              <small>Courier partner</small>

              <strong>
                {shipment?.courierName || 'Not assigned'}
              </strong>

            </div>

            <div className="shipment-detail">

              <small>Current location</small>

              <strong>
                {shipment?.currentLocation ||
                  'Awaiting shipment update'}
              </strong>

            </div>

            <div className="shipment-detail">

              <small>Shipment status</small>

              <StatusBadge
                status={
                  shipment?.status || 'NOT_SCHEDULED'
                }
              />

            </div>

          </div>

          {order.shippingAddress && (

            <div className="tracking-panel">

              <h2>
                <MapPin size={20} />
                Delivery address
              </h2>

              <div className="order-address">

                <strong>
                  {order.shippingAddress.fullName}
                </strong>

                <p>
                  {order.shippingAddress.addressLine}
                </p>

                <p>
                  {order.shippingAddress.city},
                  {' '}{order.shippingAddress.state}
                  {' – '}
                  {order.shippingAddress.postalCode}
                </p>

                <p>
                  {order.shippingAddress.country}
                </p>

                <p>
                  {order.shippingAddress.phone}
                </p>

              </div>

            </div>

          )}

        </aside>

      </div>

    </main>
  )
}