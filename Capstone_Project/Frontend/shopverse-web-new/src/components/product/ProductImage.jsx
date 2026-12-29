import { useState } from 'react'
import { Package } from 'lucide-react'
import { getProductImage } from '../../utils/productImages'

export default function ProductImage({ product }) {
  const imageSource = getProductImage(product)
  const [failedSource, setFailedSource] = useState(null)

  return (
    <div className="product-media">
      {imageSource && failedSource !== imageSource ? (
        <img
          src={imageSource}
          alt={product.name}
          loading="lazy"
          onError={() => setFailedSource(imageSource)}
        />
      ) : (
        <div className="image-placeholder">
          <Package size={48} strokeWidth={1.2} />
          <span>Image unavailable</span>
        </div>
      )}
    </div>
  )
}