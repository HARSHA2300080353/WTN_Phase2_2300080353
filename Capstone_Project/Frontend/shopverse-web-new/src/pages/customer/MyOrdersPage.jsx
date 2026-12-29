import { useEffect, useState } from 'react'

import { Link } from 'react-router-dom'

import {
  ArrowLeft,
  ArrowRight,
  Package,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  ShoppingBag,
  Truck
} from 'lucide-react'

import ExpectedDeliveryCard from '../../components/delivery/ExpectedDeliveryCard'
import { orderApi } from '../../api/orderApi'
import { getErrorMessage } from '../../api/client'
import { formatPrice } from '../../utils/format'

import { statusLabel, orderDate } from './orderPresentation'

import './OrdersPage.css'

const filters = [
  { label: 'All orders', value: '' },

  { label: 'Confirmed', value: 'CONFIRMED' },

  { label: 'Processing', value: 'PROCESSING' },

  { label: 'Shipped', value: 'SHIPPED' },

  {
    label: 'Out for delivery',
    value: 'OUT_FOR_DELIVERY'
  },

  { label: 'Delivered', value: 'DELIVERED' },

  {
    label: 'Pending payment',
    value: 'PENDING_PAYMENT'
  },

  {
    label: 'Payment in progress',
    value: 'PAYMENT_IN_PROGRESS'
  },

  { label: 'Cancelled', value: 'CANCELLED' }
]

export function StatusBadge({ status }) {
  return (
    <span
      className={
        `orders-status status-${String(status)
          .toLowerCase()
          .replaceAll('_', '-')}`
      }
    >
      {statusLabel(status)}
    </span>
  )
}

export default function MyOrdersPage() {
  const [status, setStatus] = useState('')

  const [page, setPage] = useState(0)

  const [revision, setRevision] = useState(0)

  const [result, setResult] = useState(null)

  const requestKey =
    `${status}-${page}-${revision}`

  const loading =
    result?.key !== requestKey

  const data = loading
    ? null
    : result?.data

  const error = loading
    ? ''
    : result?.error

  const orders = data?.content || []

  useEffect(() => {
    let active = true

    orderApi.getOrders({
      status,
      page,
      size: 6
    })

      .then(response => {

        if (!active) return

        setResult({
          key: requestKey,
          data: response.data,
          error: ''
        })

      })

      .catch(requestError => {

        if (!active) return

        setResult({
          key: requestKey,
          data: null,
          error: getErrorMessage(requestError)
        })

      })

    return () => {
      active = false
    }

  }, [status, page, requestKey])

  function changeFilter(event) {
    setStatus(event.target.value)

    setPage(0)
  }

  function refreshOrders() {
    setRevision(value => value + 1)
  }

  return (
    <main className="storefront orders-page">

      <Link
        to="/account"
        className="orders-back"
      >

        <ArrowLeft size={18} />

        Back to account

      </Link>

      <div className="orders-heading">

        <div>

          <h1>My orders</h1>

          <p>
            View and manage your purchases.
          </p>

        </div>

        <button
          type="button"
          className="orders-secondary-button"
          onClick={refreshOrders}
          disabled={loading}
        >

          <RefreshCw size={17} />

          Refresh

        </button>

      </div>

      <div className="orders-toolbar">

        <span>

          {loading
            ? 'Loading orders...'
            : error
              ? 'Unable to load orders'
              : `${data?.totalElements || 0} orders found`
          }

        </span>

        <select
          value={status}
          onChange={changeFilter}
          aria-label="Filter orders by status"
        >

          {filters.map(filter => (

            <option
              key={filter.value}
              value={filter.value}
            >
              {filter.label}
            </option>

          ))}

        </select>

      </div>

      {loading ? (

        <div className="orders-empty">

          Loading your orders...

        </div>

      ) : error ? (

        <div className="orders-empty">

          <p role="alert">
            {error}
          </p>

          <button
            type="button"
            className="orders-secondary-button"
            onClick={refreshOrders}
          >

            Try again

          </button>

        </div>

      ) : orders.length === 0 ? (

        <div className="orders-empty">

          <Package size={52} />

          <h2>No orders found</h2>

          <p>

            {status
              ? 'Try a different order status.'
              : 'Your purchases will appear here.'
            }

          </p>

          <Link
            to="/"
            className="orders-primary-button"
          >

            <ShoppingBag size={18} />

            Continue shopping

          </Link>

        </div>

      ) : (

        <div className="orders-grid">

          {orders.map(order => {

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

            return (

              <article
                className="order-card"
                key={order.id}
              >

                <div className="order-card-header">

                  <div className="order-card-title">

                    <span className="order-card-icon">

                      <Package size={24} />

                    </span>

                    <div>

                      <h3>Order #{order.id}</h3>

                      <p>
                        {orderDate(order.createdAt)}
                      </p>

                    </div>

                  </div>

                  <StatusBadge
                    status={order.status}
                  />

                </div>

                <div className="order-card-number">

                  <small>Order number</small>

                  <strong>
                    {order.orderNumber}
                  </strong>

                </div>

                <div className="order-card-data">

                  <div>

                    <small>Products</small>

                    <strong>
                      {order.totalItems ?? '—'}
                    </strong>

                  </div>

                  <div>

                    <small>Payment</small>

                    <StatusBadge
                      status={order.paymentStatus}
                    />

                  </div>

                  <div>

                    <small>Total amount</small>

                    <strong className="order-card-price">

                      {formatPrice(
                        order.totalAmount
                      )}

                    </strong>

                  </div>

                </div>
<ExpectedDeliveryCard
  order={order}
  compact
  autoRetry={false}
/>
                <div className="order-card-actions">

                  <Link
                    to={`/orders/${order.id}`}
                    className="orders-primary-button"
                  >

                    View order details

                    <ArrowRight size={17} />

                  </Link>

                  {canTrack && (

                    <Link
                      to={`/orders/${order.id}/tracking`}
                      className="orders-secondary-button"
                      style={{
                        width: '100%',
                        boxSizing: 'border-box',
                        marginTop: '10px'
                      }}
                    >

                      <Truck size={19} />

                      Track order

                    </Link>

                  )}

                </div>

              </article>

            )

          })}

        </div>

      )}

      {!loading &&
        !error &&
        data?.totalPages > 1 && (

        <div className="orders-pagination">

          <button
            type="button"
            disabled={page === 0}
            onClick={() =>
              setPage(value => value - 1)
            }
          >

            <ChevronLeft size={18} />

            Previous

          </button>

          <span>

            Page {page + 1} of {data.totalPages}

          </span>

          <button
            type="button"
            disabled={
              page >= data.totalPages - 1
            }
            onClick={() =>
              setPage(value => value + 1)
            }
          >

            Next

            <ChevronRight size={18} />

          </button>

        </div>

      )}

    </main>
  )
}
