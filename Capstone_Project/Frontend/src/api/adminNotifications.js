import { authApi } from './client'

export const adminNotificationApi = {

  getNotifications(params, signal) {

    return authApi.get('/notifications/admin', {
      params,
      signal
    })

  }

}