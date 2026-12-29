import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Star, PackageCheck } from 'lucide-react'


import WishlistButton from '../../components/product/WishlistButton'
import { publicApi, getErrorMessage } from '../../api/client'
import ProductImage from '../../components/product/ProductImage'
import ProductReviews from '../../components/product/ProductReviews'
import { formatPrice } from '../../utils/format'
import AddToCartButton from '../../components/product/AddToCartButton'


export default function ProductDetailsPage() {
  const { id } = useParams()
  const [result, setResult] = useState(null)
  const [revision, setRevision] = useState(0)

  const loading = result?.id !== id
  const product = loading ? null : result?.product
  const stock = loading ? null : result?.stock

  useEffect(() => {
    const controller = new AbortController()

    Promise.allSettled([
      publicApi.get(`/products/${id}`, {
        signal: controller.signal
      }),

      publicApi.get(`/inventory/product/${id}/availability`, {
        params: { quantity: 1 },
        signal: controller.signal
      })
    ]).then(([productResponse, stockResponse]) => {
      if (controller.signal.aborted) return

      setResult({
        id,

        product: productResponse.status === 'fulfilled'
          ? productResponse.value.data
          : null,

        stock: stockResponse.status === 'fulfilled'
          ? stockResponse.value.data
          : null,

        error: productResponse.status === 'rejected'
          ? getErrorMessage(productResponse.reason)
          : ''
      })
    })

    return () => controller.abort()
  }, [id, revision])

  if (loading) {
    return <div className="empty-state">Loading product...</div>
  }

  if (!product) {
    return (
      <main className="storefront">
        <p className="error-message">{result.error}</p>
        <Link to="/">Back to products</Link>
      </main>
    )
  }

  return (
    <main className="storefront detail-page">

      <Link to="/" className="text-link back-link">
        <ArrowLeft size={19} />
        Back to products
      </Link>

      <div className="detail-grid">

        <ProductImage key={product.id} product={product} />

        <section className="detail-content">

          <span className="product-category">
            {product.categoryName}
          </span>

          <h1>{product.name}</h1>

          <p className="muted">{product.brand}</p>

          <div className="product-rating">
            <Star fill="#f59e0b" color="#f59e0b" size={18} />

            {product.reviewCount > 0
              ? `${Number(product.averageRating).toFixed(1)} (${product.reviewCount} reviews)`
              : 'No reviews yet'}
          </div>

          <h2 className="detail-price">
            {formatPrice(product.price)}
          </h2>

          <p className="detail-description">
            {product.description}
          </p>

          <div className={
            stock?.available ? 'stock in-stock' : 'stock'
          }>
            <PackageCheck size={21} />

            {stock
              ? stock.available
                ? `In stock · ${stock.availableQuantity} available`
                : 'Out of stock'
              : 'Stock information unavailable'}
          </div>

          <p className="muted">SKU: {product.sku}</p>
          <div className="product-purchase-actions">

  <AddToCartButton
    product={product}
    disabled={stock?.available === false}
  />

  <WishlistButton product={product} />

</div>
        </section>

            </div>

      <ProductReviews
  key={product.id}
  product={product}
  onChanged={() => setRevision(value => value + 1)}
/>

    </main>
  )
}