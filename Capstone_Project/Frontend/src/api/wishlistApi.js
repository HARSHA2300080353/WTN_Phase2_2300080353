import { authApi } from './client'

export const wishlistApi = {

  getWishlist(signal) {
    return authApi.get('/wishlist', { signal })
  },

  addItem(productId) {
    return authApi.post('/wishlist/items', {
      productId: Number(productId)
    })
  },

  removeItem(itemId) {
    return authApi.delete(`/wishlist/items/${itemId}`)
  },

  clearWishlist() {
    return authApi.delete('/wishlist/clear')
  },

  moveToCart(itemId, quantity = 1) {
    return authApi.post(
      `/wishlist/items/${itemId}/move-to-cart`,
      { quantity }
    )
  }

}