import { useState } from 'react'
import { Link, useSearchParams, useNavigate } from 'react-router-dom'

import {
  LockKeyhole,
  Eye,
  EyeOff,
  ArrowLeft,
  ShieldCheck
} from 'lucide-react'

import { motion } from 'framer-motion'
import { toast } from 'sonner'

import { publicApi, getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'

export default function ResetPasswordPage() {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const { logout } = useAuth()

  const token = searchParams.get('token')

  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')

    if (!token || token.length > 128) {
      setError('Invalid password reset link.')
      return
    }

    if (newPassword.length < 12) {
      setError('Password must contain at least 12 characters.')
      return
    }

    if (newPassword !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    if (new TextEncoder().encode(newPassword).length > 72) {
      setError('Password must not exceed 72 UTF-8 bytes.')
      return
    }

    setLoading(true)

    try {
      await publicApi.post('/auth/reset-password', {
        token,
        newPassword,
        confirmPassword
      })

      logout()

      toast.success(
        'Password reset successful. Please sign in.'
      )

      navigate('/login', { replace: true })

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

        <div className="recovery-icon">
          <ShieldCheck size={34} />
        </div>

        {!token || token.length > 128 ? (
          <>
            <h1>Invalid reset link</h1>

            <p className="muted">
              This password reset link is missing or invalid.
              Please request a new reset link.
            </p>

            <Link
              to="/forgot-password"
              className="button button-primary auth-submit"
            >
              Request new link
            </Link>
          </>
        ) : (
          <>
            <h1>Create a new password</h1>

            <p className="muted">
              Choose a new password containing at least
              12 characters. Your reset link is valid
              for 15 minutes from the time it was issued.
            </p>

            {error && (
              <div className="error-message" role="alert">
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit}>

              <div className="auth-field">

                <label htmlFor="newPassword">
                  New password
                </label>

                <div className="auth-input">

                  <LockKeyhole size={19} />

                  <input
                    id="newPassword"
                    type={showPassword ? 'text' : 'password'}
                    value={newPassword}
                    onChange={e => setNewPassword(e.target.value)}
                    placeholder="Minimum 12 characters"
                    autoComplete="new-password"
                    minLength={12}
                    maxLength={72}
                    required
                  />

                  <button
                    type="button"
                    className="icon-button"
                    aria-label={
                      showPassword
                        ? 'Hide password'
                        : 'Show password'
                    }
                    onClick={() => setShowPassword(!showPassword)}
                  >
                    {showPassword
                      ? <EyeOff size={18} />
                      : <Eye size={18} />}
                  </button>

                </div>

              </div>

              <div className="auth-field">

                <label htmlFor="confirmPassword">
                  Confirm new password
                </label>

                <div className="auth-input">

                  <LockKeyhole size={19} />

                  <input
                    id="confirmPassword"
                    type={showPassword ? 'text' : 'password'}
                    value={confirmPassword}
                    onChange={e =>
                      setConfirmPassword(e.target.value)
                    }
                    placeholder="Confirm your password"
                    autoComplete="new-password"
                    maxLength={72}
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
                  ? 'Resetting password...'
                  : 'Reset password'}
              </button>

            </form>

            <p className="auth-switch">
              Link expired?{' '}
              <Link to="/forgot-password">
                Request a new link
              </Link>
            </p>
          </>
        )}

      </motion.section>

    </main>
  )
}