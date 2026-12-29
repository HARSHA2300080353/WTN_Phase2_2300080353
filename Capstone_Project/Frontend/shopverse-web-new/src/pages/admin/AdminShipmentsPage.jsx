import { useEffect, useState } from 'react'

import {
  Link,
  useNavigate
} from 'react-router-dom'

import {
  Truck,
  Plus,
  RefreshCw,
  Eye,
  X,
  ChevronLeft,
  ChevronRight
} from 'lucide-react'

import { toast } from 'sonner'

import { authApi, getErrorMessage } from '../../api/client'
import { StatusBadge } from './AdminOrdersPage'

import './AdminManagement.css'
import './AdminOrders.css'
import './AdminShipments.css'

const SHIPMENT_STATUSES = [
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED'
]

function localDate(days = 0) {
  const date = new Date()

  date.setDate(date.getDate() + days)

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

function initialForm() {
  return {
    orderId: '',
    courierName: '',
    estimatedDeliveryDate: localDate(4),
    location: ''
  }
}

export default function AdminShipmentsPage() {
  const navigate = useNavigate()

  const [data, setData] = useState(null)
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)

  const [pendingOnly, setPendingOnly] = useState(false)
  const [refreshKey, setRefreshKey] = useState(0)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [showCreate, setShowCreate] = useState(false)
  const [creating, setCreating] = useState(false)
  const [createError, setCreateError] = useState('')

  const [form, setForm] = useState(initialForm)

  const requestKey = JSON.stringify([page, status, pendingOnly, refreshKey])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {
    const controller = new AbortController()


    const endpoint = pendingOnly
      ? '/delivery/admin/pending'
      : '/delivery/admin'

    authApi.get(endpoint, {
      params: {
        page,
        size: 10,
        ...(!pendingOnly && status && { status })
      },
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setData(response.data)
        }
      })
      .catch(err => {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(err))
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()

  }, [page, status, pendingOnly, refreshKey])

  function updateField(event) {
    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  function openCreate() {
    setForm(initialForm())
    setCreateError('')
    setShowCreate(true)
  }

  async function createShipment(event) {
    event.preventDefault()

    if (creating) return

    setCreating(true)
    setCreateError('')

    try {

      const orderResponse = await authApi.get(
        `/orders/admin/${Number(form.orderId)}`
      )

      const order = orderResponse.data

      if (
        order.status !== 'CONFIRMED' ||
        order.paymentStatus !== 'PAID' ||
        !order.inventoryConfirmed
      ) {
        throw new Error(
          'Shipment creation requires a confirmed, paid order with confirmed inventory.'
        )
      }

      const response = await authApi.post(
        '/delivery/admin/shipments',
        {
          orderId: Number(form.orderId),
          courierName: form.courierName.trim(),
          estimatedDeliveryDate: form.estimatedDeliveryDate,
          location: form.location.trim()
        }
      )

      toast.success('Shipment created successfully.')

      setShowCreate(false)

      navigate(
        `/admin/shipments/${response.data.orderId}`
      )

    } catch (err) {

      setCreateError(getErrorMessage(err))

    } finally {

      setCreating(false)

    }
  }

  const shipments = data?.content || []

  return (
    <div className="sv-management-page">

      <div className="sv-management-heading">

        <div>
          <h1>Shipment management</h1>
          <p>
            Manage deliveries, tracking and shipment progress.
          </p>
        </div>

        <button
          className="sv-management-primary"
          onClick={openCreate}
        >
          <Plus size={18} />
          Create shipment
        </button>

      </div>

      <div className="sv-order-stat">

        <Truck size={30} />

        <div>
          <span>
            {pendingOnly
              ? 'Pending synchronizations'
              : 'Matching shipments'}
          </span>

          <h2>{data?.totalElements ?? '—'}</h2>
        </div>

      </div>

      <section className="sv-management-panel">

        <div className="sv-shipment-toolbar">

          <div className="sv-shipment-tabs">

            <button
              className={
                pendingOnly
                  ? 'sv-management-secondary'
                  : 'sv-management-primary'
              }
              onClick={() => {
                setPendingOnly(false)
                setPage(0)
              }}
            >
              All shipments
            </button>

            <button
              className={
                pendingOnly
                  ? 'sv-management-primary'
                  : 'sv-management-secondary'
              }
              onClick={() => {
                setPendingOnly(true)
                setStatus('')
                setPage(0)
              }}
            >
              Pending synchronization
            </button>

          </div>

          <button
            className="sv-management-secondary"
            disabled={loading}
            onClick={() => setRefreshKey(value => value + 1)}
          >
            <RefreshCw size={17} />
            Refresh
          </button>

        </div>

        {!pendingOnly && (

          <div className="sv-order-filters">

            <label>
              Shipment status

              <select
                value={status}
                onChange={event => {
                  setStatus(event.target.value)
                  setPage(0)
                }}
              >
                <option value="">All statuses</option>

                {SHIPMENT_STATUSES.map(value => (
                  <option key={value} value={value}>
                    {value.replaceAll('_', ' ')}
                  </option>
                ))}

              </select>

            </label>

          </div>

        )}

        {error && (
          <div className="sv-management-error">
            {error}
          </div>
        )}

        {loading ? (

          <div className="sv-management-empty">
            Loading shipments...
          </div>

        ) : error ? null : shipments.length === 0 ? (

          <div className="sv-management-empty">
            No matching shipments found.
          </div>

        ) : (

          <div className="sv-management-table-wrapper">

            <table className="sv-management-table">

              <thead>
                <tr>
                  <th>Shipment</th>
                  <th>Order</th>
                  <th>Tracking number</th>
                  <th>Courier</th>
                  <th>Status</th>
                  <th>Current location</th>
                  <th>Estimated delivery</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>

                {shipments.map(shipment => (

                  <tr key={shipment.id}>

                    <td>
                      <strong>#{shipment.id}</strong>
                    </td>

                    <td>

                      <Link
                        className="sv-payment-link"
                        to={`/admin/orders/${shipment.orderId}`}
                      >
                        #{shipment.orderId}
                      </Link>

                    </td>

                    <td>
                      <div className="sv-tracking-number">
                        {shipment.trackingNumber}
                      </div>
                    </td>

                    <td>{shipment.courierName}</td>

                    <td>

                      <StatusBadge
                        status={shipment.status}
                      />

                      {shipment.synchronizationPending && (
                        <div className="sv-order-number">
                          Pending synchronization
                        </div>
                      )}

                    </td>

                    <td>{shipment.currentLocation}</td>

                    <td>{shipment.estimatedDeliveryDate}</td>

                    <td>

                      <Link
                        className="sv-management-edit"
                        to={`/admin/shipments/${shipment.orderId}`}
                      >
                        <Eye size={15} />
                        View
                      </Link>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>
        )}

        {!loading && !error && (

          <div className="sv-order-pagination">

            <span>
              {data?.totalElements || 0} total shipment(s)
            </span>

            <div>

              <button
                className="sv-management-secondary"
                disabled={page === 0}
                onClick={() => setPage(value => value - 1)}
              >
                <ChevronLeft size={16} />
                Previous
              </button>

              <span>
                Page {page + 1} of {data?.totalPages || 1}
              </span>

              <button
                className="sv-management-secondary"
                disabled={
                  !data || page + 1 >= data.totalPages
                }
                onClick={() => setPage(value => value + 1)}
              >
                Next
                <ChevronRight size={16} />
              </button>

            </div>

          </div>

        )}

      </section>

      {showCreate && (

        <div className="sv-shipment-overlay">

          <section
            className="sv-shipment-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="create-shipment-heading"
          >

            <div className="sv-shipment-modal-header">

              <h2 id="create-shipment-heading">
                Create shipment
              </h2>

              <button
                type="button"
                className="sv-management-secondary"
                aria-label="Close"
                disabled={creating}
                onClick={() => setShowCreate(false)}
              >
                <X size={20} />
              </button>

            </div>

            <form
              className="sv-shipment-form"
              onSubmit={createShipment}
            >

              <label>
                Order ID

                <input
                  type="number"
                  name="orderId"
                  value={form.orderId}
                  onChange={updateField}
                  min="1"
                  step="1"
                  required
                />

              </label>

              <label>
                Courier name

                <input
                  name="courierName"
                  value={form.courierName}
                  onChange={updateField}
                  placeholder="Enter courier partner"
                  required
                />

              </label>

              <label>
                Estimated delivery date

                <input
                  type="date"
                  name="estimatedDeliveryDate"
                  value={form.estimatedDeliveryDate}
                  onChange={updateField}
                  min={localDate()}
                  required
                />

              </label>

              <label>
                Initial location

                <input
                  name="location"
                  value={form.location}
                  onChange={updateField}
                  placeholder="Warehouse or dispatch centre"
                  required
                />

              </label>

              {createError && (

                <div className="sv-management-error">
                  {createError}
                </div>

              )}

              <div className="sv-shipment-form-actions">

                <button
                  type="button"
                  className="sv-management-secondary"
                  disabled={creating}
                  onClick={() => setShowCreate(false)}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="sv-management-primary"
                  disabled={creating}
                >
                  {creating
                    ? 'Creating shipment...'
                    : 'Create shipment'}
                </button>

              </div>

            </form>

          </section>

        </div>

      )}

    </div>
  )
}
