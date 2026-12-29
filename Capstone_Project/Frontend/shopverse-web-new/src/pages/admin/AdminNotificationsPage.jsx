import { useEffect, useState } from 'react'

import {
  Bell,
  RefreshCw,
  Eye,
  X,
  ChevronLeft,
  ChevronRight,
  Search
} from 'lucide-react'

import { adminNotificationApi } from '../../api/adminNotifications'
import { getErrorMessage } from '../../api/client'

import './AdminNotifications.css'

const notificationTypes = [
  'ORDER_PLACED',
  'ORDER_CONFIRMED',
  'ORDER_CANCELLED',
  'PAYMENT_SUCCESS',
  'PAYMENT_FAILED',
  'REFUND_COMPLETED',
  'SHIPMENT_CREATED',
  'ORDER_PACKED',
  'ORDER_SHIPPED',
  'OUT_FOR_DELIVERY',
  'ORDER_DELIVERED',
  'DELIVERY_FAILED',
  'GENERAL'
]

const emptyFilters = {
  userId: '',
  orderId: '',
  type: '',
  readStatus: ''
}

function formatDate(value) {

  if (!value) return '—'

  return new Date(value).toLocaleString('en-IN')
}

function formatType(value) {

  return value?.replaceAll('_', ' ') || '—'
}

export default function AdminNotificationsPage() {

  const [filters, setFilters] = useState({
    ...emptyFilters
  })

  const [appliedFilters, setAppliedFilters] = useState({
    ...emptyFilters
  })

  const [data, setData] = useState(null)

  const [page, setPage] = useState(0)

  const [refresh, setRefresh] = useState(0)

  const [selected, setSelected] = useState(null)

  const [loading, setLoading] = useState(true)

  const [error, setError] = useState('')

  const requestKey = JSON.stringify([appliedFilters, page, refresh])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
    setSelected(null)
  }

  useEffect(() => {

    const controller = new AbortController()


    const params = {

      page,

      size: 10

    }

    Object.entries(appliedFilters).forEach(
      ([key, value]) => {

        if (value !== '') {
          params[key] = value
        }

      }
    )

    adminNotificationApi.getNotifications(
      params,
      controller.signal
    )

      .then(response => {

        if (!controller.signal.aborted) {

          setData(response.data)

        }

      })

      .catch(err => {

        if (!controller.signal.aborted) {

          setData(null)

          setError(getErrorMessage(err))

        }

      })

      .finally(() => {

        if (!controller.signal.aborted) {

          setLoading(false)

        }

      })

    return () => controller.abort()

  }, [appliedFilters, page, refresh])

  function updateFilter(event) {

    const { name, value } = event.target

    setFilters(previous => ({
      ...previous,
      [name]: value
    }))
  }

  function applyFilters(event) {

    event.preventDefault()

    setPage(0)

    setAppliedFilters({
      ...filters
    })
  }

  function clearFilters() {

    setFilters({
      ...emptyFilters
    })

    setAppliedFilters({
      ...emptyFilters
    })

    setPage(0)
  }

  return (

    <div className="an-page">

      <div className="an-heading">

        <div>

          <h1>Notification management</h1>

          <p>
            Monitor customer notifications, payments
            and delivery updates.
          </p>

        </div>

        <button
          type="button"
          className="an-button"
          onClick={() => setRefresh(value => value + 1)}
        >

          <RefreshCw size={17} />

          Refresh notifications

        </button>

      </div>

      <div className="an-stat">

        <div className="an-stat-icon">

          <Bell size={26} />

        </div>

        <div>

          <p>Matching notifications</p>

          <strong>
            {loading ? '—' : data?.totalElements ?? '—'}
          </strong>

        </div>

      </div>

      <section className="an-panel">

        <form
          className="an-filters"
          onSubmit={applyFilters}
        >

          <div className="an-field">

            <label htmlFor="userId">
              Customer ID
            </label>

            <input
              id="userId"
              name="userId"
              type="number"
              min="1"
              step="1"
              value={filters.userId}
              onChange={updateFilter}
              placeholder="All customers"
            />

          </div>

          <div className="an-field">

            <label htmlFor="orderId">
              Order ID
            </label>

            <input
              id="orderId"
              name="orderId"
              type="number"
              min="1"
              step="1"
              value={filters.orderId}
              onChange={updateFilter}
              placeholder="All orders"
            />

          </div>

          <div className="an-field">

            <label htmlFor="type">
              Notification type
            </label>

            <select
              id="type"
              name="type"
              value={filters.type}
              onChange={updateFilter}
            >

              <option value="">
                All notification types
              </option>

              {notificationTypes.map(type => (

                <option key={type} value={type}>

                  {formatType(type)}

                </option>

              ))}

            </select>

          </div>

          <div className="an-field">

            <label htmlFor="readStatus">
              Read status
            </label>

            <select
              id="readStatus"
              name="readStatus"
              value={filters.readStatus}
              onChange={updateFilter}
            >

              <option value="">
                All statuses
              </option>

              <option value="true">
                Read
              </option>

              <option value="false">
                Unread
              </option>

            </select>

          </div>

          <div className="an-filter-actions">

            <button
              type="submit"
              className="an-primary"
            >

              <Search size={16} />

              Apply filters

            </button>

            <button
              type="button"
              className="an-button"
              onClick={clearFilters}
            >

              Clear

            </button>

          </div>

        </form>

        {error ? (

          <div className="an-error">

            {error}

          </div>

        ) : loading ? (

          <div className="an-empty">

            Loading notifications...

          </div>

        ) : !data?.content?.length ? (

          <div className="an-empty">

            <Bell size={32} />

            No notifications found.

          </div>

        ) : (

          <>

            <div className="an-table-wrap">

              <table className="an-table">

                <thead>

                  <tr>

                    <th>Notification</th>

                    <th>Customer</th>

                    <th>Order</th>

                    <th>Type</th>

                    <th>Status</th>

                    <th>Created on</th>

                    <th>Action</th>

                  </tr>

                </thead>

                <tbody>

                  {data.content.map(notification => (

                    <tr key={notification.id}>

                      <td>

                        <strong>
                          {notification.title}
                        </strong>

                        <small>
                          Notification #{notification.id}
                        </small>

                      </td>

                      <td>
                        #{notification.userId}
                      </td>

                      <td>

                        {notification.orderId != null
                          ? `#${notification.orderId}`
                          : '—'}

                      </td>

                      <td>

                        <span className="an-type">

                          {formatType(notification.type)}

                        </span>

                      </td>

                      <td>

                        <span
                          className={
                            notification.read
                              ? 'an-status read'
                              : 'an-status unread'
                          }
                        >

                          {notification.read
                            ? 'Read'
                            : 'Unread'}

                        </span>

                      </td>

                      <td>
                        {formatDate(notification.createdAt)}
                      </td>

                      <td>

                        <button
                          type="button"
                          className="an-view"
                          onClick={() =>
                            setSelected(notification)
                          }
                        >

                          <Eye size={16} />

                          View

                        </button>

                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

            <div className="an-footer">

              <span>

                {data.totalElements} matching notification(s)

              </span>

              <div className="an-pagination">

                <button
                  type="button"
                  className="an-button"
                  disabled={data.first}
                  onClick={() =>
                    setPage(value => value - 1)
                  }
                >

                  <ChevronLeft size={16} />

                  Previous

                </button>

                <span>

                  Page {data.page + 1} of {data.totalPages}

                </span>

                <button
                  type="button"
                  className="an-button"
                  disabled={data.last}
                  onClick={() =>
                    setPage(value => value + 1)
                  }
                >

                  Next

                  <ChevronRight size={16} />

                </button>

              </div>

            </div>

          </>

        )}

      </section>

      {selected && (

        <section className="an-panel">

          <div className="an-detail-heading">

            <h2>Notification details</h2>

            <button
              type="button"
              className="an-button"
              onClick={() => setSelected(null)}
              aria-label="Close notification details"
            >

              <X size={20} />

            </button>

          </div>

          <h3>
            {selected.title}
          </h3>

          <div className="an-message">

            {selected.message}

          </div>

          <dl className="an-detail-grid">

            <div>

              <dt>Notification ID</dt>

              <dd>#{selected.id}</dd>

            </div>

            <div>

              <dt>Customer ID</dt>

              <dd>#{selected.userId}</dd>

            </div>

            <div>

              <dt>Order ID</dt>

              <dd>
                {selected.orderId ?? '—'}
              </dd>

            </div>

            <div>

              <dt>Notification type</dt>

              <dd>
                {formatType(selected.type)}
              </dd>

            </div>

            <div>

              <dt>Read status</dt>

              <dd>
                {selected.read ? 'Read' : 'Unread'}
              </dd>

            </div>

            <div>

              <dt>Event occurred at</dt>

              <dd>
                {formatDate(selected.occurredAt)}
              </dd>

            </div>

            <div>

              <dt>Created at</dt>

              <dd>
                {formatDate(selected.createdAt)}
              </dd>

            </div>

            <div>

              <dt>Read at</dt>

              <dd>
                {formatDate(selected.readAt)}
              </dd>

            </div>

          </dl>

        </section>

      )}

    </div>

  )
}
