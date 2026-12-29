import {
  useEffect,
  useRef,
  useState
} from 'react'

import { CartContext } from './CartContext'
import { useAuth } from './AuthContext'
import { cartApi } from '../api/cartApi'
import { getErrorMessage } from '../api/client'
import { wishlistApi } from '../api/wishlistApi'

function validateId(id, name) {
  const value = Number(id)

  if (!Number.isSafeInteger(value) || value <= 0) {
    throw new Error(`Invalid ${name}.`)
  }

  return value
}

function validateQuantity(quantity) {
  if (
    !Number.isInteger(quantity) ||
    quantity < 1 ||
    quantity > 100
  ) {
    throw new Error(
      'Quantity must be between 1 and 100.'
    )
  }
}

function CustomerCartProvider({
  children,
  enabled
}) {
  const [cart, setCart] = useState(null)
  const [loading, setLoading] = useState(enabled)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  const operationLock = useRef(false)

  // Automatically load customer cart

  useEffect(() => {
    if (!enabled) return

    const controller = new AbortController()

    cartApi
      .getCart(controller.signal)
      .then(response => {
        if (controller.signal.aborted) return

        setCart(response.data)
        setError('')
      })
      .catch(requestError => {
        if (controller.signal.aborted) return

        setCart(null)
        setError(getErrorMessage(requestError))
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()

  }, [enabled])

  // Prevent overlapping cart operations

  async function runOperation(operation) {
    if (!enabled) {
      throw new Error(
        'Please sign in as a customer.'
      )
    }

    if (loading || operationLock.current) {
      throw new Error(
        'A cart operation is already in progress.'
      )
    }

    operationLock.current = true

    setBusy(true)
    setError('')

    try {
      return await operation()

    } catch (error) {
  throw new Error(getErrorMessage(error), {
    cause: error
  })
} finally {
      operationLock.current = false

      setBusy(false)
    }
  }

  // Refresh cart

  async function refreshCart() {
    return runOperation(async () => {
      const response = await cartApi.getCart()

      setCart(response.data)

      return response.data
    })
  }

  // Add product to cart

  async function addItem(productId, quantity = 1) {
    const validProductId = validateId(
      productId,
      'product ID'
    )

    validateQuantity(quantity)

    return runOperation(async () => {
      const response = await cartApi.addItem(
        validProductId,
        quantity
      )

      setCart(response.data)

      return response.data
    })
  }

  // Update product quantity

  async function updateQuantity(itemId, quantity) {
    const validItemId = validateId(
      itemId,
      'cart item ID'
    )

    validateQuantity(quantity)

    return runOperation(async () => {
      const response = await cartApi.updateItem(
        validItemId,
        quantity
      )

      setCart(response.data)

      return response.data
    })
  }

  // Reload cart after a successful deletion

  async function reloadAfterDeletion(message) {
    setCart(null)

    try {
      const response = await cartApi.getCart()

      setCart(response.data)

      return response.data

    } catch {
      throw new Error(
        `${message} Unable to refresh the cart. ` +
        'Please refresh the cart and try again.'
      )
    }
  }

  // Remove individual cart item

  async function removeItem(itemId) {
    const validItemId = validateId(
      itemId,
      'cart item ID'
    )

    return runOperation(async () => {
      await cartApi.removeItem(validItemId)

      return reloadAfterDeletion(
        'Item removed successfully.'
      )
    })
  }

  // Clear entire shopping cart

  async function clearCart() {
    return runOperation(async () => {
      await cartApi.clearCart()

      return reloadAfterDeletion(
        'Cart cleared successfully.'
      )
    })
  }

  async function moveWishlistItemToCart(itemId, quantity = 1) {
  const validItemId = validateId(
    itemId,
    'wishlist item ID'
  )

  validateQuantity(quantity)

  return runOperation(async () => {

    const response = await wishlistApi.moveToCart(
      validItemId,
      quantity
    )

    setCart(response.data)

    return response.data

  })
}


  return (
    <CartContext.Provider
      value={{
        cart,
        loading,
        busy,
        error,

        items: cart?.items || [],

        totalItems: cart?.totalItems || 0,

        totalQuantity: cart?.totalQuantity || 0,

        totalAmount: cart?.totalAmount || 0,

        checkoutEligible:
          cart?.checkoutEligible || false,

        refreshCart,
        addItem,
        updateQuantity,
        removeItem,
        clearCart,
        moveWishlistItemToCart
      }}
    >
      {children}
    </CartContext.Provider>
  )
}

export default function CartProvider({ children }) {
  const {
    user,
    isAuthenticated
  } = useAuth()

  const enabled = Boolean(
    isAuthenticated &&
    user?.role === 'CUSTOMER' &&
    user?.userId != null
  )

  const sessionKey = enabled
    ? `customer-${user.userId}`
    : 'guest'

  return (
    <CustomerCartProvider
      key={sessionKey}
      enabled={enabled}
    >
      {children}
    </CustomerCartProvider>
  )
}