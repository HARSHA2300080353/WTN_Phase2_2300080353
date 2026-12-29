import { Link } from 'react-router-dom'
import { ArrowUpRight, Star } from 'lucide-react'
import { motion } from 'framer-motion'

import WishlistButton from './WishlistButton'

import ProductImage from './ProductImage'
import AddToCartButton from './AddToCartButton'
import { formatPrice } from '../../utils/format'

export default function ProductCard({ product }) {
  return (
    <motion.article
      className="product-card"
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Link
        to={`/products/${product.id}`}
        aria-label={`View ${product.name}`}
      >
        <ProductImage
          key={`${product.id}-${product.imageUrl}`}
          product={product}
        />
      </Link>

      <div className="product-body">

        <span className="product-category">
          {product.categoryName}
        </span>

        <Link to={`/products/${product.id}`}>
          <h3>{product.name}</h3>
        </Link>

        <p className="product-brand">
          {product.brand}
        </p>

        <div className="product-rating">
          <Star
            size={15}
            fill="#f59e0b"
            color="#f59e0b"
          />

          <span>
            {product.reviewCount > 0
              ? `${Number(product.averageRating).toFixed(1)} (${product.reviewCount})`
              : 'No reviews yet'}
          </span>
        </div>

        <div className="product-bottom">

          <strong>
            {formatPrice(product.price)}
          </strong>

          <Link
            to={`/products/${product.id}`}
            className="product-link"
            aria-label={`View ${product.name} details`}
          >
            <ArrowUpRight size={20} />
          </Link>

        </div>

        <div className="product-purchase-actions">

  <AddToCartButton product={product} />

  <WishlistButton product={product} />

</div>

      </div>
    </motion.article>
  )
}