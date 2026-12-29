import { useState } from 'react'

import {
  Link,
  Navigate,
  useNavigate,
  useLocation
} from 'react-router-dom'

import {
  Eye,
  EyeOff,
  Mail,
  UserRound,
  LockKeyhole,
  ArrowRight,
  ShoppingBag
} from 'lucide-react'

import { motion } from 'framer-motion'
import { toast } from 'sonner'

import { useAuth } from '../../context/AuthContext'
import { getErrorMessage } from '../../api/client'

function getLoginDestination(role, from) {

  if (role === 'ADMIN') {
    return '/admin'
  }

  const validPath =
    typeof from === 'string' &&
    from.startsWith('/') &&
    !from.startsWith('//') &&
    !from.includes('\\') &&
    !/^\/admin(?:[/?#]|$)/i.test(from) &&
    !/^\/(login|register)(?:[/?#]|$)/i.test(from)

  return validPath ? from : '/account'
}

export default function AuthPage({ mode }) {

  const isRegister = mode === 'register'

  const {
    user,
    loading,
    login,
    register,
    sessionError
  } = useAuth()

  const navigate = useNavigate()
  const location = useLocation()

  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    confirmPassword: ''
  })

  const [showPassword, setShowPassword] = useState(false)

  const [submitting, setSubmitting] = useState(false)

  const [error, setError] = useState('')

  function updateField(event) {

    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function handleSubmit(event) {

    event.preventDefault()

    setError('')

    if (
      isRegister &&
      form.password !== form.confirmPassword
    ) {

      setError('Passwords do not match.')

      return
    }

    if (
      isRegister &&
      new TextEncoder().encode(form.password).length > 72
    ) {

      setError('Password must not exceed 72 UTF-8 bytes.')

      return
    }

    setSubmitting(true)

    try {

      let authenticatedUser

      if (isRegister) {

        authenticatedUser = await register({
          name: form.name.trim(),
          email: form.email.trim(),
          password: form.password
        })

        toast.success(
          'Your ShopVerse account has been created.'
        )

      } else {

        authenticatedUser = await login({
          email: form.email.trim(),
          password: form.password
        })

        toast.success(
          'Welcome back to ShopVerse!'
        )
      }

      const destination = getLoginDestination(
        authenticatedUser.role,
        location.state?.from
      )

      navigate(destination, { replace: true })

    } catch (err) {

      setError(getErrorMessage(err))

    } finally {

      setSubmitting(false)
    }
  }

  if (loading) {

    return (
      <div className="empty-state">
        Loading...
      </div>
    )
  }

  if (user) {

    return (
      <Navigate
        to={getLoginDestination(
          user.role,
          location.state?.from
        )}
        replace
      />
    )
  }

  return (

    <main className="auth-layout">

      <section className="auth-visual">

        <div className="auth-visual-content">

          <div className="auth-visual-brand">

            <ShoppingBag size={25} />

            ShopVerse

          </div>

          <h1>
            A better way
            <br />
            to shop.
          </h1>

          <p>
            Discover your favourites, manage your orders
            and enjoy a seamless shopping experience.
          </p>

        </div>

        <img
          className="auth-visual-image"
          src="/images/hero.png"
          alt="ShopVerse electronics collection"
        />

      </section>

      <motion.section
        className="auth-form-panel"
        initial={{ opacity: 0, y: 12 }}
        animate={{ opacity: 1, y: 0 }}
      >

        <div className="auth-form-wrapper">

          <Link to="/" className="text-link">
            ← Back to store
          </Link>

          <h2>
            {isRegister
              ? 'Create your account'
              : 'Welcome back'}
          </h2>

          <p className="muted auth-subtitle">
            {isRegister
              ? 'Join ShopVerse and start shopping.'
              : 'Sign in to continue to your account.'}
          </p>

          {(error || sessionError) && (

            <div
              className="error-message"
              role="alert"
            >
              {error || sessionError}
            </div>

          )}

          <form onSubmit={handleSubmit}>

            {isRegister && (

              <div className="auth-field">

                <label htmlFor="name">
                  Full name
                </label>

                <div className="auth-input">

                  <UserRound size={19} />

                  <input
                    id="name"
                    name="name"
                    value={form.name}
                    onChange={updateField}
                    placeholder="Enter your full name"
                    autoComplete="name"
                    maxLength={100}
                    required
                  />

                </div>

              </div>

            )}

            <div className="auth-field">

              <label htmlFor="email">
                Email address
              </label>

              <div className="auth-input">

                <Mail size={19} />

                <input
                  id="email"
                  name="email"
                  type="email"
                  value={form.email}
                  onChange={updateField}
                  placeholder="you@example.com"
                  autoComplete="email"
                  maxLength={254}
                  required
                />

              </div>

            </div>

            <div className="auth-field">

              <label htmlFor="password">
                Password
              </label>

              <div className="auth-input">

                <LockKeyhole size={19} />

                <input
                  id="password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  value={form.password}
                  onChange={updateField}
                  placeholder="Enter your password"
                  autoComplete={
                    isRegister
                      ? 'new-password'
                      : 'current-password'
                  }
                  minLength={isRegister ? 8 : undefined}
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
                  onClick={() =>
                    setShowPassword(!showPassword)
                  }
                >

                  {showPassword
                    ? <EyeOff size={18} />
                    : <Eye size={18} />}

                </button>

              </div>

            </div>

            {isRegister && (

              <div className="auth-field">

                <label htmlFor="confirmPassword">
                  Confirm password
                </label>

                <div className="auth-input">

                  <LockKeyhole size={19} />

                  <input
                    id="confirmPassword"
                    name="confirmPassword"
                    type={
                      showPassword
                        ? 'text'
                        : 'password'
                    }
                    value={form.confirmPassword}
                    onChange={updateField}
                    placeholder="Confirm your password"
                    autoComplete="new-password"
                    required
                  />

                </div>

              </div>

            )}

            {!isRegister && (

              <div className="forgot-password-row">

                <Link to="/forgot-password">
                  Forgot password?
                </Link>

              </div>

            )}

            <button
              type="submit"
              className="button button-primary auth-submit"
              disabled={submitting}
            >

              {submitting
                ? 'Please wait...'
                : isRegister
                  ? 'Create account'
                  : 'Sign in'}

              {!submitting && (
                <ArrowRight size={19} />
              )}

            </button>

          </form>

          <p className="auth-switch">

            {isRegister
              ? 'Already have an account? '
              : 'New to ShopVerse? '}

            <Link
              to={isRegister ? '/login' : '/register'}
            >

              {isRegister ? 'Sign in' : 'Create account'}

            </Link>

          </p>

        </div>

      </motion.section>

    </main>
  )
}