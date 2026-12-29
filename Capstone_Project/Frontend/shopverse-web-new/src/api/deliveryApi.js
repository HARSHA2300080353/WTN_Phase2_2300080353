import { authApi } from './client'

export const deliveryApi = {

  getShipment(orderId, signal) {
    return authApi.get(
      `/delivery/orders/${orderId}`,
      { signal }
    )
  },

  getTrackingHistory(orderId, signal) {
    return authApi.get(
      `/delivery/orders/${orderId}/history`,
      { signal }
    )
  },

  trackByNumber(trackingNumber, signal) {
    return authApi.get(
      `/delivery/track/${encodeURIComponent(trackingNumber)}`,
      { signal }
    )
  },

  getMyShipments(params = {}, signal) {
    return authApi.get('/delivery/my', {
      params,
      signal
    })
  }
}