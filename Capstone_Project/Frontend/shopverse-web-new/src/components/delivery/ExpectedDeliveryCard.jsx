import { useEffect, useState } from 'react'

import {
  Truck,
  CalendarDays,
  CheckCircle2,
  RefreshCw
} from 'lucide-react'

import { deliveryApi } from '../../api/deliveryApi'

import './ExpectedDeliveryCard.css'

const confirmedStatuses = [
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED'
]

function formatDeliveryDate(value) {

  if (!value) return null

  const dateOnly = String(value).slice(0, 10)

  const date = new Date(
    `${dateOnly}T00:00:00Z`
  )

  if (Number.isNaN(date.getTime())) {
    return null
  }

  return new Intl.DateTimeFormat('en-IN', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
    timeZone: 'UTC'
  }).format(date)
}

function DeliveryEstimate({
  orderId,
  orderStatus,
  compact,
  autoRetry
}) {
  const [revision, setRevision] = useState(0)

  const [result, setResult] = useState(null)

  const requestKey =
    `${orderId}-${orderStatus}-${revision}`

  const current = result?.key === requestKey
    ? result
    : null

  const loading = current === null

  const shipment = current?.shipment

  const delivered =
    shipment?.status === 'DELIVERED'

  const date = formatDeliveryDate(
    delivered
      ? shipment.deliveredAt
      : shipment?.estimatedDeliveryDate
  )

  useEffect(() => {

    const controller = new AbortController()

    let timer

    let attempts = 0

    const maxAttempts = autoRetry ? 13 : 1

    function retryOrFinish() {

      if (controller.signal.aborted) return

      if (attempts < maxAttempts) {
        timer = setTimeout(loadShipment, 5000)
      } else {
        setResult({
          key: requestKey,
          shipment: null,
          pending: true,
          error: false
        })
      }
    }

    function loadShipment() {

      if (controller.signal.aborted) return

      attempts += 1

      deliveryApi
        .getShipment(
          orderId,
          controller.signal
        )

        .then(response => {

          if (controller.signal.aborted) return

          const data = response.data

          if (!data?.estimatedDeliveryDate &&
              !data?.deliveredAt) {
            retryOrFinish()
            return
          }

          if (
            orderStatus === 'DELIVERED' &&
            data.status !== 'DELIVERED'
          ) {
            retryOrFinish()
            return
          }

          setResult({
            key: requestKey,
            shipment: data,
            pending: false,
            error: false
          })
        })

        .catch(error => {

          if (controller.signal.aborted) return

          if (error.response?.status === 404) {
            retryOrFinish()
            return
          }

          setResult({
            key: requestKey,
            shipment: null,
            pending: false,
            error: true
          })
        })
    }

    loadShipment()

    return () => {
      controller.abort()
      clearTimeout(timer)
    }

  }, [
    orderId,
    orderStatus,
    requestKey,
    autoRetry
  ])

  return (

    <div
      className={
        `sv-delivery-estimate ${
          compact ? 'compact' : ''
        } ${
          delivered ? 'delivered' : ''
        }`
      }
      role="status"
    >

      <div className="sv-delivery-estimate-icon">

        {delivered
          ? <CheckCircle2 size={25} />
          : <Truck size={25} />
        }

      </div>

      <div className="sv-delivery-estimate-content">

        <span className="sv-delivery-estimate-label">
          {delivered
            ? 'Delivered on'
            : 'Expected delivery'}
        </span>

        {loading ? (

          <p>Preparing your delivery estimate...</p>

        ) : date ? (

          <>
            <strong className="sv-delivery-estimate-date">

              {!compact && <CalendarDays size={18} />}

              {date}

            </strong>

            {!compact && (
              <small>
                {delivered
                  ? 'Your order has been delivered.'
                  : 'Estimated arrival of your order.'
                }
              </small>
            )}
          </>

        ) : (

          <>
            <p>
              {current?.error
                ? 'Unable to load delivery information.'
                : current?.pending
                  ? 'Delivery estimate will be available shortly.'
                  : 'Delivery date is not available yet.'
              }
            </p>

            <button
              type="button"
              className="sv-delivery-estimate-retry"
              onClick={() =>
                setRevision(value => value + 1)
              }
            >
              <RefreshCw size={14} />
              Refresh estimate
            </button>
          </>

        )}

      </div>

    </div>
  )
}

export default function ExpectedDeliveryCard({
  order,
  compact = false,
  autoRetry = true
}) {

  if (
    !order?.id ||
    order.paymentStatus !== 'PAID' ||
    order.inventoryConfirmed === false ||
    !confirmedStatuses.includes(order.status)
  ) {
    return null
  }

  return (
    <DeliveryEstimate
      key={order.id}
      orderId={order.id}
      orderStatus={order.status}
      compact={compact}
      autoRetry={autoRetry}
    />
  )
}