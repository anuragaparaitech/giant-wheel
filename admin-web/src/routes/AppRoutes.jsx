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


/*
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
*/



import { Routes, Route, Navigate } from 'react-router-dom'
import AdminLogin from '../pages/auth/AdminLogin'
import AdminDashboard from '../pages/dashboard/AdminDashboard'
import Users from '../pages/users/Users'
import Campaigns from '../pages/campaigns/Campaigns'
import Participants from '../pages/participants/Participants'
import AdminLayout from '../components/layout/AdminLayout'
import ProtectedRoute from './ProtectedRoute'

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" replace />} />

      <Route path="/login" element={<AdminLogin />} />

      <Route element={<ProtectedRoute />}>
        <Route
          path="/dashboard"
          element={
            <AdminLayout>
              <AdminDashboard />
            </AdminLayout>
          }
        />

        <Route
          path="/users"
          element={
            <AdminLayout>
              <Users />
            </AdminLayout>
          }
        />

        <Route
          path="/campaigns"
          element={
            <AdminLayout>
              <Campaigns />
            </AdminLayout>
          }
        />

        <Route
          path="/participants"
          element={
            <AdminLayout>
              <Participants />
            </AdminLayout>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default AppRoutes
