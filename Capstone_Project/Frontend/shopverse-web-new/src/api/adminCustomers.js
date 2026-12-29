import { authApi } from './client'

export const adminCustomerApi = {

  getCustomers(params, signal) {
    return authApi.get('/auth/admin/customers', {
      params,
      signal
    })
  },

  getCustomerCount(signal) {
    return authApi.get('/auth/admin/customers/count', {
      signal
    })
  },

  getCustomer(userId, signal) {
    return authApi.get(
      `/auth/admin/customers/${userId}`,
      { signal }
    )
  },

  getProfile(userId, signal) {
    return authApi.get(
      `/users/admin/customers/${userId}/profile`,
      { signal }
    )
  },

  getAddresses(userId, signal) {
    return authApi.get(
      `/users/admin/customers/${userId}/addresses`,
      { signal }
    )
  },

  getOrders(userId, params, signal) {
    return authApi.get(
      `/orders/admin/customers/${userId}/orders`,
      { params, signal }
    )
  }
}