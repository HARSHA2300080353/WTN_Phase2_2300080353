import { useEffect, useState } from 'react'

import {
  Warehouse,
  Plus,
  Minus,
  SlidersHorizontal,
  AlertTriangle,
  PackageX,
  Package,
  Boxes,
  LockKeyhole,
  PackageCheck,
  RefreshCw,
  History,
  X,
  ChevronLeft,
  ChevronRight
} from 'lucide-react'

import { toast } from 'sonner'

import {
  getAdminInventory,
  getLowStockProducts,
  getOutOfStockProducts,
  getStockTransactions,
  getAdminProduct,
  getAdminProducts,
  createInventory,
  addStock,
  removeStock,
  adjustStock,
  updateStockThreshold
} from '../../api/adminApi'

import { getErrorMessage } from '../../api/client'

import './AdminManagement.css'

const stockLoaders = {
  all: getAdminInventory,
  low: getLowStockProducts,
  out: getOutOfStockProducts
}

const actionLabels = {
  create: 'Create inventory',
  add: 'Add stock',
  remove: 'Remove stock',
  adjust: 'Adjust stock',
  threshold: 'Update low-stock threshold'
}

const emptyForm = {
  productId: '',
  quantity: '',
  threshold: '5',
  description: ''
}

function stockStatus(item) {

  if (!item.inStock) {

    return {
      label: 'Out of stock',
      color: 'out'
    }
  }

  if (item.lowStock) {

    return {
      label: 'Low stock',
      color: 'low'
    }
  }

  return {
    label: 'In stock',
    color: 'in'
  }
}

function formatDate(value) {

  if (!value) return '—'

  const date = new Date(value)

  return Number.isNaN(date.getTime())
    ? '—'
    : date.toLocaleString('en-IN')
}

function Pagination({
  page,
  totalPages,
  onChange,
  disabled
}) {

  return (

    <div className="sv-inventory-pagination">

      <button
        className="sv-management-secondary"
        disabled={disabled || page === 0}
        onClick={() => onChange(page - 1)}
      >

        <ChevronLeft size={16} />

        Previous

      </button>

      <span>

        Page {page + 1} of {Math.max(totalPages, 1)}

      </span>

      <button
        className="sv-management-secondary"
        disabled={
          disabled ||
          page + 1 >= totalPages
        }
        onClick={() => onChange(page + 1)}
      >

        Next

        <ChevronRight size={16} />

      </button>

    </div>
  )
}

export default function AdminInventoryPage() {

  const [filter, setFilter] = useState('all')

  const [page, setPage] = useState(0)

  const [inventory, setInventory] = useState([])

  const [productNames, setProductNames] = useState({})

  const [totalPages, setTotalPages] = useState(0)

  const [totalElements, setTotalElements] = useState(0)

  const [counts, setCounts] = useState({})
  const [overview, setOverview] = useState({
  products: null,
  totalStock: null,
  reservedStock: null,
  availableStock: null
})

const [overviewLoading, setOverviewLoading] = useState(true)

const [overviewError, setOverviewError] = useState('')

  const [loading, setLoading] = useState(true)

  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')

  const [formError, setFormError] = useState('')

  const [action, setAction] = useState(null)

  const [form, setForm] = useState(emptyForm)

  const [revision, setRevision] = useState(0)

  const [showHistory, setShowHistory] = useState(false)

  const [historyProduct, setHistoryProduct] = useState(null)

  const [historyPage, setHistoryPage] = useState(0)

  const [historyPages, setHistoryPages] = useState(0)

  const [transactions, setTransactions] = useState([])

  const [historyLoading, setHistoryLoading] = useState(false)

  const [historyError, setHistoryError] = useState('')
// Load complete inventory statistics

useEffect(() => {

  let active = true

  async function getStockTotals() {

    let totalStock = 0

    let reservedStock = 0

    let availableStock = 0

    let currentPage = 0

    let numberOfPages

    do {

      const data = await getAdminInventory({
        page: currentPage,
        size: 100
      })

      if (
        !Array.isArray(data.content) ||
        !Number.isInteger(data.totalPages)
      ) {

        throw new Error('Invalid inventory response')
      }

      data.content.forEach(item => {

        totalStock += Number(item.totalQuantity)

        reservedStock += Number(item.reservedQuantity)

        availableStock += Number(item.availableQuantity)

      })

      numberOfPages = data.totalPages

      currentPage += 1

    } while (currentPage < numberOfPages)

    return {
      totalStock,
      reservedStock,
      availableStock
    }
  }

  async function loadOverview() {

    setOverviewLoading(true)

    setOverviewError('')

    const [productResult, stockResult] =
      await Promise.allSettled([

        getAdminProducts({
          page: 0,
          size: 1
        }),

        getStockTotals()

      ])

    if (!active) return

    const productCount =
      productResult.status === 'fulfilled'
        ? productResult.value.totalElements ?? null
        : null

    const stockTotals =
      stockResult.status === 'fulfilled'
        ? stockResult.value
        : {
            totalStock: null,
            reservedStock: null,
            availableStock: null
          }

    setOverview({
      products: productCount,
      ...stockTotals
    })

    if (
      productResult.status === 'rejected' ||
      stockResult.status === 'rejected'
    ) {

      setOverviewError(
        'Some inventory statistics could not be loaded.'
      )
    }

    setOverviewLoading(false)
  }

  loadOverview()

  return () => {
    active = false
  }

}, [revision])

  // Load inventory dashboard counts

  useEffect(() => {

    let active = true

    async function loadCounts() {

      const keys = ['all', 'low', 'out']

      const results = await Promise.allSettled(

        keys.map(key =>
          stockLoaders[key]({
            page: 0,
            size: 1
          })
        )

      )

      if (!active) return

      const next = {}

      results.forEach((result, index) => {

        next[keys[index]] =
          result.status === 'fulfilled'
            ? result.value.totalElements
            : null
      })

      setCounts(next)
    }

    loadCounts()

    return () => {
      active = false
    }

  }, [revision])

  // Load inventory records and product names

  useEffect(() => {

    let active = true

    async function loadInventory() {

      setLoading(true)
      setError('')

      try {

        const data = await stockLoaders[filter]({
          page,
          size: 10
        })

        if (!active) return

        if (!Array.isArray(data.content)) {

          throw new Error('Invalid inventory response')
        }

        const pages = data.totalPages || 0

        if (page > 0 && page >= pages) {

          setPage(Math.max(0, pages - 1))

          return
        }

        setInventory(data.content)

        setTotalPages(pages)

        setTotalElements(data.totalElements || 0)

        const ids = [
          ...new Set(
            data.content.map(item => item.productId)
          )
        ]

        const products = await Promise.allSettled(

          ids.map(id => getAdminProduct(id))

        )

        if (!active) return

        const names = {}

        products.forEach((result, index) => {

          if (result.status === 'fulfilled') {

            names[ids[index]] =
              result.value.name
          }
        })

        setProductNames(names)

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

    loadInventory()

    return () => {
      active = false
    }

  }, [filter, page, revision])

  // Load stock transaction history

  useEffect(() => {

    if (!showHistory) return

    let active = true

    async function loadHistory() {

      setHistoryLoading(true)
      setHistoryError('')

      try {

        const params = {
          page: historyPage,
          size: 10
        }

        if (historyProduct !== null) {

          params.productId = historyProduct
        }

        const data = await getStockTransactions(params)

        if (!active) return

        if (!Array.isArray(data.content)) {

          throw new Error('Invalid transaction response')
        }

        setTransactions(data.content)

        setHistoryPages(data.totalPages || 0)

      } catch (err) {

        if (active) {

          setHistoryError(getErrorMessage(err))
        }

      } finally {

        if (active) {

          setHistoryLoading(false)
        }
      }
    }

    loadHistory()

    return () => {
      active = false
    }

  }, [
    showHistory,
    historyProduct,
    historyPage,
    revision
  ])

  function refresh() {

    setRevision(value => value + 1)
  }

  function changeFilter(value) {

    setPage(0)

    setFilter(value)
  }

  function openAction(mode, item = null) {

    setAction({
      mode,
      item
    })

    setForm({
      productId: item
        ? String(item.productId)
        : '',

      quantity:
        mode === 'adjust'
          ? String(item.totalQuantity)
          : '',

      threshold: item
        ? String(item.lowStockThreshold)
        : '5',

      description: ''
    })

    setFormError('')
  }

  function closeAction() {

    if (saving) return

    setAction(null)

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

  function validInteger(value, minimum = 0) {

    return (
      value !== '' &&
      Number.isInteger(Number(value)) &&
      Number(value) >= minimum &&
      Number(value) <= 1000000
    )
  }

  async function handleSubmit(event) {

    event.preventDefault()

    if (!action || saving) return

    setFormError('')

    const { mode, item } = action

    const productId = Number(form.productId)

    const quantity = Number(form.quantity)

    const threshold = Number(form.threshold)

    const description = form.description.trim()

    if (
      !Number.isSafeInteger(productId) ||
      productId <= 0
    ) {

      setFormError('Enter a valid product ID.')

      return
    }

    if (
      ['create', 'adjust', 'add', 'remove'].includes(mode) &&
      !validInteger(
        form.quantity,
        ['add', 'remove'].includes(mode) ? 1 : 0
      )
    ) {

      setFormError('Enter a valid whole-number quantity.')

      return
    }

    if (
      ['create', 'threshold'].includes(mode) &&
      !validInteger(form.threshold)
    ) {

      setFormError(
        'Threshold must be between 0 and 1,000,000.'
      )

      return
    }

    if (
      mode === 'add' &&
      item.totalQuantity + quantity > 1000000
    ) {

      setFormError('Maximum total stock is 1,000,000.')

      return
    }

    if (
      mode === 'remove' &&
      quantity > item.availableQuantity
    ) {

      setFormError(
        'Cannot remove more than the available stock.'
      )

      return
    }

    if (
      mode === 'adjust' &&
      quantity < item.reservedQuantity
    ) {

      setFormError(
        'Total stock cannot be less than reserved stock.'
      )

      return
    }

    if (mode === 'adjust' && !description) {

      setFormError('An adjustment reason is required.')

      return
    }

    setSaving(true)

    try {

      switch (mode) {

        case 'create':

          await createInventory({
            productId,
            totalQuantity: quantity,
            lowStockThreshold: threshold
          })

          break

        case 'add':

          await addStock(productId, {
            quantity,
            description
          })

          break

        case 'remove':

          await removeStock(productId, {
            quantity,
            description
          })

          break

        case 'adjust':

          await adjustStock(productId, {
            newQuantity: quantity,
            description
          })

          break

        case 'threshold':

          await updateStockThreshold(productId, {
            lowStockThreshold: threshold
          })

          break

        default:

          throw new Error('Unsupported inventory action')
      }

      toast.success('Inventory updated successfully')

      setAction(null)

      setForm({ ...emptyForm })

      if (mode === 'create') {

        setFilter('all')
        setPage(0)
      }

      refresh()

    } catch (err) {

      setFormError(getErrorMessage(err))

    } finally {

      setSaving(false)
    }
  }

  function openHistory(productId = null) {

    setHistoryProduct(productId)

    setHistoryPage(0)

    setShowHistory(true)
  }

  const summaries = [

    {
      key: 'all',
      label: 'Inventory records',
      icon: Warehouse,
      color: 'blue'
    },

    {
      key: 'low',
      label: 'Low-stock products',
      icon: AlertTriangle,
      color: 'orange'
    },

    {
      key: 'out',
      label: 'Out-of-stock products',
      icon: PackageX,
      color: 'red'
    }
  ]

  return (

    <div className="sv-management-page">

      <div className="sv-management-heading">

        <div>

          <h1>Inventory management</h1>

          <p>
            Monitor stock, reservations and product availability.
          </p>

        </div>

        <button
          className="sv-management-primary"
          onClick={() => openAction('create')}
          disabled={saving}
        >

          <Plus size={19} />

          Create inventory

        </button>

      </div>

      <div className="sv-inventory-summaries">

        {summaries.map(({ key, label, icon: Icon, color }) => (

          <button
            key={key}
            className={`sv-inventory-summary ${
              filter === key ? 'selected' : ''
            }`}
            onClick={() => changeFilter(key)}
            aria-pressed={filter === key}
            disabled={saving}
          >

            <div className={`sv-inventory-summary-icon ${color}`}>

              <Icon size={26} />

            </div>

            <div>

              <p>{label}</p>

              <h2>{counts[key] ?? '—'}</h2>

            </div>

          </button>

        ))}

      </div>

<div className="sv-stock-overview-grid">

  {[

    {
      key: 'products',
      label: 'Total products',
      icon: Package,
      color: 'purple'
    },

    {
      key: 'totalStock',
      label: 'Total stock',
      icon: Boxes,
      color: 'blue'
    },

    {
      key: 'reservedStock',
      label: 'Reserved stock',
      icon: LockKeyhole,
      color: 'orange'
    },

    {
      key: 'availableStock',
      label: 'Available stock',
      icon: PackageCheck,
      color: 'green'
    }

  ].map(({ key, label, icon: Icon, color }) => (

    <article
      key={key}
      className="sv-stock-overview-card"
    >

      <div
        className={`sv-stock-overview-icon ${color}`}
      >

        <Icon size={25} />

      </div>

      <div>

        <p>{label}</p>

        <h2>

          {overviewLoading
            ? '...'
            : overview[key] == null
              ? '—'
              : overview[key].toLocaleString('en-IN')}

        </h2>

      </div>

    </article>

  ))}

</div>

{overviewError && (

  <div className="sv-management-error">

    {overviewError}

  </div>

)}
      {action && (

        <section className="sv-management-panel">

          <div className="sv-management-panel-heading">

            <h2>{actionLabels[action.mode]}</h2>

            <button
              className="sv-management-icon-button"
              onClick={closeAction}
              disabled={saving}
              aria-label="Close form"
            >

              <X size={20} />

            </button>

          </div>

          {action.item && (

            <div className="sv-inventory-current">

              <strong>

                {productNames[action.item.productId] ||
                  `Product #${action.item.productId}`}

              </strong>

              <span>
                Total: {action.item.totalQuantity}
              </span>

              <span>
                Reserved: {action.item.reservedQuantity}
              </span>

              <span>
                Available: {action.item.availableQuantity}
              </span>

            </div>

          )}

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

                  <label htmlFor="inventoryProductId">
                    Product ID
                  </label>

                  <input
                    id="inventoryProductId"
                    name="productId"
                    type="number"
                    min="1"
                    step="1"
                    value={form.productId}
                    onChange={updateField}
                    readOnly={action.mode !== 'create'}
                    required
                  />

                </div>

                {action.mode !== 'threshold' && (

                  <div className="sv-management-field">

                    <label htmlFor="inventoryQuantity">

                      {action.mode === 'create'
                        ? 'Initial stock quantity'
                        : action.mode === 'adjust'
                          ? 'New total quantity'
                          : 'Quantity'}

                    </label>

                    <input
                      id="inventoryQuantity"
                      name="quantity"
                      type="number"
                      min={
                        ['add', 'remove'].includes(action.mode)
                          ? 1
                          : 0
                      }
                      max="1000000"
                      step="1"
                      value={form.quantity}
                      onChange={updateField}
                      required
                    />

                  </div>

                )}

                {['create', 'threshold'].includes(action.mode) && (

                  <div className="sv-management-field">

                    <label htmlFor="stockThreshold">
                      Low-stock threshold
                    </label>

                    <input
                      id="stockThreshold"
                      name="threshold"
                      type="number"
                      min="0"
                      max="1000000"
                      step="1"
                      value={form.threshold}
                      onChange={updateField}
                      required
                    />

                  </div>

                )}

              </div>

              {['add', 'remove', 'adjust'].includes(action.mode) && (

                <div className="sv-management-field">

                  <label htmlFor="stockReason">

                    {action.mode === 'adjust'
                      ? 'Adjustment reason'
                      : 'Description (optional)'}

                  </label>

                  <textarea
                    id="stockReason"
                    name="description"
                    value={form.description}
                    onChange={updateField}
                    maxLength={1000}
                    rows={3}
                    required={action.mode === 'adjust'}
                    placeholder="Enter the reason for this stock change"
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
                disabled={saving}
                onClick={closeAction}
              >

                Cancel

              </button>

              <button
                type="submit"
                className="sv-management-primary"
                disabled={saving}
              >

                {saving
                  ? 'Saving...'
                  : actionLabels[action.mode]}

              </button>

            </div>

          </form>

        </section>

      )}

      <section className="sv-management-panel">

        <div className="sv-management-toolbar">

          <h2 className="sv-inventory-section-title">

            {filter === 'low'
              ? 'Low-stock inventory'
              : filter === 'out'
                ? 'Out-of-stock inventory'
                : 'All inventory'}

          </h2>

          <div className="sv-management-row-actions">

            <button
              className="sv-management-secondary"
              onClick={() => openHistory()}
              disabled={saving}
            >

              <History size={17} />

              Transactions

            </button>

            <button
              className="sv-management-secondary"
              onClick={refresh}
              disabled={loading || saving}
            >

              <RefreshCw size={17} />

              Refresh

            </button>

          </div>

        </div>

        {loading ? (

          <div className="sv-management-empty">
            Loading inventory...
          </div>

        ) : error ? (

          <div className="sv-management-error">

            <p>{error}</p>

            <button
              className="sv-management-secondary"
              onClick={refresh}
            >

              Try again

            </button>

          </div>

        ) : inventory.length === 0 ? (

          <div className="sv-management-empty">

            <Warehouse size={37} />

            <h3>No inventory records found</h3>

          </div>

        ) : (

          <div className="sv-management-table-wrapper">

            <table className="sv-management-table sv-inventory-table">

              <thead>

                <tr>

                  <th>Product</th>

                  <th>Total</th>

                  <th>Reserved</th>

                  <th>Available</th>

                  <th>Threshold</th>

                  <th>Status</th>

                  <th>Actions</th>

                </tr>

              </thead>

              <tbody>

                {inventory.map(item => {

                  const status = stockStatus(item)

                  return (

                    <tr key={item.id}>

                      <td>

                        <strong>

                          {productNames[item.productId] ||
                            `Product #${item.productId}`}

                        </strong>

                        <div className="sv-inventory-product-id">

                          ID: {item.productId}

                        </div>

                      </td>

                      <td>{item.totalQuantity}</td>

                      <td>{item.reservedQuantity}</td>

                      <td><strong>{item.availableQuantity}</strong></td>

                      <td>{item.lowStockThreshold}</td>

                      <td>

                        <span className={`sv-inventory-status ${status.color}`}>

                          {status.label}

                        </span>

                      </td>

                      <td>

                        <div className="sv-inventory-row-actions">

                          <button
                            className="sv-management-edit"
                            disabled={saving}
                            onClick={() => openAction('add', item)}
                          >

                            <Plus size={14} />

                            Add

                          </button>

                          <button
                            className="sv-management-delete"
                            disabled={
                              saving ||
                              item.availableQuantity === 0
                            }
                            onClick={() => openAction('remove', item)}
                          >

                            <Minus size={14} />

                            Remove

                          </button>

                          <button
                            className="sv-management-secondary"
                            disabled={saving}
                            onClick={() => openAction('adjust', item)}
                          >

                            <SlidersHorizontal size={14} />

                            Adjust

                          </button>

                          <button
                            className="sv-management-secondary"
                            disabled={saving}
                            onClick={() => openAction('threshold', item)}
                          >

                            Threshold

                          </button>

                          <button
                            className="sv-management-secondary"
                            onClick={() => openHistory(item.productId)}
                          >

                            <History size={14} />

                            History

                          </button>

                        </div>

                      </td>

                    </tr>

                  )
                })}

              </tbody>

            </table>

          </div>

        )}

        {!loading && !error && (

          <>

            <p className="sv-management-total">

              {totalElements} inventory record(s)

            </p>

            <Pagination
              page={page}
              totalPages={totalPages}
              onChange={setPage}
              disabled={saving}
            />

          </>

        )}

      </section>

      {showHistory && (

        <section className="sv-management-panel">

          <div className="sv-management-panel-heading">

            <div>

              <h2>Stock transaction history</h2>

              <p className="sv-inventory-product-id">

                {historyProduct !== null
                  ? `Product #${historyProduct}`
                  : 'All products'}

              </p>

            </div>

            <div className="sv-management-row-actions">

              <button
                className="sv-management-secondary"
                onClick={() => openHistory()}
              >

                All products

              </button>

              <button
                className="sv-management-icon-button"
                onClick={() => setShowHistory(false)}
                aria-label="Close transaction history"
              >

                <X size={19} />

              </button>

            </div>

          </div>

          {historyLoading ? (

            <div className="sv-management-empty">
              Loading stock transactions...
            </div>

          ) : historyError ? (

            <div className="sv-management-error">
              {historyError}
            </div>

          ) : transactions.length === 0 ? (

            <div className="sv-management-empty">
              No transactions available.
            </div>

          ) : (

            <div className="sv-management-table-wrapper">

              <table className="sv-management-table">

                <thead>

                  <tr>

                    <th>ID</th>

                    <th>Product ID</th>

                    <th>Transaction type</th>

                    <th>Quantity</th>

                    <th>Previous stock</th>

                    <th>New stock</th>

                    <th>Reserved change</th>

                    <th>Reference</th>

                    <th>Description</th>

                    <th>Date</th>

                  </tr>

                </thead>

                <tbody>

                  {transactions.map(transaction => (

                    <tr key={transaction.id}>

                      <td>#{transaction.id}</td>

                      <td>{transaction.productId}</td>

                      <td>

                        {transaction.transactionType
                          ?.replaceAll('_', ' ')}

                      </td>

                      <td>{transaction.quantity}</td>

                      <td>{transaction.previousQuantity}</td>

                      <td>{transaction.newQuantity}</td>

                      <td>

                        {transaction.previousReservedQuantity}

                        {' → '}

                        {transaction.newReservedQuantity}

                      </td>

                      <td>{transaction.referenceId || '—'}</td>

                      <td>{transaction.description || '—'}</td>

                      <td>{formatDate(transaction.createdAt)}</td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

          )}

          {!historyLoading && !historyError && (

            <Pagination
              page={historyPage}
              totalPages={historyPages}
              onChange={setHistoryPage}
              disabled={historyLoading}
            />

          )}

        </section>

      )}

    </div>
  )
}
