import {
  useState,
  useEffect,
  useCallback,
  useRef
} from 'react'

import { NotificationContext } from './NotificationContext'
import { useAuth } from './AuthContext'

import {
  getUnreadCount
} from '../api/notificationApi'

function CustomerNotificationProvider({
  children,
  enabled
}) {

  const [unreadCount, setUnreadCount] = useState(0)

  const [loading, setLoading] = useState(enabled)

  const [error, setError] = useState(null)

  const requestVersion = useRef(0)

  const loadUnreadCount = useCallback(() => {

    if (!enabled) return Promise.resolve()

    const currentVersion = ++requestVersion.current

    return getUnreadCount()

      .then(data => {

        if (currentVersion !== requestVersion.current) {
          return
        }

        setUnreadCount(
          Number(data?.unreadCount ?? 0)
        )

        setError(null)

      })

      .catch(err => {

        if (currentVersion !== requestVersion.current) {
          return
        }

        setError(
          err.response?.data?.message ||
          'Unable to load notification count'
        )

        console.error(
          'Unable to refresh notifications:',
          err
        )

      })

      .finally(() => {

        if (currentVersion === requestVersion.current) {

          setLoading(false)

        }

      })

  }, [enabled])

  const refreshUnreadCount = useCallback(() => {

    if (!enabled) return Promise.resolve()

    setLoading(true)

    setError(null)

    return loadUnreadCount()

  }, [enabled, loadUnreadCount])

  useEffect(() => {

    if (!enabled) return

    loadUnreadCount()

    const intervalId = window.setInterval(
      loadUnreadCount,
      30000
    )

    window.addEventListener(
      'focus',
      loadUnreadCount
    )

    return () => {

      requestVersion.current += 1

      window.clearInterval(intervalId)

      window.removeEventListener(
        'focus',
        loadUnreadCount
      )

    }

  }, [enabled, loadUnreadCount])

  return (

    <NotificationContext.Provider
      value={{
        unreadCount,
        loading,
        error,
        refreshUnreadCount
      }}
    >

      {children}

    </NotificationContext.Provider>

  )
}

export default function NotificationProvider({
  children
}) {

  const {
    user,
    loading: authLoading
  } = useAuth()

  const enabled = Boolean(
    !authLoading &&
    user?.role === 'CUSTOMER' &&
    user?.userId != null
  )

  const sessionKey = enabled
    ? `customer-${user.userId}`
    : 'guest'

  return (

    <CustomerNotificationProvider
      key={sessionKey}
      enabled={enabled}
    >

      {children}

    </CustomerNotificationProvider>

  )
}