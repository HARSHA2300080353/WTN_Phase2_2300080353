import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import {
  CreditCard,
  IndianRupee,
  CheckCircle2,
  RefreshCw,
  Eye,
  ChevronLeft,
  ChevronRight
} from 'lucide-react'

import { authApi, getErrorMessage } from '../../api/client'
import { formatMoney, formatDate } from './adminOrderFormat'

import './AdminManagement.css'
import './AdminOrders.css'
import './AdminPayments.css'

const PAYMENT_STATUSES = [
  'CREATED',
  'PENDING',
  'AUTHORIZED',
  'SUCCESS',
  'FAILED',
  'CANCELLED',
  'REFUND_PENDING',
  'REFUNDED'
]

export function PaymentBadge({ status }) {
  const tone = ['SUCCESS', 'REFUNDED'].includes(status)
    ? 'success'
    : ['FAILED', 'CANCELLED'].includes(status)
      ? 'danger'
      : status === 'AUTHORIZED'
        ? 'info'
        : 'warning'

  return (
    <span className={`sv-order-badge ${tone}`}>
      {status?.replaceAll('_', ' ') || '—'}
    </span>
  )
}

export default function AdminPaymentsPage() {
  const [data, setData] = useState(null)
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [refreshKey, setRefreshKey] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const requestKey = JSON.stringify([page, status, refreshKey])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {
    const controller = new AbortController()


    authApi.get('/payments/admin', {
      params: {
        page,
        size: 10,
        ...(status && { status })
      },
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setData(response.data)
        }
      })
      .catch(err => {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(err))
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()

  }, [page, status, refreshKey])

  const payments = data?.content || []

  const successfulPayments = payments.filter(
    payment => payment.status === 'SUCCESS'
  )

  const successfulAmounts = successfulPayments.reduce(
    (totals, payment) => {
      const currency = payment.currency || 'INR'

      totals[currency] =
        (totals[currency] || 0) + Number(payment.amount || 0)

      return totals
    },
    {}
  )

  return (
    <div className="sv-management-page">

      <div className="sv-management-heading">

        <div>
          <h1>Payment management</h1>
          <p>
            Monitor payments, transactions and order synchronization.
          </p>
        </div>

        <button
          className="sv-management-secondary"
          disabled={loading}
          onClick={() => setRefreshKey(value => value + 1)}
        >
          <RefreshCw size={17} />
          Refresh payments
        </button>

      </div>

      <div className="sv-payment-summary-grid">

        <div className="sv-payment-summary">
          <span className="sv-payment-icon blue">
            <CreditCard size={25} />
          </span>

          <div>
            <span>Matching payments</span>
            <h2>{data?.totalElements ?? '—'}</h2>
          </div>
        </div>

        <div className="sv-payment-summary">
          <span className="sv-payment-icon green">
            <CheckCircle2 size={25} />
          </span>

          <div>
            <span>Successful payments · Current page</span>
            <h2>{successfulPayments.length}</h2>
          </div>
        </div>

        <div className="sv-payment-summary">
          <span className="sv-payment-icon purple">
            <IndianRupee size={25} />
          </span>

          <div>
            <span>Successful amount · Current page</span>

            {Object.keys(successfulAmounts).length ? (
              Object.entries(successfulAmounts).map(
                ([currency, amount]) => (
                  <h2 key={currency}>
                    {formatMoney(amount, currency)}
                  </h2>
                )
              )
            ) : (
              <h2>{formatMoney(0)}</h2>
            )}

          </div>
        </div>

      </div>

      <section className="sv-management-panel">

        <div className="sv-order-filters">

          <label>
            Payment status

            <select
              value={status}
              onChange={event => {
                setStatus(event.target.value)
                setPage(0)
              }}
            >
              <option value="">
                All payment statuses
              </option>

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
            Loading payments...
          </div>
        ) : error ? null : payments.length === 0 ? (
          <div className="sv-management-empty">
            No payments found.
          </div>
        ) : (

          <div className="sv-management-table-wrapper">

            <table className="sv-management-table">

              <thead>
                <tr>
                  <th>Payment</th>
                  <th>Order</th>
                  <th>Customer</th>
                  <th>Amount</th>
                  <th>Method</th>
                  <th>Status</th>
                  <th>Synchronization</th>
                  <th>Created on</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>

                {payments.map(payment => (
                  <tr key={payment.id}>

                    <td>
                      <strong>#{payment.id}</strong>

                      <div className="sv-order-number">
                        {payment.paymentNumber}
                      </div>
                    </td>

                    <td>
                      <Link
                        className="sv-payment-link"
                        to={`/admin/orders/${payment.orderId}`}
                      >
                        #{payment.orderId}
                      </Link>
                    </td>

                    <td>#{payment.userId}</td>

                    <td>
                      <strong>
                        {formatMoney(
                          payment.amount,
                          payment.currency
                        )}
                      </strong>
                    </td>

                    <td>
                      {payment.paymentMethod?.replaceAll('_', ' ')
                        || '—'}
                    </td>

                    <td>
                      <PaymentBadge status={payment.status} />
                    </td>

                    <td>

                      {payment.orderSynchronized &&
                      payment.inventoryConfirmed ? (

                        <span className="sv-order-badge success">
                          Synchronized
                        </span>

                      ) : payment.status === 'SUCCESS' ? (

                        <span className="sv-order-badge warning">
                          Pending sync
                        </span>

                      ) : (
                        <span>—</span>
                      )}

                    </td>

                    <td>
                      {formatDate(payment.createdAt)}
                    </td>

                    <td>
                      <Link
                        to={`/admin/payments/${payment.orderId}`}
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
              {data?.totalElements || 0} total payment(s)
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
