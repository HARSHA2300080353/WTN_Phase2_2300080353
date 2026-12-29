import { useEffect, useState } from 'react'
import { AuthContext } from './AuthContext'

import {
  publicApi,
  authApi,
  TOKEN_KEY
} from '../api/client'

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  const [loading, setLoading] = useState(
    Boolean(sessionStorage.getItem(TOKEN_KEY))
  )

  const [sessionError, setSessionError] = useState('')

  useEffect(() => {
    const token = sessionStorage.getItem(TOKEN_KEY)

    if (!token) return

    const controller = new AbortController()

    authApi.get('/auth/me', {
      signal: controller.signal
    })
      .then(response => {
        if (!controller.signal.aborted) {
          setUser(response.data)
        }
      })
      .catch(error => {
        if (!controller.signal.aborted) {
          sessionStorage.removeItem(TOKEN_KEY)
          setUser(null)

          setSessionError(
            [401, 403].includes(error.response?.status)
              ? 'Your session has expired. Please sign in again.'
              : 'Unable to verify your session. Please sign in again.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [])

  function acceptSession(data) {
    const token = data.token || data.accessToken

    if (!token || !data.userId || !data.role) {
      throw new Error('Invalid authentication response')
    }

    const currentUser = {
      userId: data.userId,
      name: data.name,
      email: data.email,
      role: data.role
    }

    sessionStorage.setItem(TOKEN_KEY, token)

    setUser(currentUser)
    setSessionError('')

    return currentUser
  }

  async function login(credentials) {
    const response = await publicApi.post(
      '/auth/login',
      credentials
    )

    return acceptSession(response.data)
  }

  async function register(details) {
    const response = await publicApi.post(
      '/auth/register',
      details
    )

    return acceptSession(response.data)
  }

  function logout() {
    sessionStorage.removeItem(TOKEN_KEY)
    setUser(null)
    setSessionError('')
  }

  return (
    <AuthContext.Provider value={{
      user,
      loading,
      sessionError,
      login,
      register,
      logout,
      isAuthenticated: Boolean(user),
      isAdmin: user?.role === 'ADMIN'
    }}>
      {children}
    </AuthContext.Provider>
  )
}