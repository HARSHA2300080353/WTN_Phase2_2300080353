import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'

import {
  ArrowRight,
  Laptop,
  Shirt,
  House,
  ShoppingBag,
  ChevronLeft,
  ChevronRight,
  PackageSearch
} from 'lucide-react'

import { publicApi, getErrorMessage } from '../../api/client'
import ProductCard from '../../components/product/ProductCard'

function CategoryIcon({ name }) {
  if (name === 'Electronics') return <Laptop size={30} />
  if (name === 'Fashion') return <Shirt size={30} />
  if (name === 'Home Appliances') return <House size={30} />

  return <ShoppingBag size={30} />
}

export default function HomePage() {

  const [searchParams, setSearchParams] = useSearchParams()
  const [categories, setCategories] = useState([])
  const [categoryError, setCategoryError] = useState('')
  const [result, setResult] = useState(null)
  const [retry, setRetry] = useState(0)
  const [filterError, setFilterError] = useState('')

  const query = searchParams.toString()
  const requestKey = `${query}:${retry}`

  const loading = result?.key !== requestKey
  const data = loading ? null : result?.data
  const error = loading ? '' : result?.error

  const categoryId = searchParams.get('categoryId') || ''
  const keyword = searchParams.get('keyword') || ''
  const brand = searchParams.get('brand') || ''
  const minPrice = searchParams.get('minPrice') || ''
  const maxPrice = searchParams.get('maxPrice') || ''
  const sorting = searchParams.get('sorting') || 'id-asc'

  const hasFilters = Boolean(
    keyword ||
    categoryId ||
    brand ||
    minPrice ||
    maxPrice
  )

  const showHero = !hasFilters

  useEffect(() => {

    const controller = new AbortController()

    publicApi.get('/categories', {
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setCategories(response.data)
        }
      })
      .catch(err => {
        if (!controller.signal.aborted) {
          setCategoryError(getErrorMessage(err))
        }
      })

    return () => controller.abort()

  }, [])

  useEffect(() => {

    const controller = new AbortController()
    const values = new URLSearchParams(query)

    const [sortBy, direction] =
      (values.get('sorting') || 'id-asc').split('-')

    const params = {
      page: Number(values.get('page') || 0),
      size: 12,
      sortBy,
      direction
    }

    for (const field of [
      'keyword',
      'categoryId',
      'brand',
      'minPrice',
      'maxPrice'
    ]) {
      const value = values.get(field)

      if (value) {
        params[field] = value
      }
    }

    publicApi.get('/products', {
      params,
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setResult({
            key: requestKey,
            data: response.data,
            error: ''
          })
        }
      })
      .catch(err => {
        if (!controller.signal.aborted) {
          setResult({
            key: requestKey,
            data: null,
            error: getErrorMessage(err)
          })
        }
      })

    return () => controller.abort()

  }, [query, requestKey])

  function applyAdvancedFilters(event) {

    event.preventDefault()
    setFilterError('')

    const formData = new FormData(event.currentTarget)

    const selectedBrand = String(
      formData.get('brand') || ''
    ).trim()

    const minimum = String(
      formData.get('minPrice') || ''
    )

    const maximum = String(
      formData.get('maxPrice') || ''
    )

    if (
      minimum !== '' &&
      maximum !== '' &&
      Number(minimum) > Number(maximum)
    ) {
      setFilterError(
        'Maximum price must be greater than or equal to minimum price.'
      )
      return
    }

    const next = new URLSearchParams(searchParams)

    const fields = {
      brand: selectedBrand,
      minPrice: minimum,
      maxPrice: maximum
    }

    Object.entries(fields).forEach(([key, value]) => {

      if (value !== '') {
        next.set(key, value)
      } else {
        next.delete(key)
      }

    })

    next.delete('page')

    setSearchParams(next)
  }

  function updateQuery(field, value) {

    setFilterError('')

    const next = new URLSearchParams(searchParams)

    if (value !== '') {
      next.set(field, value)
    } else {
      next.delete(field)
    }

    if (field !== 'page') {
      next.delete('page')
    }

    setSearchParams(next)
  }

  function clearFilters() {
    setFilterError('')
    setSearchParams({})
  }

  return (
    <main className="storefront">

      {showHero && (
        <section className="hero">

          <div className="hero-content">

            <p className="hero-eyebrow">
              Discover the collection
            </p>

            <h1>
              Upgrade your
              <br />
              everyday.
            </h1>

            <p className="hero-description">
              Explore technology, fashion and essentials
              that fit your lifestyle.
            </p>

            <Link
              to="/?categoryId=1"
              className="button button-primary"
            >
              Explore electronics
              <ArrowRight size={19} />
            </Link>

          </div>

          <div className="hero-image">

            <img
              src="/images/hero.png"
              alt="A lifestyle collection of electronics"
              fetchPriority="high"
            />

          </div>

        </section>
      )}

      <section className="category-section">

        <div className="section-heading">

          <h2>Shop by category</h2>

          <Link
            to="/"
            className="text-link"
            onClick={() => setFilterError('')}
          >
            View all <ArrowRight size={16} />
          </Link>

        </div>

        {categoryError && (
          <p className="error-message">
            {categoryError}
          </p>
        )}

        <div className="category-grid">

          {categories.map(category => (

            <button
              key={category.id}
              type="button"
              aria-pressed={
                categoryId === String(category.id)
              }

              className={
                `category-card ${
                  categoryId === String(category.id)
                    ? 'category-active'
                    : ''
                }`
              }

              onClick={() =>
                updateQuery(
                  'categoryId',
                  String(category.id)
                )
              }
            >

              <span className="category-icon">

                <CategoryIcon name={category.name} />

              </span>

              <span className="category-text">

                <strong>{category.name}</strong>

                <span>{category.description}</span>

              </span>

              <ArrowRight size={18} />

            </button>

          ))}

        </div>

      </section>

      <section className="products-section" id="products">

        <div className="section-heading product-toolbar">

          <div>

            <h2>
              {keyword
                ? `Results for "${keyword}"`
                : categoryId
                  ? categories.find(
                      category =>
                        String(category.id) === categoryId
                    )?.name || 'Products'
                  : 'Explore our products'}
            </h2>

            {data && (
              <p className="muted">
                {data.totalElements} products found
              </p>
            )}

          </div>

          <div className="sort-control">

            <select
              value={sorting}
              aria-label="Sort products"
              onChange={event =>
                updateQuery(
                  'sorting',
                  event.target.value
                )
              }
            >

              <option value="id-asc">
                Default sorting
              </option>

              <option value="price-asc">
                Price: Low to High
              </option>

              <option value="price-desc">
                Price: High to Low
              </option>

            </select>

          </div>

        </div>

        <form
          key={query}
          className="advanced-filters"
          onSubmit={applyAdvancedFilters}
        >

          <div className="advanced-filter-field">

            <label htmlFor="filterBrand">
              Brand
            </label>

            <input
              id="filterBrand"
              name="brand"
              placeholder="Samsung, Dell..."
              defaultValue={brand}
            />

          </div>

          <div className="advanced-filter-field">

            <label htmlFor="filterMinPrice">
              Minimum price (₹)
            </label>

            <input
              id="filterMinPrice"
              name="minPrice"
              type="number"
              min="0"
              step="0.01"
              placeholder="0"
              defaultValue={minPrice}
            />

          </div>

          <div className="advanced-filter-field">

            <label htmlFor="filterMaxPrice">
              Maximum price (₹)
            </label>

            <input
              id="filterMaxPrice"
              name="maxPrice"
              type="number"
              min="0"
              step="0.01"
              placeholder="Enter amount"
              defaultValue={maxPrice}
            />

          </div>

          <button
            type="submit"
            className="button button-primary"
          >
            Apply filters
          </button>

        </form>

        {filterError && (
          <div
            className="error-message filter-error"
            role="alert"
          >
            {filterError}
          </div>
        )}

        {hasFilters && (

          <button
            type="button"
            className="button button-outline clear-button"
            onClick={clearFilters}
          >
            Clear filters
          </button>

        )}

        {loading && (

          <div className="product-grid">

            {Array.from({ length: 4 }, (_, index) => (

              <div
                className="skeleton-card"
                key={index}
              >

                <div className="skeleton skeleton-image" />

                <div className="skeleton skeleton-line" />

                <div className="skeleton skeleton-line short" />

              </div>

            ))}

          </div>

        )}

        {error && (

          <div className="error-message" role="alert">

            <p>{error}</p>

            <button
              type="button"
              className="button button-outline"
              onClick={() =>
                setRetry(value => value + 1)
              }
            >
              Try again
            </button>

          </div>

        )}

        {data?.content.length === 0 && (

          <div className="empty-state">

            <PackageSearch size={44} />

            <h3>No products found</h3>

            <p>Try a different search or category.</p>

          </div>

        )}

        <div className="product-grid">

          {data?.content.map(product => (

            <ProductCard
              key={product.id}
              product={product}
            />

          ))}

        </div>

        {data && data.totalPages > 1 && (

          <div className="pagination">

            <button
              type="button"
              disabled={data.first}
              onClick={() =>
                updateQuery(
                  'page',
                  String(data.page - 1)
                )
              }
            >

              <ChevronLeft size={18} />

              Previous

            </button>

            <span>
              Page {data.page + 1} of {data.totalPages}
            </span>

            <button
              type="button"
              disabled={data.last}
              onClick={() =>
                updateQuery(
                  'page',
                  String(data.page + 1)
                )
              }
            >

              Next

              <ChevronRight size={18} />

            </button>

          </div>

        )}

      </section>

    </main>
  )
}