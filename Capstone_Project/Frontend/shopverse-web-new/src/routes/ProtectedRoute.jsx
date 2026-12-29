import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({
  children,
  requiredRole
}) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="empty-state">
        Checking your session...
      </div>
    )
  }

  if (!user) {
    return (
      <Navigate
        to="/login"
        state={{
          from: location.pathname + location.search
        }}
        replace
      />
    )
  }

  if (requiredRole && user.role !== requiredRole) {
    return <Navigate to="/account" replace />
  }

  return children
}