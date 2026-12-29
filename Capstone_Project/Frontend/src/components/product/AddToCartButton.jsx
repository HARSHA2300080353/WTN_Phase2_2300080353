import { useState } from 'react'
import {
  useNavigate,
  useLocation
} from 'react-router-dom'

import {
  ShoppingCart,
  LoaderCircle
} from 'lucide-react'

import { toast } from 'sonner'

import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'

import './AddToCartButton.css'

export default function AddToCartButton({
  product,
  quantity = 1,
  disabled = false
}) {
  const navigate = useNavigate()
  const location = useLocation()

  const {
    isAuthenticated,
    isAdmin,
    loading: authLoading
  } = useAuth()

  const {
    addItem,
    busy,
    loading
  } = useCart()

  const [adding, setAdding] = useState(false)

  if (isAdmin) return null

  async function handleAddToCart() {
    if (!isAuthenticated) {
      toast.info(
        'Please sign in to add products to your cart.'
      )

      navigate('/login', {
        state: {
          from: location.pathname
        }
      })

      return
    }

    if (adding || busy || loading || disabled) {
      return
    }

    setAdding(true)

    try {
      await addItem(product.id, quantity)

      toast.success(
        `${product.name} added to your cart`
      )

    } catch (error) {
      toast.error(
        error.message || 'Unable to add product.'
      )
    } finally {
      setAdding(false)
    }
  }

  return (
    <button
      type="button"
      className="add-to-cart-button"
      onClick={handleAddToCart}
      disabled={
        disabled ||
        adding ||
        busy ||
        loading ||
        authLoading ||
        product.active === false
      }
    >
      {adding ? (
        <LoaderCircle
          size={18}
          className="cart-button-spinner"
        />
      ) : (
        <ShoppingCart size={18} />
      )}

      <span>
        {adding ? 'Adding...' : 'Add to Cart'}
      </span>
    </button>
  )
}