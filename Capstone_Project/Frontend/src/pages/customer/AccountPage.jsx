import {
  useEffect,
  useRef,
  useState
} from 'react'

import {
  Link,
  useNavigate
} from 'react-router-dom'

import {
  UserRound,
  Mail,
  MapPin,
  House,
  Building2,
  Heart,
  ShoppingCart,
  ShoppingBag,
  LogOut,
  Plus,
  Pencil,
  Trash2,
  CheckCircle2,
  RefreshCw,
  Package
} from 'lucide-react'

import { toast } from 'sonner'

import { useAuth } from '../../context/AuthContext'
import { userApi } from '../../api/userApi'
import { getErrorMessage } from '../../api/client'

import ProfileForm from '../../components/account/ProfileForm'
import AddressForm from '../../components/account/AddressForm'

import './AccountPage.css'

export default function AccountPage() {
  const {
    user,
    logout
  } = useAuth()

  const navigate = useNavigate()

  const isCustomer = user?.role === 'CUSTOMER'

  const [result, setResult] = useState(null)
  const [revision, setRevision] = useState(0)

  const [busy, setBusy] = useState(false)

  const [showAddressForm, setShowAddressForm] =
    useState(false)

  const [editingAddress, setEditingAddress] =
    useState(null)

  const operationLock = useRef(false)

  const loading =
    isCustomer &&
    (
      result?.revision !== revision ||
      result?.userId !== user?.userId
    )

  const profile = loading
    ? null
    : result?.profile

  const addresses = loading
    ? []
    : result?.addresses || []

  useEffect(() => {
    if (!isCustomer) return

    const controller = new AbortController()

    async function loadAccount() {
      let profileData = null
      let addressData = []
      let profileError = ''
      let addressError = ''

      try {
        const response = await userApi.getProfile(
          controller.signal
        )

        profileData = response.data

      } catch (error) {
        if (controller.signal.aborted) return

        if (error.response?.status !== 404) {
          profileError = getErrorMessage(error)
        }
      }

      if (profileData && !profileError) {
        try {
          const response = await userApi.getAddresses(
            controller.signal
          )

          addressData = response.data

        } catch (error) {
          if (controller.signal.aborted) return

          addressError = getErrorMessage(error)
        }
      }

      if (controller.signal.aborted) return

      setResult({
        userId: user.userId,
        revision,
        profile: profileData,
        addresses: addressData,
        profileError,
        addressError
      })
    }

    loadAccount()

    return () => controller.abort()

  }, [isCustomer, user.userId, revision])

  function reloadAccount() {
    setRevision(value => value + 1)
  }

  function closeAddressForm() {
    setShowAddressForm(false)
    setEditingAddress(null)
  }

  async function execute(operation, message) {
    if (loading || operationLock.current) return

    operationLock.current = true
    setBusy(true)

    try {
      await operation()

      toast.success(message)

      closeAddressForm()
      reloadAccount()

    } catch (error) {
      toast.error(getErrorMessage(error))

    } finally {
      operationLock.current = false
      setBusy(false)
    }
  }

  function handleSaveProfile(data) {
    execute(
      () => profile
        ? userApi.updateProfile(data)
        : userApi.createProfile(data),

      profile
        ? 'Profile updated successfully'
        : 'Profile created successfully'
    )
  }

  function handleAddAddress() {
    setEditingAddress(null)
    setShowAddressForm(true)
  }

  function handleEditAddress(address) {
    setEditingAddress(address)
    setShowAddressForm(true)
  }

  function handleSaveAddress(data) {
    execute(
      () => editingAddress
        ? userApi.updateAddress(
            editingAddress.id,
            data
          )
        : userApi.addAddress(data),

      editingAddress
        ? 'Address updated successfully'
        : 'Address added successfully'
    )
  }

  function handleDeleteAddress(address) {
    if (busy) return

    if (!window.confirm(
      'Are you sure you want to delete this address?'
    )) {
      return
    }

    execute(
      () => userApi.deleteAddress(address.id),
      'Address deleted successfully'
    )
  }

  function handleSetDefault(address) {
    execute(
      () => userApi.setDefaultAddress(address.id),
      'Default address updated'
    )
  }

  function handleLogout() {
    logout()

    toast.success('Signed out successfully')

    navigate('/', { replace: true })
  }

  return (
    <main className="storefront sv-account-page">

      <div className="sv-account-heading">

        <h1>My Account</h1>

        <p>
          Manage your personal information
          and delivery preferences.
        </p>

      </div>

      <div className="sv-account-layout">

        <aside className="sv-account-sidebar">

          <div className="sv-account-avatar">

            <UserRound size={38} />

          </div>

          <h2>{profile?.name || user.name}</h2>

          <p className="sv-account-email">
            {user.email}
          </p>

          <span className="sv-account-role">
            {isCustomer
              ? 'Customer'
              : user.role}
          </span>

          <div className="sv-account-navigation">

            <Link to="/">
              <ShoppingBag size={20} />
              Continue shopping
            </Link>

            {isCustomer && (
              <>
                <a href="#account-profile">
                  <UserRound size={20} />
                  Personal profile
                </a>

                <a href="#saved-addresses">
  <MapPin size={20} />
  Saved addresses
</a>

<Link to="/orders">
  <Package size={20} />
  My orders
</Link>

<Link to="/wishlist">
  <Heart size={20} />
  My wishlist
</Link>

                <Link to="/cart">
                  <ShoppingCart size={20} />
                  Shopping cart
                </Link>
              </>
            )}

          </div>

          <button
            type="button"
            className="sv-logout-button"
            onClick={handleLogout}
            disabled={busy}
          >
            <LogOut size={18} />
            Sign out
          </button>

        </aside>

        <div className="sv-account-content">

          {!isCustomer ? (
            <section className="sv-account-panel">

              <h2>Account Information</h2>

              <p>
                <UserRound size={18} />
                {' '}{user.name}
              </p>

              <p>
                <Mail size={18} />
                {' '}{user.email}
              </p>

              <p>Account role: {user.role}</p>

            </section>
          ) : loading ? (
            <div className="sv-account-panel">
              Loading your account...
            </div>
          ) : result?.profileError ? (
            <section className="sv-account-panel">

              <div
                className="sv-account-error"
                role="alert"
              >
                {result.profileError}
              </div>

              <button
                type="button"
                className="sv-secondary-button"
                onClick={reloadAccount}
              >
                <RefreshCw size={17} />
                Try again
              </button>

            </section>
          ) : (
            <>
              <div id="account-profile">

                <ProfileForm
                  key={`${user.userId}-${revision}`}
                  profile={profile}
                  user={user}
                  busy={busy}
                  onSave={handleSaveProfile}
                />

              </div>

              <section
                id="saved-addresses"
                className="sv-account-panel"
              >

                <div className="sv-address-heading">

                  <div className="sv-panel-heading">
                    <MapPin size={24} />

                    <div>
                      <h2>Saved Addresses</h2>

                      <p>
                        Manage your delivery locations.
                      </p>
                    </div>
                  </div>

                  <button
                    type="button"
                    className="sv-primary-button"
                    disabled={
                      busy ||
                      !profile ||
                      Boolean(result?.addressError)
                    }
                    onClick={handleAddAddress}
                  >
                    <Plus size={18} />
                    Add address
                  </button>

                </div>

                {!profile ? (
                  <p className="sv-account-notice">
                    Create your customer profile
                    before adding an address.
                  </p>
                ) : result?.addressError ? (
                  <>
                    <div
                      className="sv-account-error"
                      role="alert"
                    >
                      {result.addressError}
                    </div>

                    <button
                      type="button"
                      className="sv-secondary-button"
                      onClick={reloadAccount}
                    >
                      Try again
                    </button>
                  </>
                ) : addresses.length === 0 ? (
                  <div className="sv-address-empty">

                    <MapPin size={40} />

                    <h3>No saved addresses</h3>

                    <p>
                      Add your first delivery address
                      to prepare for checkout.
                    </p>

                  </div>
                ) : (
                  <div className="sv-address-grid">

                    {addresses.map(address => (
                      <article
                        key={address.id}
                        className={
                          `sv-address-card ${
                            address.defaultAddress
                              ? 'is-default'
                              : ''
                          }`
                        }
                      >

                        <div className="sv-address-card-top">

                          <span className="sv-address-type">

                            {address.addressType === 'HOME'
                              ? <House size={18} />
                              : address.addressType === 'WORK'
                                ? <Building2 size={18} />
                                : <MapPin size={18} />}

                            {address.addressType}

                          </span>

                          {address.defaultAddress && (
                            <span className="sv-default-badge">
                              <CheckCircle2 size={14} />
                              Default
                            </span>
                          )}

                        </div>

                        <h3>{address.fullName}</h3>

                        <p>{address.addressLine}</p>

                        <p>
                          {address.city}, {address.state}
                          {' – '}{address.postalCode}
                        </p>

                        <p>{address.country}</p>

                        <strong className="sv-address-phone">
                          {address.phone}
                        </strong>

                        <div className="sv-address-actions">

                          <button
                            type="button"
                            disabled={busy}
                            onClick={() =>
                              handleEditAddress(address)
                            }
                          >
                            <Pencil size={15} />
                            Edit
                          </button>

                          <button
                            type="button"
                            className="sv-delete-button"
                            disabled={busy}
                            onClick={() =>
                              handleDeleteAddress(address)
                            }
                          >
                            <Trash2 size={15} />
                            Delete
                          </button>

                        </div>

                        {!address.defaultAddress && (
                          <button
                            type="button"
                            className="sv-set-default"
                            disabled={busy}
                            onClick={() =>
                              handleSetDefault(address)
                            }
                          >
                            Set as default
                          </button>
                        )}

                      </article>
                    ))}

                  </div>
                )}

              </section>

              {showAddressForm && profile && (
                <AddressForm
                  key={editingAddress?.id || 'new'}
                  address={editingAddress}
                  profile={profile}
                  firstAddress={addresses.length === 0}
                  busy={busy}
                  onSave={handleSaveAddress}
                  onCancel={closeAddressForm}
                />
              )}

            </>
          )}

        </div>

      </div>

    </main>
  )
}