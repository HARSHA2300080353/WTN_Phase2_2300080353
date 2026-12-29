import { useState } from 'react'
import { UserRound, Save } from 'lucide-react'

export default function ProfileForm({
  profile,
  user,
  busy,
  onSave
}) {
  const [name, setName] = useState(
    profile?.name || user.name || ''
  )

  const [phone, setPhone] = useState(
    profile?.phone || ''
  )

  function handleSubmit(event) {
    event.preventDefault()

    onSave({
      name: name.trim(),
      phone: phone.trim()
    })
  }

  return (
    <section className="sv-account-panel">

      <div className="sv-panel-heading">
        <UserRound size={24} />

        <div>
          <h2>Personal Information</h2>

          <p>Manage your customer profile.</p>
        </div>
      </div>

      {!profile && (
        <div className="sv-account-notice">
          Complete your profile before adding
          delivery addresses.
        </div>
      )}

      <form
        className="sv-account-form"
        onSubmit={handleSubmit}
      >

        <label htmlFor="profileName">
          Full name
        </label>

        <input
          id="profileName"
          value={name}
          maxLength={100}
          onChange={event =>
            setName(event.target.value)
          }
          placeholder="Enter your full name"
          required
          disabled={busy}
        />

        <label htmlFor="profileEmail">
          Registered email address
        </label>

        <input
          id="profileEmail"
          type="email"
          value={profile?.email || user.email || ''}
          readOnly
        />

        <label htmlFor="profilePhone">
          Phone number
        </label>

        <input
          id="profilePhone"
          type="tel"
          value={phone}
          onChange={event =>
            setPhone(event.target.value)
          }
          placeholder="Enter your phone number"
          pattern="[+]?[0-9]{10,15}"
          maxLength={16}
          required
          disabled={busy}
          title="Enter 10 to 15 digits, optionally starting with +"
        />

        <button
          type="submit"
          className="sv-primary-button"
          disabled={busy}
        >
          <Save size={18} />

          {busy
            ? 'Saving...'
            : profile
              ? 'Save changes'
              : 'Create profile'}
        </button>

      </form>

    </section>
  )
}