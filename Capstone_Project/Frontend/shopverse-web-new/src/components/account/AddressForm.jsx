import { useState } from 'react'
import { MapPin, Save, X } from 'lucide-react'

export default function AddressForm({
  address,
  profile,
  firstAddress,
  busy,
  onSave,
  onCancel
}) {
  const [form, setForm] = useState({
    fullName:
      address?.fullName || profile?.name || '',

    phone:
      address?.phone || profile?.phone || '',

    addressLine: address?.addressLine || '',

    city: address?.city || '',

    state: address?.state || '',

    postalCode: address?.postalCode || '',

    country: address?.country || 'India',

    addressType: address?.addressType || 'HOME',

    defaultAddress:
      address?.defaultAddress || firstAddress
  })

  function updateField(event) {
    const {
      name,
      value,
      type,
      checked
    } = event.target

    setForm(previous => ({
      ...previous,

      [name]:
        type === 'checkbox' ? checked : value
    }))
  }

  function handleSubmit(event) {
    event.preventDefault()

    const payload = {
      ...form,

      fullName: form.fullName.trim(),
      phone: form.phone.trim(),
      addressLine: form.addressLine.trim(),
      city: form.city.trim(),
      state: form.state.trim(),
      postalCode: form.postalCode.trim(),
      country: form.country.trim()
    }

    onSave(payload)
  }

  return (
    <section className="sv-account-panel">

      <div className="sv-panel-heading">

        <MapPin size={24} />

        <div>
          <h2>
            {address
              ? 'Edit delivery address'
              : 'Add delivery address'}
          </h2>

          <p>
            Enter the address where you
            would like to receive orders.
          </p>
        </div>

      </div>

      <form
        className="sv-account-form"
        onSubmit={handleSubmit}
      >

        <div className="sv-form-grid">

          <div>
            <label htmlFor="fullName">
              Recipient name
            </label>

            <input
              id="fullName"
              name="fullName"
              value={form.fullName}
              onChange={updateField}
              maxLength={100}
              required
              disabled={busy}
            />
          </div>

          <div>
            <label htmlFor="addressPhone">
              Phone number
            </label>

            <input
              id="addressPhone"
              name="phone"
              type="tel"
              value={form.phone}
              onChange={updateField}
              pattern="[+]?[0-9]{10,15}"
              maxLength={16}
              required
              disabled={busy}
            />
          </div>

        </div>

        <label htmlFor="addressLine">
          House number, street and locality
        </label>

        <textarea
          id="addressLine"
          name="addressLine"
          value={form.addressLine}
          onChange={updateField}
          maxLength={255}
          rows={3}
          required
          disabled={busy}
        />

        <div className="sv-form-grid">

          <div>
            <label htmlFor="city">City</label>

            <input
              id="city"
              name="city"
              value={form.city}
              onChange={updateField}
              maxLength={100}
              required
              disabled={busy}
            />
          </div>

          <div>
            <label htmlFor="state">State</label>

            <input
              id="state"
              name="state"
              value={form.state}
              onChange={updateField}
              maxLength={100}
              required
              disabled={busy}
            />
          </div>

          <div>
            <label htmlFor="postalCode">
              Postal code / PIN code
            </label>

            <input
              id="postalCode"
              name="postalCode"
              value={form.postalCode}
              onChange={updateField}
              pattern={"[A-Za-z0-9 \\-]{3,10}"}
              maxLength={10}
              required
              disabled={busy}
            />
          </div>

          <div>
            <label htmlFor="country">
              Country
            </label>

            <input
              id="country"
              name="country"
              value={form.country}
              onChange={updateField}
              maxLength={100}
              required
              disabled={busy}
            />
          </div>

        </div>

        <label htmlFor="addressType">
          Address type
        </label>

        <select
          id="addressType"
          name="addressType"
          value={form.addressType}
          onChange={updateField}
          disabled={busy}
          required
        >
          <option value="HOME">Home</option>
          <option value="WORK">Work</option>
          <option value="OTHER">Other</option>
        </select>

        <label className="sv-checkbox">

          <input
            type="checkbox"
            name="defaultAddress"
            checked={form.defaultAddress}
            onChange={updateField}
            disabled={
              busy ||
              firstAddress ||
              Boolean(address?.defaultAddress)
            }
          />

          Set as default delivery address

        </label>

        <div className="sv-form-actions">

          <button
            type="submit"
            className="sv-primary-button"
            disabled={busy}
          >
            <Save size={18} />

            {busy
              ? 'Saving...'
              : 'Save address'}
          </button>

          <button
            type="button"
            className="sv-secondary-button"
            onClick={onCancel}
            disabled={busy}
          >
            <X size={18} />
            Cancel
          </button>

        </div>

      </form>

    </section>
  )
}