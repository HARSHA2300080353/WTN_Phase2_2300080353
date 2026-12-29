import { authApi } from './client'

export const userApi = {

  getProfile(signal) {
    return authApi.get('/users/profile', { signal })
  },

  createProfile(data) {
    return authApi.post('/users/profile', data)
  },

  updateProfile(data) {
    return authApi.put('/users/profile', data)
  },

  getAddresses(signal) {
    return authApi.get('/users/addresses', { signal })
  },

  addAddress(data) {
    return authApi.post('/users/addresses', data)
  },

  updateAddress(id, data) {
    return authApi.put(`/users/addresses/${id}`, data)
  },

  deleteAddress(id) {
    return authApi.delete(`/users/addresses/${id}`)
  },

  setDefaultAddress(id) {
    return authApi.patch(
      `/users/addresses/${id}/default`
    )
  }

}