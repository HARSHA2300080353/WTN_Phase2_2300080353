import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'

import {
  ArrowLeft,
  RefreshCw,
  UserRound,
  MapPin,
  CreditCard,
  PackageCheck
} from 'lucide-react'

import { authApi, getErrorMessage } from '../../api/client'

import { formatMoney, formatDate } from './adminOrderFormat'
import { StatusBadge } from './AdminOrdersPage'

import './AdminManagement.css'
import './AdminOrders.css'

export default function AdminOrderDetailsPage() {
  const { id } = useParams()

  const [order, setOrder] = useState(null)
  const [loading, setLoading] = useState(true)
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


    authApi.get(`/orders/admin/${id}`, {
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setOrder(response.data)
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

  }, [id, refreshKey])

  const address = order?.shippingAddress

  return (
    <div className="sv-management-page">

      <Link
        to="/admin/orders"
        className="sv-order-back"
      >
        <ArrowLeft size={17} />
        Back to orders
      </Link>

      <div className="sv-management-heading">

        <div>
          <h1>Order #{id}</h1>
          <p>{order?.orderNumber}</p>
        </div>

        <button
          className="sv-management-secondary"
          onClick={() => setRefreshKey(value => value + 1)}
          disabled={loading}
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
          Loading order details...
        </div>
      ) : !error && order && (
        <>

          <section className="sv-management-panel">

            <div className="sv-order-detail-grid">

              <div>
                <span>Order status</span>
                <StatusBadge status={order.status} />
              </div>

              <div>
                <span>Payment status</span>
                <StatusBadge status={order.paymentStatus} />
              </div>

              <div>
                <span>Total amount</span>
                <h2>
                  {formatMoney(
                    order.totalAmount,
                    order.currency
                  )}
                </h2>
              </div>

              <div>
                <span>Placed on</span>
                <strong>
                  {formatDate(order.createdAt)}
                </strong>
              </div>

            </div>

          </section>

          <div className="sv-order-two-columns">

            <section className="sv-management-panel">

              <h3>
                <UserRound size={20} />
                Customer details
              </h3>

              <div className="sv-order-information">
                <span>Customer ID</span>
                <strong>{order.userId}</strong>

                <span>Customer name</span>
                <strong>{order.customerName}</strong>

                <span>Email address</span>
                <strong>{order.customerEmail}</strong>
              </div>

            </section>

            <section className="sv-management-panel">

              <h3>
                <MapPin size={20} />
                Shipping address
              </h3>

              {address ? (
                <div className="sv-order-information">

                  <strong>{address.fullName}</strong>
                  <span>{address.addressLine}</span>

                  <span>
                    {address.city}, {address.state}
                    {' - '}{address.postalCode}
                  </span>

                  <span>{address.country}</span>
                  <span>{address.phone}</span>

                </div>
              ) : (
                <p>Shipping address unavailable.</p>
              )}

            </section>

          </div>

          <section className="sv-management-panel">

            <h3>
              <PackageCheck size={20} />
              Ordered products
            </h3>

            <div className="sv-management-table-wrapper">

              <table className="sv-management-table">

                <thead>
                  <tr>
                    <th>Product</th>
                    <th>SKU</th>
                    <th>Unit price</th>
                    <th>Quantity</th>
                    <th>Subtotal</th>
                  </tr>
                </thead>

                <tbody>

                  {(order.items || []).map(item => (
                    <tr key={item.id}>

                      <td>
                        <strong>{item.productName}</strong>

                        <div className="sv-order-number">
                          {item.brand} · ID: {item.productId}
                        </div>
                      </td>

                      <td>{item.sku}</td>

                      <td>
                        {formatMoney(
                          item.unitPrice,
                          order.currency
                        )}
                      </td>

                      <td>{item.quantity}</td>

                      <td>
                        {formatMoney(
                          item.subtotal,
                          order.currency
                        )}
                      </td>

                    </tr>
                  ))}

                </tbody>

              </table>

            </div>

            <div className="sv-order-totals">

              <div>
                <span>Subtotal</span>

                <strong>
                  {formatMoney(
                    order.subtotal,
                    order.currency
                  )}
                </strong>
              </div>

              <div>
                <span>Shipping charge</span>

                <strong>
                  {formatMoney(
                    order.shippingCharge,
                    order.currency
                  )}
                </strong>
              </div>

              <div>
                <strong>Grand total</strong>

                <strong>
                  {formatMoney(
                    order.totalAmount,
                    order.currency
                  )}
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

                <span>Payment status</span>

                <StatusBadge
                  status={order.paymentStatus}
                />

                <span>Payment reference</span>

                <strong>
                  {order.paymentReference || 'Not available'}
                </strong>

              </div>

            </section>

            <section className="sv-management-panel">

              <h3>
                <PackageCheck size={20} />
                Inventory information
              </h3>

              <div className="sv-order-information">

                <span>Inventory reserved</span>

                <strong>
                  {order.inventoryReserved ? 'Yes' : 'No'}
                </strong>

                <span>Inventory confirmed</span>

                <strong>
                  {order.inventoryConfirmed ? 'Yes' : 'No'}
                </strong>

              </div>

            </section>

          </div>

          <section className="sv-management-panel">

            <h3>Order status history</h3>

            <div className="sv-order-history">

              {(order.statusHistory || []).map((entry, index) => (
                <div
                  className="sv-order-history-item"
                  key={entry.id ?? index}
                >
                  <StatusBadge status={entry.status} />

                  <p>{entry.description}</p>

                  <small>
                    {formatDate(entry.createdAt)}
                  </small>
                </div>
              ))}

              {!order.statusHistory?.length && (
                <p>No order history available.</p>
              )}

            </div>

            {order.cancellationReason && (
              <div className="sv-management-error">
                Cancellation reason: {order.cancellationReason}
              </div>
            )}

          </section>

        </>
      )}

    </div>
  )
}
