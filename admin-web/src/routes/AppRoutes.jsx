/*import { Routes, Route, Navigate } from 'react-router-dom'
import AdminLogin from '../pages/auth/AdminLogin'
import AdminDashboard from '../pages/dashboard/AdminDashboard'

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<AdminLogin />} />

      <Route path="/login" element={<AdminLogin />} />

      <Route path="/dashboard" element={<AdminDashboard />} />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default AppRoutes
*/



import { Routes, Route, Navigate } from 'react-router-dom'
import AdminLogin from '../pages/auth/AdminLogin'
import AdminDashboard from '../pages/dashboard/AdminDashboard'
import ProtectedRoute from './ProtectedRoute'

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" replace />} />

      <Route path="/login" element={<AdminLogin />} />

      <Route element={<ProtectedRoute />}>
        <Route path="/dashboard" element={<AdminDashboard />} />
      </Route>

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default AppRoutes
