import { useState } from 'react'
import {
  useNavigate,
  useLocation
} from 'react-router-dom'

import {
  Heart,
  LoaderCircle
} from 'lucide-react'

import { toast } from 'sonner'

import { useAuth } from '../../context/AuthContext'
import { useWishlist } from '../../context/WishlistContext'

import './WishlistButton.css'

export default function WishlistButton({ product }) {
  const navigate = useNavigate()
  const location = useLocation()

  const {
    isAuthenticated,
    isAdmin,
    loading: authLoading
  } = useAuth()

  const {
    wishlist,
    isWishlisted,
    toggleWishlist,
    loading,
    busy
  } = useWishlist()

  const [saving, setSaving] = useState(false)

  const saved = isWishlisted(product.id)

  if (isAdmin) return null

  async function handleWishlist() {

    if (!isAuthenticated) {
      toast.info(
        'Please sign in to manage your wishlist.'
      )

      navigate('/login', {
        state: {
          from: location.pathname + location.search
        }
      })

      return
    }

    if (saving || busy || loading) return

    setSaving(true)

    try {
      const added = await toggleWishlist(product.id)

      toast.success(
        added
          ? `${product.name} added to wishlist`
          : `${product.name} removed from wishlist`
      )

    } catch (error) {
      toast.error(error.message)

    } finally {
      setSaving(false)
    }
  }

  return (
    <button
      type="button"
      className={`wishlist-button ${saved ? 'saved' : ''}`}
      onClick={handleWishlist}
      disabled={
        saving ||
        busy ||
        loading ||
        authLoading ||
        (isAuthenticated && !wishlist) ||
        (!saved && product.active === false)
      }
      aria-label={
        saved
          ? `Remove ${product.name} from wishlist`
          : `Add ${product.name} to wishlist`
      }
      aria-pressed={saved}
      title={
        saved
          ? 'Remove from wishlist'
          : 'Add to wishlist'
      }
    >
      {saving ? (
        <LoaderCircle
          size={21}
          className="cart-button-spinner"
        />
      ) : (
        <Heart
          size={22}
          fill={saved ? 'currentColor' : 'none'}
        />
      )}
    </button>
  )
}