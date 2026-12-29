import { useEffect, useState } from 'react'

import {
  Package,
  Plus,
  Search,
  Pencil,
  RefreshCw,
  X,
  ImageOff,
  Power,
  ChevronLeft,
  ChevronRight
} from 'lucide-react'

import { toast } from 'sonner'

import {
  getAdminProducts,
  getAdminCategories,
  createProduct,
  updateProduct,
  updateProductStatus
} from '../../api/adminApi'

import { getErrorMessage } from '../../api/client'
import { getProductImage } from '../../utils/productImages'

import './AdminManagement.css'

const emptyForm = {
  sku: '',
  name: '',
  description: '',
  brand: '',
  price: '',
  imageUrl: '',
  categoryId: ''
}

function formatMoney(amount) {

  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR'
  }).format(amount)
}

function ProductThumbnail({ product }) {

  const imageSource = getProductImage(product)

  const [failedSource, setFailedSource] = useState(null)

  return (

    <div className="sv-admin-product-image">

      <ImageOff size={22} />

      {imageSource && failedSource !== imageSource && (

        <img
          src={imageSource}
          alt={product.name}
          loading="lazy"
          onError={() => setFailedSource(imageSource)}
        />

      )}

    </div>
  )
}

export default function AdminProductsPage() {

  const [products, setProducts] = useState([])

  const [categories, setCategories] = useState([])

  const [categoryError, setCategoryError] = useState('')

  const [search, setSearch] = useState('')

  const [page, setPage] = useState(0)

  const [totalPages, setTotalPages] = useState(0)

  const [totalElements, setTotalElements] = useState(0)

  const [loading, setLoading] = useState(true)

  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')

  const [formError, setFormError] = useState('')

  const [showForm, setShowForm] = useState(false)

  const [editingId, setEditingId] = useState(null)

  const [form, setForm] = useState(emptyForm)

  const [revision, setRevision] = useState(0)

  useEffect(() => {

    let active = true

    async function loadCategories() {

      setCategoryError('')

      try {

        const data = await getAdminCategories()

        if (!Array.isArray(data)) {
          throw new Error('Invalid category response')
        }

        if (active) {

          setCategories(data)
        }

      } catch (err) {

        if (active) {

          setCategoryError(getErrorMessage(err))
        }
      }
    }

    loadCategories()

    return () => {
      active = false
    }

  }, [revision])

  useEffect(() => {

    let active = true

    async function loadProducts() {

      setLoading(true)
      setError('')

      try {

        const data = await getAdminProducts({
          page,
          size: 10,
          sortBy: 'id',
          direction: 'desc'
        })

        if (!active) return

        if (!Array.isArray(data.content)) {

          throw new Error('Invalid product response')
        }

        const pages = data.totalPages || 0

        if (page > 0 && page >= pages) {

          setPage(Math.max(0, pages - 1))

          return
        }

        setProducts(data.content)

        setTotalElements(data.totalElements || 0)

        setTotalPages(pages)

      } catch (err) {

        if (active) {

          setError(getErrorMessage(err))
        }

      } finally {

        if (active) {

          setLoading(false)
        }
      }
    }

    loadProducts()

    return () => {
      active = false
    }

  }, [page, revision])

  function refreshProducts() {

    setRevision(value => value + 1)
  }

  function openCreateForm() {

    setEditingId(null)

    setForm({ ...emptyForm })

    setFormError('')

    setShowForm(true)
  }

  function openEditForm(product) {

    setEditingId(product.id)

    setForm({
      sku: product.sku || '',
      name: product.name || '',
      description: product.description || '',
      brand: product.brand || '',
      price: String(product.price ?? ''),
      imageUrl: product.imageUrl || '',
      categoryId: String(product.categoryId ?? '')
    })

    setFormError('')

    setShowForm(true)
  }

  function closeForm() {

    if (saving) return

    setShowForm(false)

    setEditingId(null)

    setForm({ ...emptyForm })

    setFormError('')
  }

  function updateField(event) {

    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function handleSubmit(event) {

    event.preventDefault()

    if (saving) return

    setFormError('')

    if (
      !form.sku.trim() ||
      !form.name.trim() ||
      !form.brand.trim()
    ) {

      setFormError('SKU, product name and brand are required.')

      return
    }

    if (
      !/^\d{1,10}(\.\d{1,2})?$/.test(form.price) ||
      Number(form.price) <= 0
    ) {

      setFormError(
        'Enter a positive price with up to two decimal places.'
      )

      return
    }

    if (!form.categoryId) {

      setFormError('Please select a category.')

      return
    }

    const request = {
      sku: form.sku.trim(),
      name: form.name.trim(),
      description: form.description.trim(),
      brand: form.brand.trim(),
      price: Number(form.price),
      imageUrl: form.imageUrl.trim(),
      categoryId: Number(form.categoryId)
    }

    setSaving(true)

    try {

      if (editingId !== null) {

        await updateProduct(editingId, request)

        toast.success('Product updated successfully')

      } else {

        await createProduct(request)

        toast.success('Product created successfully')

        setPage(0)
      }

      setShowForm(false)

      setEditingId(null)

      setForm({ ...emptyForm })

      setSearch('')

      refreshProducts()

    } catch (err) {

      setFormError(getErrorMessage(err))

    } finally {

      setSaving(false)
    }
  }

  async function handleToggleStatus(product) {

    if (saving) return

    const nextStatus = !product.active

    const action = nextStatus
      ? 'Activate'
      : 'Deactivate'

    if (!window.confirm(
      `${action} "${product.name}"?`
    )) {

      return
    }

    setSaving(true)

    try {

      await updateProductStatus(
        product.id,
        nextStatus
      )

      toast.success(
        nextStatus
          ? 'Product activated successfully'
          : 'Product deactivated successfully'
      )

      refreshProducts()

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setSaving(false)
    }
  }

  const keyword = search.trim().toLowerCase()

  const filteredProducts = products.filter(product =>

    [
      product.sku,
      product.name,
      product.brand,
      product.categoryName
    ]
      .join(' ')
      .toLowerCase()
      .includes(keyword)

  )

  return (

    <div className="sv-management-page">

      <div className="sv-management-heading">

        <div>

          <h1>Product management</h1>

          <p>
            Manage your product catalogue, pricing and availability.
          </p>

        </div>

        <button
          className="sv-management-primary"
          onClick={openCreateForm}
          disabled={saving || categories.length === 0}
        >

          <Plus size={19} />

          Add product

        </button>

      </div>

      <div className="sv-management-summary">

        <div className="sv-management-summary-icon">

          <Package size={26} />

        </div>

        <div>

          <p>Total products</p>

          <h2>
            {loading
              ? '...'
              : error
                ? '—'
                : totalElements}
          </h2>

        </div>

      </div>

      {categoryError && (

        <div className="sv-management-error">

          Unable to load categories: {categoryError}

        </div>

      )}

      {showForm && (

        <section className="sv-management-panel">

          <div className="sv-management-panel-heading">

            <h2>
              {editingId !== null
                ? 'Edit product'
                : 'Create new product'}
            </h2>

            <button
              type="button"
              className="sv-management-icon-button"
              onClick={closeForm}
              disabled={saving}
              aria-label="Close form"
            >

              <X size={20} />

            </button>

          </div>

          <form
            className="sv-management-form"
            onSubmit={handleSubmit}
          >

            <fieldset
              className="sv-product-fieldset"
              disabled={saving}
            >

              <div className="sv-product-form-grid">

                <div className="sv-management-field">

                  <label htmlFor="sku">
                    Product SKU
                  </label>

                  <input
                    id="sku"
                    name="sku"
                    value={form.sku}
                    onChange={updateField}
                    maxLength={100}
                    placeholder="SV-PRODUCT-001"
                    required
                  />

                </div>

                <div className="sv-management-field">

                  <label htmlFor="name">
                    Product name
                  </label>

                  <input
                    id="name"
                    name="name"
                    value={form.name}
                    onChange={updateField}
                    placeholder="Enter product name"
                    maxLength={200}
                    required
                  />

                </div>

                <div className="sv-management-field">

                  <label htmlFor="brand">
                    Brand
                  </label>

                  <input
                    id="brand"
                    name="brand"
                    value={form.brand}
                    onChange={updateField}
                    maxLength={100}
                    placeholder="Enter brand"
                    required
                  />

                </div>

                <div className="sv-management-field">

                  <label htmlFor="price">
                    Price (₹)
                  </label>

                  <input
                    id="price"
                    name="price"
                    type="number"
                    min="0.01"
                    max="9999999999.99"
                    step="0.01"
                    value={form.price}
                    onChange={updateField}
                    placeholder="1499.00"
                    required
                  />

                </div>

                <div className="sv-management-field">

                  <label htmlFor="categoryId">
                    Category
                  </label>

                  <select
                    id="categoryId"
                    name="categoryId"
                    value={form.categoryId}
                    onChange={updateField}
                    required
                  >

                    <option value="">
                      Select category
                    </option>

                    {categories.map(category => (

                      <option
                        key={category.id}
                        value={category.id}
                      >

                        {category.name}

                      </option>

                    ))}

                  </select>

                </div>

                <div className="sv-management-field">

                  <label htmlFor="imageUrl">
                    Product image URL
                  </label>

                  <input
                    id="imageUrl"
                    name="imageUrl"
                    value={form.imageUrl}
                    onChange={updateField}
                    maxLength={2000}
                    placeholder="/images/product.png"
                  />

                </div>

              </div>

              <div className="sv-management-field">

                <label htmlFor="description">
                  Product description
                </label>

                <textarea
                  id="description"
                  name="description"
                  rows={4}
                  value={form.description}
                  onChange={updateField}
                  maxLength={3000}
                  placeholder="Describe the product..."
                />

              </div>

              {form.imageUrl.trim() && (

                <div className="sv-product-preview">

                  <span>Image preview</span>

                  <img
                    key={form.imageUrl}
                    src={form.imageUrl}
                    alt="Product preview"
                    onError={event => {
                      event.currentTarget.style.display = 'none'
                    }}
                  />

                </div>

              )}

            </fieldset>

            {formError && (

              <div className="sv-management-error">

                {formError}

              </div>

            )}

            <div className="sv-management-form-actions">

              <button
                type="button"
                className="sv-management-secondary"
                onClick={closeForm}
                disabled={saving}
              >

                Cancel

              </button>

              <button
                type="submit"
                className="sv-management-primary"
                disabled={saving || categories.length === 0}
              >

                {saving
                  ? 'Saving...'
                  : editingId !== null
                    ? 'Save changes'
                    : 'Create product'}

              </button>

            </div>

          </form>

        </section>

      )}

      <section className="sv-management-panel">

        <div className="sv-management-toolbar">

          <div className="sv-management-search">

            <Search size={19} />

            <input
              value={search}
              onChange={event =>
                setSearch(event.target.value)
              }
              placeholder="Search current page..."
              aria-label="Search products on current page"
            />

          </div>

          <button
            className="sv-management-secondary"
            onClick={refreshProducts}
            disabled={loading || saving}
          >

            <RefreshCw size={17} />

            Refresh

          </button>

        </div>

        {loading ? (

          <div className="sv-management-empty">

            Loading products...

          </div>

        ) : error ? (

          <div className="sv-management-error">

            <p>{error}</p>

            <button
              className="sv-management-secondary"
              onClick={refreshProducts}
            >

              Try again

            </button>

          </div>

        ) : filteredProducts.length === 0 ? (

          <div className="sv-management-empty">

            <Package size={38} />

            <h3>No products found</h3>

            <p>
              {keyword
                ? 'Try a different search or page.'
                : 'Add a new product to your catalogue.'}
            </p>

          </div>

        ) : (

          <div className="sv-management-table-wrapper">

            <table className="sv-management-table sv-product-table">

              <thead>

                <tr>

                  <th>Product</th>

                  <th>SKU</th>

                  <th>Category</th>

                  <th>Price</th>

                  <th>Status</th>

                  <th>Actions</th>

                </tr>

              </thead>

              <tbody>

                {filteredProducts.map(product => (

                  <tr key={product.id}>

                    <td>

                      <div className="sv-admin-product-info">

                        <ProductThumbnail
                          key={product.imageUrl || 'no-image'}
                          product={product}
                        />

                        <div>

                          <strong>{product.name}</strong>

                          <small>{product.brand}</small>

                        </div>

                      </div>

                    </td>

                    <td>{product.sku}</td>

                    <td>{product.categoryName}</td>

                    <td>

                      <strong>
                        {formatMoney(product.price)}
                      </strong>

                    </td>

                    <td>

                      <span
                        className={`sv-product-status ${
                          product.active
                            ? 'active'
                            : 'inactive'
                        }`}
                      >

                        {product.active
                          ? 'Active'
                          : 'Inactive'}

                      </span>

                    </td>

                    <td>

                      <div className="sv-management-row-actions">

                        <button
                          className="sv-management-edit"
                          onClick={() =>
                            openEditForm(product)
                          }
                          disabled={
                            saving ||
                            categories.length === 0
                          }
                        >

                          <Pencil size={15} />

                          Edit

                        </button>

                        <button
                          className={
                            product.active
                              ? 'sv-management-delete'
                              : 'sv-management-edit'
                          }
                          onClick={() =>
                            handleToggleStatus(product)
                          }
                          disabled={saving || showForm}
                        >

                          <Power size={15} />

                          {product.active
                            ? 'Deactivate'
                            : 'Activate'}

                        </button>

                      </div>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

        {!loading && !error && (

          <div className="sv-product-pagination">

            <span>

              {totalElements} total product(s)

            </span>

            <div className="sv-product-pagination-buttons">

              <button
                className="sv-management-secondary"
                disabled={page === 0 || saving}
                onClick={() => {
                  setSearch('')
                  setPage(value => value - 1)
                }}
              >

                <ChevronLeft size={17} />

                Previous

              </button>

              <span>

                Page {page + 1} of {Math.max(totalPages, 1)}

              </span>

              <button
                className="sv-management-secondary"
                disabled={
                  page + 1 >= totalPages || saving
                }
                onClick={() => {
                  setSearch('')
                  setPage(value => value + 1)
                }}
              >

                Next

                <ChevronRight size={17} />

              </button>

            </div>

          </div>

        )}

      </section>

    </div>
  )
}



