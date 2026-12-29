import { authApi } from './client'

export async function getMyNotifications({
  unreadOnly = false,
  page = 0,
  size = 10
} = {}) {

  const response = await authApi.get('/notifications', {
    params: {
      unreadOnly,
      page,
      size
    }
  })

  return response.data
}

export async function getNotification(notificationId) {

  const response = await authApi.get(
    `/notifications/${notificationId}`
  )

  return response.data
}

export async function getUnreadCount() {

  const response = await authApi.get(
    '/notifications/unread-count'
  )

  return response.data
}

export async function markNotificationAsRead(notificationId) {

  const response = await authApi.patch(
    `/notifications/${notificationId}/read`
  )

  return response.data
}

export async function markAllNotificationsAsRead() {

  const response = await authApi.patch(
    '/notifications/read-all'
  )

  return response.data
}

export async function deleteNotification(notificationId) {

  const response = await authApi.delete(
    `/notifications/${notificationId}`
  )

  return response.data
}