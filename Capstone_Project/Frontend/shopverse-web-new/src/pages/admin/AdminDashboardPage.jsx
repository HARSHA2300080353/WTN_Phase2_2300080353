import { useEffect, useState } from 'react'

import {
  ShoppingCart,
  Package,
  CreditCard,
  PackageCheck,
  Truck,
  RefreshCw,
  CircleCheck,
  AlertCircle
} from 'lucide-react'

import {
  getAdminOrders,
  getAdminPayments,
  getAdminProducts,
  getAdminShipments
} from '../../api/adminApi'

import { getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'

import './AdminDashboardPage.css'

const metrics = [

  {
    key: 'orders',
    label: 'Total orders',
    icon: ShoppingCart,
    color: 'blue',
    request: () => getAdminOrders({ page: 0, size: 5 })
  },

  {
    key: 'products',
    label: 'Total products',
    icon: Package,
    color: 'purple',
    request: () => getAdminProducts({ page: 0, size: 1 })
  },

  {
    key: 'paid',
    label: 'Paid orders',
    icon: CreditCard,
    color: 'green',
    request: () => getAdminOrders({
      paymentStatus: 'PAID',
      page: 0,
      size: 1
    })
  },

  {
    key: 'delivered',
    label: 'Delivered orders',
    icon: PackageCheck,
    color: 'green',
    request: () => getAdminOrders({
      status: 'DELIVERED',
      page: 0,
      size: 1
    })
  },

  {
    key: 'payments',
    label: 'Successful payments',
    icon: CircleCheck,
    color: 'teal',
    request: () => getAdminPayments({
      status: 'SUCCESS',
      page: 0,
      size: 1
    })
  },

  {
    key: 'shipments',
    label: 'Total shipments',
    icon: Truck,
    color: 'orange',
    request: () => getAdminShipments({
      page: 0,
      size: 1
    })
  }
]

function formatMoney(value) {

  if (value == null) return '—'

  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR'
  }).format(value)
}

function formatStatus(value) {

  return value
    ? String(value).replaceAll('_', ' ')
    : '—'
}

export default function AdminDashboardPage() {

  const { user } = useAuth()

  const [statistics, setStatistics] = useState({})

  const [errors, setErrors] = useState({})

  const [recentOrders, setRecentOrders] = useState([])

  const [loading, setLoading] = useState(true)

  const [lastUpdated, setLastUpdated] = useState(null)

  const [revision, setRevision] = useState(0)

  useEffect(() => {

    let active = true

    async function loadDashboard() {

      setLoading(true)

      const results = await Promise.allSettled(
        metrics.map(metric => metric.request())
      )

      if (!active) return

      const nextStatistics = {}
      const nextErrors = {}

      let orders = []

      results.forEach((result, index) => {

        const metric = metrics[index]

        if (result.status === 'fulfilled') {

          const data = result.value

          if (typeof data?.totalElements === 'number') {

            nextStatistics[metric.key] =
              data.totalElements

          } else {

            nextErrors[metric.key] =
              'Total count not supplied by API'
          }

          if (metric.key === 'orders') {

            orders = Array.isArray(data?.content)
              ? data.content
              : []
          }

        } else {

          nextErrors[metric.key] =
            getErrorMessage(result.reason)
        }

      })

      setStatistics(nextStatistics)

      setErrors(nextErrors)

      setRecentOrders(orders)

      setLastUpdated(new Date())

      setLoading(false)
    }

    loadDashboard()

    return () => {
      active = false
    }

  }, [revision])

  return (

    <div className="sv-dashboard">

      <div className="sv-dashboard-heading">

        <div>

          <h1>Dashboard overview</h1>

          <p>
            Welcome back, {user?.name || 'Administrator'}.
            Monitor your ShopVerse store.
          </p>

        </div>

        <button
          className="sv-dashboard-refresh"
          disabled={loading}
          onClick={() => setRevision(value => value + 1)}
        >

          <RefreshCw size={17} />

          {loading ? 'Loading...' : 'Refresh dashboard'}

        </button>

      </div>

      {Object.keys(errors).length > 0 && !loading && (

        <div className="sv-dashboard-warning">

          <AlertCircle size={20} />

          Some statistics could not be loaded.
          Check service availability and permissions.

        </div>

      )}

      <div className="sv-dashboard-grid">

        {metrics.map(({ key, label, icon: Icon, color }) => (

          <article
            key={key}
            className="sv-dashboard-stat"
          >

            <div className={`sv-dashboard-stat-icon ${color}`}>
              <Icon size={25} />
            </div>

            <p>{label}</p>

            <h2>

              {loading
                ? '...'
                : statistics[key] == null
                  ? '—'
                  : statistics[key].toLocaleString('en-IN')}

            </h2>

            <small>

              {loading
                ? 'Retrieving data'
                : errors[key]
                  ? errors[key]
                  : 'Live service data'}

            </small>

          </article>

        ))}

      </div>

      <section className="sv-dashboard-panel">

        <div className="sv-dashboard-panel-heading">
          <h2>Recent orders</h2>
          <span>Latest order list</span>
        </div>

        {loading ? (

          <p className="sv-dashboard-empty">
            Loading orders...
          </p>

        ) : errors.orders ? (

          <p className="sv-dashboard-empty">
            Order data is currently unavailable.
          </p>

        ) : recentOrders.length === 0 ? (

          <p className="sv-dashboard-empty">
            No orders available.
          </p>

        ) : (

          <div className="sv-dashboard-table-wrapper">

            <table className="sv-dashboard-table">

              <thead>

                <tr>
                  <th>Order ID</th>
                  <th>Order number</th>
                  <th>Amount</th>
                  <th>Order status</th>
                  <th>Payment status</th>
                </tr>

              </thead>

              <tbody>

                {recentOrders.map(order => (

                  <tr
                    key={
                      order.id ||
                      order.orderId ||
                      order.orderNumber
                    }
                  >

                    <td>
                      #{order.id ?? order.orderId ?? '—'}
                    </td>

                    <td className="sv-dashboard-order-number">
                      {order.orderNumber || '—'}
                    </td>

                    <td>
                      {formatMoney(order.totalAmount)}
                    </td>

                    <td>

                      <span className="sv-dashboard-status">
                        {formatStatus(order.status)}
                      </span>

                    </td>

                    <td>

                      <span
                        className={`sv-dashboard-status ${
                          order.paymentStatus === 'PAID'
                            ? 'paid'
                            : ''
                        }`}
                      >

                        {formatStatus(order.paymentStatus)}

                      </span>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

      </section>

      {lastUpdated && (

        <p className="sv-dashboard-updated">

          Last refreshed: {
            lastUpdated.toLocaleString('en-IN')
          }

        </p>

      )}

    </div>
  )
}