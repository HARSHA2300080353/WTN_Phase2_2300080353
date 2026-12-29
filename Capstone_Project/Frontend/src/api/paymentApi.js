import { authApi } from './client'

export const paymentApi = {

  createPayment(orderId) {
    return authApi.post('/payments/create', {
      orderId: Number(orderId)
    })
  },

  verifyPayment(details) {
    return authApi.post('/payments/verify', details)
  },

  reportFailure(orderId, reason) {
    return authApi.post('/payments/failure', {
      orderId: Number(orderId),
      reason
    })
  },

  getPayment(orderId) {
    return authApi.get(`/payments/orders/${orderId}`)
  },

  getMyPayments(page = 0, size = 10) {
    return authApi.get('/payments/my', {
      params: { page, size }
    })
  },

  getTransactions(orderId) {
    return authApi.get(
      `/payments/orders/${orderId}/transactions`
    )
  },

  retrySynchronization(orderId) {
    return authApi.post(
      `/payments/orders/${orderId}/retry-sync`
    )
  }
}