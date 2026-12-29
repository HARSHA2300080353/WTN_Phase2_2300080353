import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import {
  Bell,
  CheckCheck,
  Check,
  Package,
  PackageCheck,
  Truck,
  CreditCard,
  RefreshCw,
  Trash2,
  ArrowLeft,
  ArrowRight
} from 'lucide-react'

import { toast } from 'sonner'

import {
  getMyNotifications,
  markNotificationAsRead,
  markAllNotificationsAsRead,
  deleteNotification
} from '../../api/notificationApi'

import { getErrorMessage } from '../../api/client'

import {
  useNotifications
} from '../../context/NotificationContext'

import './NotificationsPage.css'

function NotificationIcon({ type }) {

  switch (type) {

    case 'PAYMENT_SUCCESS':
    case 'PAYMENT_FAILED':
    case 'PAYMENT_FAILURE':
      return <CreditCard size={23} />

    case 'ORDER_DELIVERED':
      return <PackageCheck size={23} />

    case 'ORDER_SHIPPED':
    case 'OUT_FOR_DELIVERY':
      return <Truck size={23} />

    case 'ORDER_PLACED':
    case 'ORDER_CONFIRMED':
    case 'SHIPMENT_CREATED':
      return <Package size={23} />

    default:
      return <Bell size={23} />
  }
}

function formatDate(value) {

  if (!value) return ''

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return ''

  return date.toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit'
  })
}

const trackingTypes = [
  'SHIPMENT_CREATED',
  'ORDER_SHIPPED',
  'OUT_FOR_DELIVERY',
  'ORDER_DELIVERED'
]

export default function NotificationsPage() {

  const {
    unreadCount,
    refreshUnreadCount
  } = useNotifications()

  const [notifications, setNotifications] = useState([])

  const [unreadOnly, setUnreadOnly] = useState(false)

  const [page, setPage] = useState(0)

  const [totalPages, setTotalPages] = useState(0)

  const [totalElements, setTotalElements] = useState(0)

  const [loading, setLoading] = useState(true)

  const [error, setError] = useState('')

  const [busy, setBusy] = useState(false)

  const [revision, setRevision] = useState(0)

  useEffect(() => {

    let active = true

    async function loadNotifications() {

      setLoading(true)
      setError('')

      try {

        const data = await getMyNotifications({
          unreadOnly,
          page,
          size: 10
        })

        if (!active) return

        const pages = data.totalPages || 0

        if (page > 0 && page >= pages) {

          setPage(Math.max(0, pages - 1))

          return
        }

        setNotifications(data.content || [])
        setTotalPages(pages)
        setTotalElements(data.totalElements || 0)

      } catch (err) {

        if (active) {

          setError(getErrorMessage(err))
        }

      } finally {

        if (active) {

          setLoading(false)
        }
      }
    }

    loadNotifications()

    return () => {
      active = false
    }

  }, [unreadOnly, page, revision])

  function refreshPage() {

    setRevision(value => value + 1)

    refreshUnreadCount()
  }

  function changeFilter(value) {

    setPage(0)
    setUnreadOnly(value)
  }

  async function performAction(action, message) {

    if (busy) return

    setBusy(true)

    try {

      await action()

      toast.success(message)

      refreshPage()

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setBusy(false)
    }
  }

  function handleMarkRead(id) {

    performAction(
      () => markNotificationAsRead(id),
      'Notification marked as read'
    )
  }

  function handleMarkAll() {

    performAction(
      markAllNotificationsAsRead,
      'All notifications marked as read'
    )
  }

  function handleDelete(id) {

    if (!window.confirm('Delete this notification?')) {

      return
    }

    performAction(
      () => deleteNotification(id),
      'Notification deleted'
    )
  }

  return (

    <main className="sv-notifications-page">

      <Link
        to="/account"
        className="sv-notification-back"
      >
        <ArrowLeft size={17} />
        Back to account
      </Link>

      <div className="sv-notification-heading">

        <div>
          <h1>Notifications</h1>

          <p>
            Stay updated on your orders, payments
            and deliveries.
          </p>
        </div>

        <span className="sv-notification-count">
          <Bell size={17} />
          {unreadCount} unread
        </span>

      </div>

      <section className="sv-notification-panel">

        <div className="sv-notification-toolbar">

          <div className="sv-notification-tabs">

            <button
              type="button"
              className={!unreadOnly ? 'active' : ''}
              onClick={() => changeFilter(false)}
            >
              All notifications
            </button>

            <button
              type="button"
              className={unreadOnly ? 'active' : ''}
              onClick={() => changeFilter(true)}
            >
              Unread
            </button>

          </div>

          <div className="sv-notification-actions">

            <button
              type="button"
              onClick={handleMarkAll}
              disabled={busy || loading || unreadCount === 0}
            >
              <CheckCheck size={18} />
              Mark all as read
            </button>

            <button
              type="button"
              onClick={refreshPage}
              disabled={loading || busy}
              aria-label="Refresh notifications"
              title="Refresh notifications"
            >
              <RefreshCw size={17} />
            </button>

          </div>

        </div>

        {loading ? (

          <div className="sv-notification-empty">
            Loading notifications...
          </div>

        ) : error ? (

          <div className="sv-notification-error">
            <p>{error}</p>

            <button onClick={refreshPage}>
              Try again
            </button>
          </div>

        ) : notifications.length === 0 ? (

          <div className="sv-notification-empty">

            <Bell size={42} />

            <h3>
              {unreadOnly
                ? 'You are all caught up!'
                : 'No notifications yet'}
            </h3>

            <p>
              {unreadOnly
                ? 'You have no unread notifications.'
                : 'Your order and delivery updates will appear here.'}
            </p>

          </div>

        ) : (

          <div className="sv-notification-list">

            {notifications.map(notification => (

              <article
                key={notification.id}
                className={`sv-notification-card ${
                  !notification.read ? 'unread' : ''
                }`}
              >

                <div className="sv-notification-icon">

                  <NotificationIcon
                    type={notification.type}
                  />

                </div>

                <div className="sv-notification-body">

                  <div className="sv-notification-title">

                    <h3>{notification.title}</h3>

                    {!notification.read && (
                      <span className="sv-unread-dot" />
                    )}

                  </div>

                  <p>{notification.message}</p>

                  <div className="sv-notification-date">

                    {notification.orderId && (
                      <span>
                        Order #{notification.orderId}
                      </span>
                    )}

                    <span>
                      {formatDate(
                        notification.occurredAt ||
                        notification.createdAt
                      )}
                    </span>

                  </div>

                  {notification.orderId && (

                    <div className="sv-notification-links">

                      <Link
                        to={`/orders/${notification.orderId}`}
                      >
                        View order
                        <ArrowRight size={14} />
                      </Link>

                      {trackingTypes.includes(
                        notification.type
                      ) && (

                        <Link
                          to={`/orders/${notification.orderId}/tracking`}
                        >
                          Track order
                          <Truck size={15} />
                        </Link>

                      )}

                    </div>
                  )}

                </div>

                <div className="sv-notification-item-actions">

                  {!notification.read && (

                    <button
                      type="button"
                      disabled={busy}
                      onClick={() =>
                        handleMarkRead(notification.id)
                      }
                      title="Mark as read"
                      aria-label="Mark notification as read"
                    >
                      <Check size={18} />
                    </button>

                  )}

                  <button
                    type="button"
                    disabled={busy}
                    onClick={() =>
                      handleDelete(notification.id)
                    }
                    className="delete"
                    title="Delete notification"
                    aria-label="Delete notification"
                  >
                    <Trash2 size={18} />
                  </button>

                </div>

              </article>

            ))}

          </div>

        )}

        {!loading && !error && totalPages > 1 && (

          <div className="sv-notification-pagination">

            <button
              disabled={page === 0 || busy}
              onClick={() => setPage(value => value - 1)}
            >
              <ArrowLeft size={16} />
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              disabled={page + 1 >= totalPages || busy}
              onClick={() => setPage(value => value + 1)}
            >
              Next
              <ArrowRight size={16} />
            </button>

          </div>

        )}

        {!loading && !error && (

          <p className="sv-notification-total">
            {totalElements} notification(s)
          </p>

        )}

      </section>

    </main>
  )
}