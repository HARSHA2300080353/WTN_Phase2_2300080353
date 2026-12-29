import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'

import {
  ArrowLeft,
  CreditCard,
  RefreshCw,
  ShieldCheck,
  History,
  ExternalLink
} from 'lucide-react'

import { toast } from 'sonner'

import { authApi, getErrorMessage } from '../../api/client'
import { formatMoney, formatDate } from './adminOrderFormat'
import { PaymentBadge } from './AdminPaymentsPage'

import './AdminManagement.css'
import './AdminOrders.css'
import './AdminPayments.css'

function BooleanBadge({ value }) {
  return (
    <span
      className={`sv-order-badge ${value ? 'success' : 'warning'}`}
    >
      {value ? 'Confirmed' : 'Not confirmed'}
    </span>
  )
}

export default function AdminPaymentDetailsPage() {
  const { id } = useParams()

  const [payment, setPayment] = useState(null)
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading] = useState(true)
  const [retrying, setRetrying] = useState(false)
  const [error, setError] = useState('')
  const [refreshKey, setRefreshKey] = useState(0)

  const requestKey = JSON.stringify([id, refreshKey])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {
    const controller = new AbortController()


    async function loadDetails() {
      try {

        const [paymentResponse, transactionResponse] =
          await Promise.all([
            authApi.get(`/payments/admin/orders/${id}`, {
              signal: controller.signal
            }),

            authApi.get(
              `/payments/admin/orders/${id}/transactions`,
              { signal: controller.signal }
            )
          ])

        if (!controller.signal.aborted) {
          setPayment(paymentResponse.data)
          setTransactions(transactionResponse.data || [])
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

    loadDetails()

    return () => controller.abort()

  }, [id, refreshKey])

  const canRetry =
    payment?.status === 'SUCCESS' &&
    payment.signatureVerified &&
    Boolean(payment.razorpayPaymentId) &&
    (
      !payment.orderSynchronized ||
      !payment.inventoryConfirmed
    )

  async function retrySynchronization() {
    if (!canRetry || retrying) return

    setRetrying(true)

    try {

      const response = await authApi.post(
        `/payments/admin/orders/${id}/retry-sync`
      )

      const updatedPayment = response.data

      setPayment(updatedPayment)

      if (
        updatedPayment.orderSynchronized &&
        updatedPayment.inventoryConfirmed
      ) {
        toast.success(
          'Payment synchronized successfully.'
        )
      } else {
        toast.warning(
          'Synchronization is still pending.'
        )
      }

      setRefreshKey(value => value + 1)

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setRetrying(false)

    }
  }

  return (
    <div className="sv-management-page">

      <Link
        to="/admin/payments"
        className="sv-order-back"
      >
        <ArrowLeft size={17} />
        Back to payments
      </Link>

      <div className="sv-management-heading">

        <div>
          <h1>Payment details</h1>

          <p>
            Order #{id}
            {payment && ` · ${payment.paymentNumber}`}
          </p>
        </div>

        <button
          className="sv-management-secondary"
          disabled={loading || retrying}
          onClick={() => setRefreshKey(value => value + 1)}
        >
          <RefreshCw size={17} />
          Refresh
        </button>

      </div>

      {error && (
        <div className="sv-management-error">
          {error}
        </div>
      )}

      {loading ? (
        <div className="sv-management-empty">
          Loading payment details...
        </div>
      ) : !error && payment && (

        <>

          <section className="sv-management-panel">

            <div className="sv-order-detail-grid">

              <div>
                <span>Payment ID</span>
                <h2>#{payment.id}</h2>
              </div>

              <div>
                <span>Payment amount</span>

                <h2>
                  {formatMoney(
                    payment.amount,
                    payment.currency
                  )}
                </h2>
              </div>

              <div>
                <span>Payment status</span>
                <PaymentBadge status={payment.status} />
              </div>

              <div>
                <span>Payment method</span>

                <strong>
                  {payment.paymentMethod || '—'}
                </strong>
              </div>

            </div>

          </section>

          <div className="sv-order-two-columns">

            <section className="sv-management-panel">

              <h3>
                <CreditCard size={20} />
                Payment information
              </h3>

              <div className="sv-order-information">

                <span>Payment number</span>
                <strong>{payment.paymentNumber}</strong>

                <span>Order ID</span>

                <Link
                  className="sv-payment-link"
                  to={`/admin/orders/${payment.orderId}`}
                >
                  Order #{payment.orderId}
                  <ExternalLink size={14} />
                </Link>

                <span>Customer ID</span>
                <strong>#{payment.userId}</strong>

                <span>Currency</span>
                <strong>{payment.currency}</strong>

                <span>Created at</span>
                <strong>
                  {formatDate(payment.createdAt)}
                </strong>

                <span>Paid at</span>
                <strong>
                  {formatDate(payment.paidAt)}
                </strong>

                <span>Refunded at</span>
                <strong>
                  {formatDate(payment.refundedAt)}
                </strong>

              </div>

            </section>

            <section className="sv-management-panel">

              <h3>
                <ShieldCheck size={20} />
                Razorpay verification
              </h3>

              <div className="sv-order-information">

                <span>Razorpay order ID</span>

                <strong>
                  {payment.razorpayOrderId || 'Not available'}
                </strong>

                <span>Razorpay payment ID</span>

                <strong>
                  {payment.razorpayPaymentId || 'Not available'}
                </strong>

                <span>Signature verified</span>

                <BooleanBadge
                  value={payment.signatureVerified}
                />

                <span>Last updated</span>

                <strong>
                  {formatDate(payment.updatedAt)}
                </strong>

              </div>

              {payment.failureReason && (

                <div className="sv-management-error">
                  Failure reason: {payment.failureReason}
                </div>

              )}

            </section>

          </div>

          <section className="sv-management-panel">

            <h3>
              <RefreshCw size={20} />
              Order and inventory synchronization
            </h3>

            <div className="sv-order-detail-grid">

              <div>
                <span>Payment verified</span>

                <BooleanBadge
                  value={payment.signatureVerified}
                />
              </div>

              <div>
                <span>Order synchronized</span>

                <BooleanBadge
                  value={payment.orderSynchronized}
                />
              </div>

              <div>
                <span>Inventory confirmed</span>

                <BooleanBadge
                  value={payment.inventoryConfirmed}
                />
              </div>

              <div>

                <span>Synchronization status</span>

                {payment.orderSynchronized &&
                payment.inventoryConfirmed ? (

                  <span className="sv-order-badge success">
                    Completed
                  </span>

                ) : payment.status === 'SUCCESS' ? (

                  <span className="sv-order-badge warning">
                    Pending
                  </span>

                ) : (

                  <span className="sv-order-badge warning">
                    Awaiting successful payment
                  </span>

                )}

              </div>

            </div>

            {canRetry && (

              <div className="sv-payment-retry">

                <p>
                  Payment is verified, but order or inventory
                  synchronization is incomplete.
                </p>

                <button
                  className="sv-management-primary"
                  disabled={retrying || loading}
                  onClick={retrySynchronization}
                >
                  <RefreshCw size={16} />

                  {retrying
                    ? 'Synchronizing...'
                    : 'Retry synchronization'}
                </button>

              </div>

            )}

          </section>

          <section className="sv-management-panel">

            <h3>
              <History size={20} />
              Payment transaction history
            </h3>

            {transactions.length === 0 ? (

              <div className="sv-management-empty">
                No transactions found.
              </div>

            ) : (

              <div className="sv-management-table-wrapper">

                <table className="sv-management-table">

                  <thead>
                    <tr>
                      <th>Transaction ID</th>
                      <th>Type</th>
                      <th>Status</th>
                      <th>Amount</th>
                      <th>Reference</th>
                      <th>Description</th>
                      <th>Date</th>
                    </tr>
                  </thead>

                  <tbody>

                    {transactions.map(transaction => (
                      <tr key={transaction.id}>

                        <td>
                          <strong>#{transaction.id}</strong>
                        </td>

                        <td>
                          {transaction.transactionType
                            ?.replaceAll('_', ' ')}
                        </td>

                        <td>

                          <PaymentBadge
                            status={transaction.transactionStatus}
                          />

                        </td>

                        <td>
                          {formatMoney(
                            transaction.amount,
                            transaction.currency
                          )}
                        </td>

                        <td>
                          {transaction.referenceId || '—'}
                        </td>

                        <td>
                          {transaction.description || '—'}
                        </td>

                        <td>
                          {formatDate(transaction.createdAt)}
                        </td>

                      </tr>
                    ))}

                  </tbody>

                </table>

              </div>

            )}

          </section>

        </>

      )}

    </div>
  )
}
