import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import {
  Star,
  MessageSquare,
  ChevronLeft,
  ChevronRight,
  Pencil,
  Trash2
} from 'lucide-react'

import {
  publicApi,
  authApi,
  getErrorMessage
} from '../../api/client'

import { useAuth } from '../../context/AuthContext'

import './ProductReviews.css'

function RatingStars({ rating, size = 18 }) {
  return (
    <span
      className="review-stars"
      aria-label={`${rating} out of 5 stars`}
    >
      {[1, 2, 3, 4, 5].map(star => (
        <Star
          key={star}
          size={size}
          fill={
            star <= Math.round(rating)
              ? '#f59e0b'
              : 'none'
          }
          color={
            star <= Math.round(rating)
              ? '#f59e0b'
              : '#cbd5e1'
          }
        />
      ))}
    </span>
  )
}

function formatReviewDate(date) {
  if (!date) return ''

  const parsedDate = new Date(date)

  if (Number.isNaN(parsedDate.getTime())) return ''

  return parsedDate.toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'long',
    year: 'numeric'
  })
}

export default function ProductReviews({
  product,
  onChanged
}) {
  const {
    user,
    isAuthenticated,
    loading: authLoading
  } = useAuth()

  const [page, setPage] = useState(0)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState(null)

  const [rating, setRating] = useState(0)
  const [hoverRating, setHoverRating] = useState(0)
  const [comment, setComment] = useState('')
  const [editingId, setEditingId] = useState(null)

  const [busy, setBusy] = useState(false)
  const [formError, setFormError] = useState('')
  const [success, setSuccess] = useState('')

  const isCustomer =
    isAuthenticated && user?.role === 'CUSTOMER'

  const loading =
    result?.page !== page ||
    result?.revision !== revision ||
    result?.productId !== product.id

  const reviews = loading
    ? []
    : result?.data?.content || []

  const totalPages = result?.data?.totalPages || 0

  const averageRating = Number(
    product.averageRating || 0
  )

  const reviewCount = Number(
    product.reviewCount || 0
  )

  function ownsReview(review) {
    return Boolean(
      isCustomer &&
      user?.userId != null &&
      String(user.userId) === String(review.userId)
    )
  }

  const ownReview = reviews.find(ownsReview)

  useEffect(() => {
    const controller = new AbortController()

    publicApi
      .get(`/reviews/product/${product.id}`, {
        params: {
          page,
          size: 5
        },
        signal: controller.signal
      })
      .then(response => {
        if (controller.signal.aborted) return

        setResult({
          productId: product.id,
          page,
          revision,
          data: response.data,
          error: ''
        })
      })
      .catch(error => {
        if (controller.signal.aborted) return

        setResult({
          productId: product.id,
          page,
          revision,
          data: null,
          error: getErrorMessage(error)
        })
      })

    return () => controller.abort()
  }, [product.id, page, revision])

  function resetForm() {
    setRating(0)
    setHoverRating(0)
    setComment('')
    setEditingId(null)
    setFormError('')
  }

  function refreshReviews() {
    setPage(0)
    setRevision(value => value + 1)
    onChanged?.()
  }

  function startEditing(review) {
    if (!ownsReview(review) || busy) return

    setEditingId(review.id)
    setRating(Number(review.rating))
    setComment(review.comment || '')
    setFormError('')
    setSuccess('')
  }

  async function submitReview(event) {
    event.preventDefault()

    if (!isCustomer || busy) return

    setFormError('')
    setSuccess('')

    if (
      !Number.isInteger(rating) ||
      rating < 1 ||
      rating > 5
    ) {
      setFormError('Please select a rating.')
      return
    }

    if (comment.length > 2000) {
      setFormError(
        'Review must not exceed 2000 characters.'
      )
      return
    }

    if (
      editingId !== null &&
      !reviews.some(
        review =>
          review.id === editingId &&
          ownsReview(review)
      )
    ) {
      setFormError(
        'You can only edit your own review.'
      )
      return
    }

    setBusy(true)

    const payload = {
      rating,
      comment: comment.trim()
    }

    try {
      if (editingId !== null) {
        await authApi.put(
          `/reviews/${editingId}`,
          payload
        )

        setSuccess('Review updated successfully.')
      } else {
        await authApi.post(
          `/reviews/product/${product.id}`,
          payload
        )

        setSuccess('Review submitted successfully.')
      }

      resetForm()
      refreshReviews()

    } catch (error) {
      if (error.response?.status === 401) {
        setFormError(
          'Your session has expired. Please sign in again.'
        )
      } else if (error.response?.status === 409) {
        setFormError(
          'A review already exists for this product. ' +
          'Find your existing review and edit it instead.'
        )
      } else {
        setFormError(getErrorMessage(error))
      }
    } finally {
      setBusy(false)
    }
  }

  async function deleteReview(review) {
    if (!ownsReview(review) || busy) return

    const confirmed = window.confirm(
      'Are you sure you want to delete your review?'
    )

    if (!confirmed) return

    setBusy(true)
    setFormError('')
    setSuccess('')

    try {
      await authApi.delete(`/reviews/${review.id}`)

      resetForm()

      setSuccess('Review deleted successfully.')

      refreshReviews()

    } catch (error) {
      setFormError(getErrorMessage(error))
    } finally {
      setBusy(false)
    }
  }

  function changePage(nextPage) {
    resetForm()
    setSuccess('')
    setPage(nextPage)
  }

  return (
    <section className="reviews-section">

      <div className="reviews-heading">
        <div>
          <h2>Ratings & Reviews</h2>

          <p>
            See what customers think about this product.
          </p>
        </div>

        <MessageSquare size={27} />
      </div>

      <div className="reviews-summary">

        <div className="reviews-score">
          <strong>
            {averageRating.toFixed(1)}
            <span>/5</span>
          </strong>

          <RatingStars
            rating={averageRating}
            size={22}
          />

          <p>
            {reviewCount} customer
            {reviewCount === 1 ? ' review' : ' reviews'}
          </p>
        </div>

        <div className="reviews-summary-content">
          <h3>Customer feedback</h3>

          <p>
            Explore experiences shared by
            ShopVerse customers.
          </p>
        </div>
      </div>

      {success && (
        <div className="review-success" role="status">
          {success}
        </div>
      )}

      {formError && (
        <div className="review-error" role="alert">
          {formError}
        </div>
      )}

      {authLoading ? (
        <div className="review-login-box">
          Checking your session...
        </div>
      ) : !isAuthenticated ? (
        <div className="review-login-box">

          <div>
            <h3>Share your experience</h3>

            <p>
              Sign in to rate and review this product.
            </p>
          </div>

          <Link
            to="/login"
            className="review-submit-button"
            state={{ from: `/products/${product.id}` }}
          >
            Sign in
          </Link>

        </div>
      ) : isCustomer ? (
        ownReview && editingId === null ? (
          <div className="review-login-box">

            <div>
              <h3>You have reviewed this product</h3>

              <p>
                You can update your existing review.
              </p>
            </div>

            <button
              type="button"
              className="review-submit-button"
              disabled={busy}
              onClick={() => startEditing(ownReview)}
            >
              Edit review
            </button>

          </div>
        ) : (
          <form
            className="review-form"
            onSubmit={submitReview}
          >
            <h3>
              {editingId !== null
                ? 'Edit your review'
                : 'Write a review'}
            </h3>

            <label>Overall rating</label>

            <div
              className="review-star-picker"
              role="group"
              aria-label="Choose a rating"
              onMouseLeave={() => setHoverRating(0)}
            >
              {[1, 2, 3, 4, 5].map(star => (
                <button
                  type="button"
                  key={star}
                  disabled={busy}
                  aria-label={`Rate ${star} out of 5`}
                  aria-pressed={rating === star}
                  onMouseEnter={() => setHoverRating(star)}
                  onClick={() => setRating(star)}
                >
                  <Star
                    size={32}
                    fill={
                      star <= (hoverRating || rating)
                        ? '#f59e0b'
                        : 'none'
                    }
                    color={
                      star <= (hoverRating || rating)
                        ? '#f59e0b'
                        : '#cbd5e1'
                    }
                  />
                </button>
              ))}

              <span>
                {rating > 0
                  ? `${rating} out of 5`
                  : 'Select rating'}
              </span>

            </div>

            <label htmlFor="reviewComment">
              Your review
            </label>

            <textarea
              id="reviewComment"
              value={comment}
              onChange={event =>
                setComment(event.target.value)
              }
              placeholder="Share your experience..."
              maxLength={2000}
              rows={5}
              disabled={busy}
            />

            <div className="review-character-count">
              {comment.length} / 2000
            </div>

            <div className="review-form-actions">

              <button
                type="submit"
                className="review-submit-button"
                disabled={busy || rating === 0 || loading}
              >
                {busy
                  ? 'Please wait...'
                  : editingId !== null
                    ? 'Update review'
                    : 'Submit review'}
              </button>

              {editingId !== null && (
                <button
                  type="button"
                  className="review-cancel-button"
                  disabled={busy}
                  onClick={resetForm}
                >
                  Cancel
                </button>
              )}

            </div>
          </form>
        )
      ) : null}

      <div className="reviews-list">

        {loading ? (
          <div className="reviews-empty">
            Loading reviews...
          </div>
        ) : result?.error ? (
          <div className="reviews-empty" role="alert">

            <p>{result.error}</p>

            <button
              type="button"
              className="reviews-action"
              onClick={() =>
                setRevision(value => value + 1)
              }
            >
              Try again
            </button>

          </div>
        ) : reviews.length === 0 ? (
          <div className="reviews-empty">

            <MessageSquare size={35} />

            <h3>No reviews yet</h3>

            <p>Be the first to review this product.</p>

          </div>
        ) : (
          reviews.map(review => (
            <article
              className="review-item"
              key={review.id}
            >

              <div className="review-item-header">

                <div className="review-customer">

                  <div className="review-avatar">
                    {review.customerName
                      ?.trim()
                      .charAt(0)
                      .toUpperCase() || 'C'}
                  </div>

                  <div>
                    <h4>
                      {review.customerName || 'Customer'}

                      {ownsReview(review) && (
                        <span className="own-review-label">
                          Your review
                        </span>
                      )}
                    </h4>

                    <span className="review-date">
                      {formatReviewDate(review.createdAt)}
                    </span>
                  </div>

                </div>

                <div className="review-rating-badge">
                  <Star size={14} fill="currentColor" />

                  {Number(review.rating).toFixed(1)}
                </div>

              </div>

              <RatingStars
                rating={Number(review.rating)}
              />

              {review.comment && (
                <p className="review-comment">
                  {review.comment}
                </p>
              )}

              {ownsReview(review) && (
                <div className="review-owner-actions">

                  <button
                    type="button"
                    disabled={busy}
                    onClick={() => startEditing(review)}
                  >
                    <Pencil size={15} />
                    Edit
                  </button>

                  <button
                    type="button"
                    className="review-delete-button"
                    disabled={busy}
                    onClick={() => deleteReview(review)}
                  >
                    <Trash2 size={15} />
                    Delete
                  </button>

                </div>
              )}

            </article>
          ))
        )}

      </div>

      {!loading &&
        !result?.error &&
        totalPages > 1 && (
          <div className="review-pagination">

            <button
              type="button"
              disabled={page === 0 || busy}
              onClick={() => changePage(page - 1)}
            >
              <ChevronLeft size={18} />
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              type="button"
              disabled={page >= totalPages - 1 || busy}
              onClick={() => changePage(page + 1)}
            >
              Next
              <ChevronRight size={18} />
            </button>

          </div>
        )}

    </section>
  )
}