import { authApi } from './client'

export const cartApi = {

  getCart(signal) {
    return authApi.get('/cart', { signal })
  },

  addItem(productId, quantity = 1) {
    return authApi.post('/cart/items', {
      productId: Number(productId),
      quantity
    })
  },

  updateItem(itemId, quantity) {
    return authApi.put(`/cart/items/${itemId}`, {
      quantity
    })
  },

  removeItem(itemId) {
    return authApi.delete(`/cart/items/${itemId}`)
  },

  clearCart() {
    return authApi.delete('/cart/clear')
  },

  validateCheckout(signal) {
  return authApi.post(
    '/cart/checkout/validate',
    undefined,
    { signal }
  )
}

}