import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import {
  ShoppingCart,
  RefreshCw,
  Eye,
  ChevronLeft,
  ChevronRight
} from 'lucide-react'

import { authApi, getErrorMessage } from '../../api/client'

import { formatMoney, formatDate } from './adminOrderFormat'

import './AdminManagement.css'
import './AdminOrders.css'

const ORDER_STATUSES = [
  'RESERVING',
  'RESERVATION_FAILED',
  'RELEASE_PENDING',
  'PENDING_PAYMENT',
  'PAYMENT_IN_PROGRESS',
  'PAYMENT_CONFIRMING',
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'CANCELLED',
  'PAYMENT_FAILED'
]

const PAYMENT_STATUSES = [
  'PENDING',
  'PAID',
  'FAILED',
  'REFUND_PENDING',
  'REFUNDED'
]

export function StatusBadge({ status }) {
  const tone = [
    'PAID',
    'DELIVERED',
    'REFUNDED'
  ].includes(status)
    ? 'success'
    : [
        'CANCELLED',
        'FAILED',
        'PAYMENT_FAILED',
        'RESERVATION_FAILED'
      ].includes(status)
      ? 'danger'
      : [
          'CONFIRMED',
          'SHIPPED',
          'PROCESSING',
          'OUT_FOR_DELIVERY'
        ].includes(status)
        ? 'info'
        : 'warning'

  return (
    <span className={`sv-order-badge ${tone}`}>
      {status?.replaceAll('_', ' ') || '—'}
    </span>
  )
}

export default function AdminOrdersPage() {
  const [data, setData] = useState(null)
  const [status, setStatus] = useState('')
  const [paymentStatus, setPaymentStatus] = useState('')
  const [page, setPage] = useState(0)
  const [refreshKey, setRefreshKey] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const requestKey = JSON.stringify([page, status, paymentStatus, refreshKey])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {
    const controller = new AbortController()

    async function loadOrders() {

      try {
        const response = await authApi.get('/orders/admin', {
          params: {
            page,
            size: 10,
            ...(status && { status }),
            ...(paymentStatus && { paymentStatus })
          },
          signal: controller.signal
        })

        if (!controller.signal.aborted) {
          setData(response.data)
        }
      } catch (err) {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(err))
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadOrders()

    return () => controller.abort()

  }, [page, status, paymentStatus, refreshKey])

  const orders = data?.content || []

  return (
    <div className="sv-management-page">

      <div className="sv-management-heading">
        <div>
          <h1>Order management</h1>
          <p>Monitor customer orders, payments and fulfilment.</p>
        </div>

        <button
          className="sv-management-secondary"
          onClick={() => setRefreshKey(value => value + 1)}
          disabled={loading}
        >
          <RefreshCw size={17} />
          Refresh orders
        </button>
      </div>

      <div className="sv-order-stat">
        <ShoppingCart size={30} />

        <div>
          <span>Matching orders</span>
          <h2>{data?.totalElements ?? '—'}</h2>
        </div>
      </div>

      <section className="sv-management-panel">

        <div className="sv-order-filters">

          <label>
            Order status

            <select
              value={status}
              onChange={event => {
                setStatus(event.target.value)
                setPage(0)
              }}
            >
              <option value="">All order statuses</option>

              {ORDER_STATUSES.map(value => (
                <option key={value} value={value}>
                  {value.replaceAll('_', ' ')}
                </option>
              ))}
            </select>
          </label>

          <label>
            Payment status

            <select
              value={paymentStatus}
              onChange={event => {
                setPaymentStatus(event.target.value)
                setPage(0)
              }}
            >
              <option value="">All payment statuses</option>

              {PAYMENT_STATUSES.map(value => (
                <option key={value} value={value}>
                  {value.replaceAll('_', ' ')}
                </option>
              ))}
            </select>
          </label>

          <button
            className="sv-management-secondary"
            onClick={() => {
              setStatus('')
              setPaymentStatus('')
              setPage(0)
            }}
          >
            Clear filters
          </button>

        </div>

        {error && (
          <div className="sv-management-error">
            {error}
          </div>
        )}

        {loading ? (
          <div className="sv-management-empty">
            Loading orders...
          </div>
        ) : error ? null : orders.length === 0 ? (
          <div className="sv-management-empty">
            No matching orders found.
          </div>
        ) : (
          <div className="sv-management-table-wrapper">

            <table className="sv-management-table">

              <thead>
                <tr>
                  <th>Order</th>
                  <th>Customer</th>
                  <th>Quantity</th>
                  <th>Total amount</th>
                  <th>Order status</th>
                  <th>Payment</th>
                  <th>Placed on</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>

                {orders.map(order => (
                  <tr key={order.id}>

                    <td>
                      <strong>#{order.id}</strong>

                      <div className="sv-order-number">
                        {order.orderNumber}
                      </div>
                    </td>

                    <td>
                      <strong>{order.customerName}</strong>

                      <div className="sv-order-number">
                        Customer #{order.userId}
                      </div>
                    </td>

                    <td>{order.totalQuantity}</td>

                    <td>
                      <strong>
                        {formatMoney(
                          order.totalAmount,
                          order.currency
                        )}
                      </strong>
                    </td>

                    <td>
                      <StatusBadge status={order.status} />
                    </td>

                    <td>
                      <StatusBadge status={order.paymentStatus} />
                    </td>

                    <td>{formatDate(order.createdAt)}</td>

                    <td>
                      <Link
                        to={`/admin/orders/${order.id}`}
                        className="sv-management-edit"
                      >
                        <Eye size={15} />
                        View
                      </Link>
                    </td>

                  </tr>
                ))}

              </tbody>

            </table>

          </div>
        )}

        {!loading && !error && (
          <div className="sv-order-pagination">

            <span>
              {data?.totalElements || 0} total order(s)
            </span>

            <div>

              <button
                className="sv-management-secondary"
                disabled={page === 0}
                onClick={() => setPage(value => value - 1)}
              >
                <ChevronLeft size={16} />
                Previous
              </button>

              <span>
                Page {page + 1} of {data?.totalPages || 1}
              </span>

              <button
                className="sv-management-secondary"
                disabled={
                  !data || page + 1 >= data.totalPages
                }
                onClick={() => setPage(value => value + 1)}
              >
                Next
                <ChevronRight size={16} />
              </button>

            </div>

          </div>
        )}

      </section>

    </div>
  )
}
