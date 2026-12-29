import { authApi } from './client'

export const orderApi = {

  placeOrder(addressId) {
    return authApi.post('/orders', {
      addressId: Number(addressId)
    })
  },

  getOrders({
    page = 0,
    size = 10,
    status
  } = {}) {
    return authApi.get('/orders', {
      params: {
        page,
        size,
        ...(status ? { status } : {})
      }
    })
  },

  getOrder(orderId, signal) {
    return authApi.get(`/orders/${orderId}`, {
      signal
    })
  },

  cancelOrder(orderId, reason) {
    return authApi.patch(
      `/orders/${orderId}/cancel`,
      { reason }
    )
  }

}