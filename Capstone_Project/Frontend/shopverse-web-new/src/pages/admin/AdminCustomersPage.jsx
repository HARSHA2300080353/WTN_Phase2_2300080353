import { useEffect, useState } from 'react'

import {
  Users,
  Search,
  RefreshCw,
  Eye,
  ArrowLeft,
  ChevronLeft,
  ChevronRight,
  MapPin,
  Package
} from 'lucide-react'

import { adminCustomerApi } from '../../api/adminCustomers'
import { getErrorMessage } from '../../api/client'

import './AdminCustomers.css'

function formatDate(value) {
  if (!value) return '—'

  return new Date(value).toLocaleString('en-IN')
}

function formatMoney(value) {
  return Number(value || 0).toLocaleString('en-IN', {
    style: 'currency',
    currency: 'INR'
  })
}

function Pagination({ data, onChange }) {
  if (!data || data.totalPages <= 1) return null

  return (
    <div className="ac-pagination">

      <button
        disabled={data.first}
        onClick={() => onChange(data.page - 1)}
      >
        <ChevronLeft size={16} />
        Previous
      </button>

      <span>
        Page {data.page + 1} of {data.totalPages}
      </span>

      <button
        disabled={data.last}
        onClick={() => onChange(data.page + 1)}
      >
        Next
        <ChevronRight size={16} />
      </button>

    </div>
  )
}

function CustomerDetails({ customer, onBack }) {

  const [profile, setProfile] = useState(null)
  const [addresses, setAddresses] = useState([])
  const [orders, setOrders] = useState(null)

  const [orderPage, setOrderPage] = useState(0)

  const [loading, setLoading] = useState(true)
  const [orderLoading, setOrderLoading] = useState(true)

  const [error, setError] = useState('')
  const [orderError, setOrderError] = useState('')

  useEffect(() => {

    const controller = new AbortController()

    Promise.allSettled([

      adminCustomerApi.getProfile(
        customer.id,
        controller.signal
      ),

      adminCustomerApi.getAddresses(
        customer.id,
        controller.signal
      )

    ]).then(results => {

      if (controller.signal.aborted) return

      const [profileResult, addressResult] = results

      const errors = []

      if (profileResult.status === 'fulfilled') {

        setProfile(profileResult.value.data)

      } else if (
        profileResult.reason?.response?.status !== 404
      ) {

        errors.push(
          'Profile: ' + getErrorMessage(profileResult.reason)
        )
      }

      if (addressResult.status === 'fulfilled') {

        setAddresses(addressResult.value.data)

      } else {

        errors.push(
          'Addresses: ' + getErrorMessage(addressResult.reason)
        )
      }

      setError(errors.join(' | '))
      setLoading(false)
    })

    return () => controller.abort()

  }, [customer.id])

  const orderRequestKey = JSON.stringify([customer.id, orderPage])
  const [previousOrderRequestKey, setPreviousOrderRequestKey] = useState(orderRequestKey)

  if (previousOrderRequestKey !== orderRequestKey) {
    setPreviousOrderRequestKey(orderRequestKey)
    setOrderLoading(true)
    setOrderError('')
  }

  useEffect(() => {

    const controller = new AbortController()


    adminCustomerApi.getOrders(
      customer.id,
      {
        page: orderPage,
        size: 10
      },
      controller.signal
    )
      .then(response => {

        if (!controller.signal.aborted) {
          setOrders(response.data)
        }

      })
      .catch(err => {

        if (!controller.signal.aborted) {
          setOrderError(getErrorMessage(err))
        }

      })
      .finally(() => {

        if (!controller.signal.aborted) {
          setOrderLoading(false)
        }

      })

    return () => controller.abort()

  }, [customer.id, orderPage])

  return (
    <div className="ac-page">

      <button className="ac-back" onClick={onBack}>
        <ArrowLeft size={17} />
        Back to customers
      </button>

      <div className="ac-heading">
        <div>
          <h1>Customer details</h1>
          <p>Customer #{customer.id}</p>
        </div>
      </div>

      {error && (
        <div className="ac-error">{error}</div>
      )}

      <div className="ac-detail-grid">

        <section className="ac-panel">

          <h3><Users size={19} /> Account information</h3>

          <dl>
            <dt>Name</dt>
            <dd>{customer.name}</dd>

            <dt>Email</dt>
            <dd>{customer.email}</dd>

            <dt>Role</dt>
            <dd>{customer.role}</dd>

            <dt>Registered on</dt>
            <dd>{formatDate(customer.createdAt)}</dd>
          </dl>

        </section>

        <section className="ac-panel">

          <h3><Users size={19} /> Customer profile</h3>

          {loading ? (
            <p>Loading profile...</p>
          ) : profile ? (
            <dl>
              <dt>Full name</dt>
              <dd>{profile.name}</dd>

              <dt>Email</dt>
              <dd>{profile.email}</dd>

              <dt>Phone number</dt>
              <dd>{profile.phone || 'Not provided'}</dd>

              <dt>Last updated</dt>
              <dd>{formatDate(profile.updatedAt)}</dd>
            </dl>
          ) : (
            <p>Profile unavailable or not created.</p>
          )}

        </section>

      </div>

      <section className="ac-panel">

        <h3>
          <MapPin size={19} />
          Saved delivery addresses
        </h3>

        {loading ? (
          <p>Loading addresses...</p>
        ) : addresses.length === 0 ? (
          <div className="ac-empty">
            No saved addresses available.
          </div>
        ) : (
          <div className="ac-detail-grid">

            {addresses.map(address => (

              <div className="ac-address" key={address.id}>

                <strong>{address.fullName}</strong>

                {address.defaultAddress && (
                  <span className="ac-badge">Default</span>
                )}

                <p>{address.addressLine}</p>

                <p>
                  {address.city}, {address.state}
                  {' - '}{address.postalCode}
                </p>

                <p>{address.country}</p>

                <p>{address.phone}</p>

                <small>{address.addressType}</small>

              </div>

            ))}
          </div>
        )}

      </section>

      <section className="ac-panel">

        <h3>
          <Package size={19} />
          Order history
          {orders && ` (${orders.totalElements})`}
        </h3>

        {orderError ? (

          <div className="ac-error">{orderError}</div>

        ) : orderLoading ? (

          <div className="ac-empty">Loading orders...</div>

        ) : !orders?.content?.length ? (

          <div className="ac-empty">No orders found.</div>

        ) : (

          <>

            <div className="ac-table-wrap">

              <table className="ac-table">

                <thead>
                  <tr>
                    <th>Order</th>
                    <th>Amount</th>
                    <th>Order status</th>
                    <th>Payment</th>
                    <th>Placed on</th>
                  </tr>
                </thead>

                <tbody>

                  {orders.content.map(order => (

                    <tr key={order.id}>

                      <td>
                        <strong>#{order.id}</strong>
                        <small>{order.orderNumber}</small>
                      </td>

                      <td>
                        {formatMoney(order.totalAmount)}
                      </td>

                      <td>
                        <span className="ac-badge">
                          {order.status.replaceAll('_', ' ')}
                        </span>
                      </td>

                      <td>{order.paymentStatus}</td>

                      <td>{formatDate(order.createdAt)}</td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

            <Pagination
              data={orders}
              onChange={setOrderPage}
            />

          </>

        )}

      </section>

    </div>
  )
}

export default function AdminCustomersPage() {

  const [customers, setCustomers] = useState(null)

  const [total, setTotal] = useState(null)

  const [search, setSearch] = useState('')
  const [keyword, setKeyword] = useState('')

  const [page, setPage] = useState(0)

  const [refresh, setRefresh] = useState(0)

  const [selected, setSelected] = useState(null)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const requestKey = JSON.stringify([keyword, page, refresh])
  const [previousRequestKey, setPreviousRequestKey] = useState(requestKey)

  if (previousRequestKey !== requestKey) {
    setPreviousRequestKey(requestKey)
    setLoading(true)
    setError('')
  }

  useEffect(() => {

    const controller = new AbortController()


    adminCustomerApi.getCustomers(
      {
        keyword,
        page,
        size: 10
      },
      controller.signal
    )
      .then(response => {

        if (!controller.signal.aborted) {
          setCustomers(response.data)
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

  }, [keyword, page, refresh])

  useEffect(() => {

    const controller = new AbortController()

    adminCustomerApi.getCustomerCount(controller.signal)

      .then(response => {

        if (!controller.signal.aborted) {
          setTotal(response.data.totalCustomers)
        }

      })

      .catch(() => {

        if (!controller.signal.aborted) {
          setTotal(null)
        }

      })

    return () => controller.abort()

  }, [refresh])

  function handleSearch(event) {

    event.preventDefault()

    setPage(0)
    setKeyword(search.trim())
  }

  if (selected) {

    return (
      <CustomerDetails
        key={selected.id}
        customer={selected}
        onBack={() => setSelected(null)}
      />
    )
  }

  return (

    <div className="ac-page">

      <div className="ac-heading">

        <div>
          <h1>Customer management</h1>
          <p>
            Manage customer records and view order history.
          </p>
        </div>

        <button
          className="ac-button"
          onClick={() => setRefresh(value => value + 1)}
        >
          <RefreshCw size={17} />
          Refresh customers
        </button>

      </div>

      <div className="ac-stat">

        <div className="ac-stat-icon">
          <Users size={26} />
        </div>

        <div>
          <p>Registered customers</p>
          <strong>{total ?? '—'}</strong>
        </div>

      </div>

      <section className="ac-panel">

        <form className="ac-search" onSubmit={handleSearch}>

          <div className="ac-search-input">

            <Search size={18} />

            <input
              value={search}
              onChange={event => setSearch(event.target.value)}
              placeholder="Search by name or email..."
              aria-label="Search customers"
            />

          </div>

          <button className="ac-primary" type="submit">
            Search
          </button>

          <button
            className="ac-button"
            type="button"
            onClick={() => {
              setSearch('')
              setKeyword('')
              setPage(0)
            }}
          >
            Clear
          </button>

        </form>

        {error ? (

          <div className="ac-error">{error}</div>

        ) : loading ? (

          <div className="ac-empty">
            Loading customers...
          </div>

        ) : !customers?.content?.length ? (

          <div className="ac-empty">
            No customers found.
          </div>

        ) : (

          <>

            <div className="ac-table-wrap">

              <table className="ac-table">

                <thead>
                  <tr>
                    <th>Customer</th>
                    <th>Email address</th>
                    <th>Role</th>
                    <th>Registered on</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>

                  {customers.content.map(customer => (

                    <tr key={customer.id}>

                      <td>
                        <strong>{customer.name}</strong>
                        <small>Customer #{customer.id}</small>
                      </td>

                      <td>{customer.email}</td>

                      <td>
                        <span className="ac-badge">
                          {customer.role}
                        </span>
                      </td>

                      <td>
                        {formatDate(customer.createdAt)}
                      </td>

                      <td>
                        <button
                          className="ac-view"
                          onClick={() => setSelected(customer)}
                        >
                          <Eye size={16} />
                          View
                        </button>
                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

            <div className="ac-table-footer">

              <span>
                {customers.totalElements} matching customer(s)
              </span>

              <Pagination
                data={customers}
                onChange={setPage}
              />

            </div>

          </>

        )}

      </section>

    </div>

  )
}
