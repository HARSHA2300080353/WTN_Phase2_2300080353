import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'

import {
  ArrowLeft,
  RefreshCw,
  Truck,
  PackageCheck,
  MapPin,
  History,
  CheckCircle2,
  CalendarDays
} from 'lucide-react'

import { toast } from 'sonner'

import { authApi, getErrorMessage } from '../../api/client'

import { formatDate } from './adminOrderFormat'
import { StatusBadge } from './AdminOrdersPage'

import './AdminManagement.css'
import './AdminOrders.css'
import './AdminShipments.css'

const STAGES = [
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED'
]

const NEXT_STATUS = {
  CONFIRMED: 'PROCESSING',
  PROCESSING: 'SHIPPED',
  SHIPPED: 'OUT_FOR_DELIVERY',
  OUT_FOR_DELIVERY: 'DELIVERED'
}

export default function AdminShipmentDetailsPage() {
  const { id } = useParams()

  const [shipment, setShipment] = useState(null)
  const [history, setHistory] = useState([])

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')
  const [refreshKey, setRefreshKey] = useState(0)

  const [location, setLocation] = useState('')
  const [description, setDescription] = useState('')

  const requestKey = JSON.stringify([id, refreshKey])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {
    const controller = new AbortController()


    async function loadDetails() {
      try {

        const [shipmentResponse, historyResponse] =
          await Promise.all([

            authApi.get(
              `/delivery/admin/orders/${id}`,
              { signal: controller.signal }
            ),

            authApi.get(
              `/delivery/admin/orders/${id}/history`,
              { signal: controller.signal }
            )

          ])

        if (!controller.signal.aborted) {
          setShipment(shipmentResponse.data)
          setHistory(historyResponse.data || [])

          setLocation(
            shipmentResponse.data.currentLocation || ''
          )
        }

      } catch (err) {

        if (!controller.signal.aborted) {
          setError(getErrorMessage(err))
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }

      }
    }

    loadDetails()

    return () => controller.abort()

  }, [id, refreshKey])

  const nextStatus = NEXT_STATUS[shipment?.status]

  const currentStage = STAGES.indexOf(
    shipment?.status
  )

  const pending =
    shipment?.synchronizationPending ||
    Boolean(shipment?.pendingStatus)

  async function updateStatus(event) {
    event.preventDefault()

    if (!nextStatus || pending || saving) return

    if (!location.trim()) {
      toast.error('Current location is required.')
      return
    }

    if (
      nextStatus === 'DELIVERED' &&
      !window.confirm(
        'Confirm that the order has been delivered to the customer?'
      )
    ) {
      return
    }

    setSaving(true)

    try {

      const response = await authApi.patch(
        `/delivery/admin/orders/${id}/status`,
        {
          status: nextStatus,
          location: location.trim(),
          description: description.trim()
        }
      )

      setShipment(response.data)

      if (
        response.data.status === nextStatus &&
        !response.data.synchronizationPending
      ) {

        toast.success(
          `Shipment updated to ${nextStatus.replaceAll('_', ' ')}`
        )

        setDescription('')

      } else {

        toast.warning(
          'Shipment synchronization requires attention.'
        )

      }

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setRefreshKey(value => value + 1)
      setSaving(false)

    }
  }

  async function retrySynchronization() {
    if (!pending || saving) return

    setSaving(true)

    try {

      const response = await authApi.post(
        `/delivery/admin/orders/${id}/retry-sync`
      )

      setShipment(response.data)

      if (
        !response.data.synchronizationPending &&
        !response.data.pendingStatus
      ) {

        toast.success(
          'Shipment synchronized successfully.'
        )

      } else {

        toast.warning(
          'Synchronization is still pending.'
        )

      }

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setRefreshKey(value => value + 1)
      setSaving(false)

    }
  }

  return (
    <div className="sv-management-page">

      <Link
        to="/admin/shipments"
        className="sv-order-back"
      >
        <ArrowLeft size={17} />
        Back to shipments
      </Link>

      <div className="sv-management-heading">

        <div>
          <h1>Shipment details</h1>
          <p>
            Order #{id}
            {shipment && ` · ${shipment.orderNumber}`}
          </p>
        </div>

        <button
          className="sv-management-secondary"
          disabled={saving || loading}
          onClick={() => setRefreshKey(value => value + 1)}
        >
          <RefreshCw size={17} />
          Refresh
        </button>

      </div>

      {error && (

        <div className="sv-management-error">
          {error}
        </div>

      )}

      {loading ? (

        <div className="sv-management-empty">
          Loading shipment details...
        </div>

      ) : !error && shipment && (

        <>

          <section className="sv-management-panel">

            <h3>
              <Truck size={20} />
              Delivery progress
            </h3>

            <div className="sv-shipment-progress">

              {STAGES.map((stage, index) => (

                <div
                  key={stage}
                  className={`sv-shipment-stage ${
                    index <= currentStage ? 'completed' : ''
                  } ${
                    index === currentStage ? 'current' : ''
                  }`}
                >

                  <span className="sv-shipment-stage-icon">

                    {index <= currentStage ? (
                      <CheckCircle2 size={24} />
                    ) : (
                      index + 1
                    )}

                  </span>

                  <strong>
                    {stage.replaceAll('_', ' ')}
                  </strong>

                  <small>

                    {index === currentStage
                      ? 'Current status'
                      : index < currentStage
                        ? 'Completed'
                        : 'Pending'}

                  </small>

                </div>

              ))}

            </div>

          </section>

          <div className="sv-order-two-columns">

            <section className="sv-management-panel">

              <h3>
                <Truck size={20} />
                Shipment information
              </h3>

              <div className="sv-order-information">

                <span>Shipment ID</span>
                <strong>#{shipment.id}</strong>

                <span>Order ID</span>

                <Link
                  className="sv-payment-link"
                  to={`/admin/orders/${shipment.orderId}`}
                >
                  View Order #{shipment.orderId}
                </Link>

                <span>Tracking number</span>
                <strong>{shipment.trackingNumber}</strong>

                <span>Courier partner</span>
                <strong>{shipment.courierName}</strong>

                <span>Shipment status</span>

                <StatusBadge status={shipment.status} />

              </div>

            </section>

            <section className="sv-management-panel">

              <h3>
                <CalendarDays size={20} />
                Delivery information
              </h3>

              <div className="sv-order-information">

                <span>Estimated delivery date</span>

                <strong>
                  {shipment.estimatedDeliveryDate || '—'}
                </strong>

                <span>Current location</span>
                <strong>{shipment.currentLocation}</strong>

                <span>Shipment created at</span>
                <strong>
                  {formatDate(shipment.createdAt)}
                </strong>

                <span>Shipped at</span>
                <strong>
                  {formatDate(shipment.shippedAt)}
                </strong>

                <span>Delivered at</span>
                <strong>
                  {formatDate(shipment.deliveredAt)}
                </strong>

              </div>

            </section>

          </div>

          <section className="sv-management-panel">

            <h3>
              <PackageCheck size={20} />
              Manage shipment status
            </h3>

            {pending ? (

              <div className="sv-shipment-warning">

                <strong>Synchronization required</strong>

                <p>
                  Pending status: {shipment.pendingStatus}
                </p>

                <p>
                  Complete the pending synchronization before
                  making another status update.
                </p>

                <button
                  className="sv-management-primary"
                  disabled={saving}
                  onClick={retrySynchronization}
                >
                  <RefreshCw size={17} />

                  {saving
                    ? 'Synchronizing...'
                    : 'Retry synchronization'}
                </button>

              </div>

            ) : shipment.status === 'DELIVERED' ? (

              <div className="sv-shipment-success">

                <CheckCircle2 size={25} />

                <div>
                  <strong>Shipment successfully delivered</strong>

                  <p>
                    The delivery process has been completed.
                  </p>
                </div>

              </div>

            ) : nextStatus && (

              <form
                className="sv-shipment-form"
                onSubmit={updateStatus}
              >

                <label>
                  Next shipment status

                  <input
                    value={nextStatus.replaceAll('_', ' ')}
                    readOnly
                  />

                </label>

                <label>
                  Current location

                  <input
                    value={location}
                    onChange={event =>
                      setLocation(event.target.value)
                    }
                    placeholder="Enter current shipment location"
                    required
                  />

                </label>

                <label>
                  Description

                  <textarea
                    rows={4}
                    value={description}
                    onChange={event =>
                      setDescription(event.target.value)
                    }
                    maxLength={1000}
                    placeholder="Enter delivery progress description"
                  />

                </label>

                <div className="sv-shipment-form-actions">

                  <button
                    type="submit"
                    className="sv-management-primary"
                    disabled={saving}
                  >
                    <Truck size={18} />

                    {saving
                      ? 'Updating...'
                      : `Mark as ${nextStatus.replaceAll('_', ' ')}`}
                  </button>

                </div>

              </form>

            )}

          </section>

          <section className="sv-management-panel">

            <h3>
              <History size={20} />
              Tracking history
            </h3>

            {history.length === 0 ? (

              <div className="sv-management-empty">
                No tracking history available.
              </div>

            ) : (

              <div className="sv-order-history">

                {[...history].reverse().map(entry => (

                  <div
                    className="sv-order-history-item"
                    key={entry.id}
                  >

                    <StatusBadge status={entry.status} />

                    <p>{entry.description}</p>

                    <div className="sv-shipment-location">
                      <MapPin size={14} />
                      {entry.location}
                    </div>

                    <small>
                      {formatDate(entry.createdAt)}
                    </small>

                  </div>

                ))}

              </div>

            )}

          </section>

        </>

      )}

    </div>
  )
}
