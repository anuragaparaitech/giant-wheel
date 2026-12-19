import { Routes, Route, Navigate } from 'react-router-dom'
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