
import { Navigate, Outlet } from 'react-router-dom'

function ProtectedRoute() {
  const token = localStorage.getItem('adminToken')
  const adminUser = localStorage.getItem('adminUser')

  if (!token || !adminUser) {
    return <Navigate to="/login" replace />
  }

  try {
    const user = JSON.parse(adminUser)

    if (user.role !== 'ADMIN') {
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminUser')

      return <Navigate to="/login" replace />
    }
  } catch {
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminUser')

    return <Navigate to="/login" replace />
  }

  return <Outlet />
}

export default ProtectedRoute
