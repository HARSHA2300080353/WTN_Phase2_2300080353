import {
  useEffect,
  useRef,
  useState
} from 'react'

import { WishlistContext } from './WishlistContext'
import { useAuth } from './AuthContext'
import { useCart } from './CartContext'

import { wishlistApi } from '../api/wishlistApi'
import { getErrorMessage } from '../api/client'

function validateId(id) {

  const value = Number(id)

  if (!Number.isSafeInteger(value) || value <= 0) {

    throw new Error(
      'Invalid product or wishlist item ID.'
    )

  }

  return value
}

function CustomerWishlistProvider({
  children,
  enabled
}) {

  const [wishlist, setWishlist] = useState(null)

  const [loading, setLoading] = useState(enabled)

  const [busy, setBusy] = useState(false)

  const [error, setError] = useState('')

  const operationLock = useRef(false)

  const {
    moveWishlistItemToCart
  } = useCart()

  const items = wishlist?.items || []

  useEffect(() => {

    if (!enabled) return

    const controller = new AbortController()

    wishlistApi
      .getWishlist(controller.signal)

      .then(response => {

        if (controller.signal.aborted) return

        setWishlist(response.data)

        setError('')

      })

      .catch(requestError => {

        if (controller.signal.aborted) return

        setWishlist(null)

        setError(getErrorMessage(requestError))

      })

      .finally(() => {

        if (!controller.signal.aborted) {

          setLoading(false)

        }

      })

    return () => controller.abort()

  }, [enabled])

  async function runOperation(operation) {

    if (!enabled) {

      throw new Error(
        'Please sign in as a customer.'
      )

    }

    if (loading || operationLock.current) {

      throw new Error(
        'A wishlist operation is already in progress.'
      )

    }

    operationLock.current = true

    setBusy(true)

    setError('')

    try {

      return await operation()

    } catch (requestError) {

      const message = getErrorMessage(requestError)

      setError(message)

      throw new Error(message, {
        cause: requestError
      })

    } finally {

      operationLock.current = false

      setBusy(false)

    }
  }

  function isWishlisted(productId) {

    return items.some(
      item =>
        String(item.productId) === String(productId)
    )

  }

  async function refreshWishlist() {

    return runOperation(async () => {

      const response = await wishlistApi.getWishlist()

      setWishlist(response.data)

      return response.data

    })

  }

  async function addItem(productId) {

    const validProductId = validateId(productId)

    return runOperation(async () => {

      const response = await wishlistApi.addItem(
        validProductId
      )

      setWishlist(response.data)

      return response.data

    })

  }

  async function reloadAfterChange(message) {

    setWishlist(null)

    try {

      const response = await wishlistApi.getWishlist()

      setWishlist(response.data)

      return response.data

    } catch (requestError) {

      throw new Error(
        `${message} Unable to refresh wishlist. Please refresh and try again.`,
        {
          cause: requestError
        }
      )

    }
  }

  async function removeItem(itemId) {

    const validItemId = validateId(itemId)

    return runOperation(async () => {

      await wishlistApi.removeItem(validItemId)

      return reloadAfterChange(
        'Product removed successfully.'
      )

    })

  }

  async function toggleWishlist(productId) {

    const validProductId = validateId(productId)

    if (!wishlist) {

      throw new Error(
        'Wishlist unavailable. Please refresh your wishlist.'
      )

    }

    const existingItem = items.find(
      item =>
        String(item.productId) === String(validProductId)
    )

    if (existingItem) {

      await removeItem(existingItem.id)

      return false

    }

    await addItem(validProductId)

    return true

  }

  async function clearWishlist() {

    return runOperation(async () => {

      await wishlistApi.clearWishlist()

      return reloadAfterChange(
        'Wishlist cleared successfully.'
      )

    })

  }

  async function moveToCart(itemId, quantity = 1) {

    const validItemId = validateId(itemId)

    if (
      !Number.isInteger(quantity) ||
      quantity < 1 ||
      quantity > 100
    ) {

      throw new Error(
        'Quantity must be between 1 and 100.'
      )

    }

    return runOperation(async () => {

      const updatedCart = await moveWishlistItemToCart(
        validItemId,
        quantity
      )

      await reloadAfterChange(
        'Product moved to cart successfully.'
      )

      return updatedCart

    })

  }

  return (

    <WishlistContext.Provider
      value={{

        wishlist,

        items,

        loading,

        busy,

        error,

        totalItems: wishlist?.totalItems || 0,

        isWishlisted,

        refreshWishlist,

        addItem,

        removeItem,

        toggleWishlist,

        clearWishlist,

        moveToCart

      }}
    >

      {children}

    </WishlistContext.Provider>

  )
}

export default function WishlistProvider({
  children
}) {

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

    <CustomerWishlistProvider
      key={sessionKey}
      enabled={enabled}
    >

      {children}

    </CustomerWishlistProvider>

  )
}