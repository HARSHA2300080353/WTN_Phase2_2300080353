import { useState } from 'react'
import { Link } from 'react-router-dom'

import {
  Mail,
  ArrowLeft,
  ArrowRight,
  MailCheck
} from 'lucide-react'

import { motion } from 'framer-motion'
import { publicApi, getErrorMessage } from '../../api/client'

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event) {
    event.preventDefault()

    setLoading(true)
    setError('')

    try {
      await publicApi.post('/auth/forgot-password', {
        email: email.trim()
      })

      setSuccess(true)

    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="recovery-page">

      <motion.section
        className="recovery-card"
        initial={{ opacity: 0, y: 15 }}
        animate={{ opacity: 1, y: 0 }}
      >

        <Link to="/login" className="text-link">
          <ArrowLeft size={17} />
          Back to sign in
        </Link>

        {success ? (
          <>
            <div className="recovery-icon recovery-success">
              <MailCheck size={34} />
            </div>

            <h1>Check your inbox</h1>

            <p className="muted">
              If an account exists with the email
              address you entered, a password reset
              link will be sent.
            </p>

            <Link
              to="/login"
              className="button button-primary auth-submit"
            >
              Return to sign in
            </Link>

            <button
              className="button button-outline auth-submit"
              onClick={() => {
                setSuccess(false)
                setError('')
              }}
            >
              Use another email
            </button>
          </>
        ) : (
          <>
            <div className="recovery-icon">
              <Mail size={32} />
            </div>

            <h1>Forgot your password?</h1>

            <p className="muted">
              Enter your registered email address.
              We'll send you instructions to reset
              your password.
            </p>

            {error && (
              <div className="error-message" role="alert">
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit}>

              <div className="auth-field">

                <label htmlFor="resetEmail">
                  Email address
                </label>

                <div className="auth-input">

                  <Mail size={19} />

                  <input
                    id="resetEmail"
                    type="email"
                    value={email}
                    onChange={e => setEmail(e.target.value)}
                    placeholder="Enter your registered email"
                    autoComplete="email"
                    maxLength={254}
                    required
                  />

                </div>

              </div>

              <button
                type="submit"
                className="button button-primary auth-submit"
                disabled={loading}
              >
                {loading
                  ? 'Sending request...'
                  : 'Send reset link'}

                {!loading && <ArrowRight size={18} />}
              </button>

            </form>
          </>
        )}

      </motion.section>

    </main>
  )
}