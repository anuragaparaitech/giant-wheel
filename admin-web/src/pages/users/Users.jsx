import { useEffect, useState } from 'react'
import api from '../../api/client'

function Users() {
  const [users, setUsers] = useState([])
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api
      .get('/api/admin/users')
      .then((response) => setUsers(response.data))
      .catch(() => setError('Could not load users. Try logging in again.'))
      .finally(() => setLoading(false))
  }, [])

  const filteredUsers = users.filter((user) => {
    const text = `${user.name} ${user.email}`.toLowerCase()
    const matchesSearch = text.includes(search.toLowerCase())
    const matchesStatus =
      statusFilter === 'ALL' || user.status === statusFilter

    return matchesSearch && matchesStatus
  })

  const cards = [
    { title: 'Total Users', value: users.length },
    {
      title: 'Active Users',
      value: users.filter((user) => user.status === 'ACTIVE').length,
    },
    {
      title: 'Administrators',
      value: users.filter((user) => user.role === 'ADMIN').length,
    },
  ]

  if (loading) return <p className="text-gray-400">Loading users...</p>
  if (error) return <p className="text-red-400">{error}</p>

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Users</h1>
        <p className="mt-1 text-sm text-gray-400">Registered users.</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-3">
        {cards.map((card) => (
          <div key={card.title} className="rounded-xl bg-[#1b1030] p-5">
            <p className="text-sm text-gray-400">{card.title}</p>
            <h2 className="mt-2 text-2xl font-bold">{card.value}</h2>
          </div>
        ))}
      </div>

      <div className="rounded-xl bg-[#1b1030] p-5">
        <div className="mb-5 flex flex-col gap-3 sm:flex-row">
          <input
            type="text"
            placeholder="Search by name or email..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            className="w-full rounded-lg border border-white/10 bg-[#100820] px-4 py-2"
          />
          <select
            value={statusFilter}
            onChange={(event) => setStatusFilter(event.target.value)}
            className="rounded-lg border border-white/10 bg-[#100820] px-4 py-2"
          >
            <option value="ALL">All Status</option>
            <option value="ACTIVE">Active</option>
            <option value="INACTIVE">Inactive</option>
            <option value="BLOCKED">Blocked</option>
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="text-gray-400">
              <tr>
                <th className="p-3">Name</th>
                <th className="p-3">Email</th>
                <th className="p-3">Phone</th>
                <th className="p-3">Role</th>
                <th className="p-3">Status</th>
              </tr>
            </thead>
            <tbody>
              {filteredUsers.map((user) => (
                <tr key={user.id} className="border-t border-white/10">
                  <td className="p-3">{user.name}</td>
                  <td className="p-3">{user.email}</td>
                  <td className="p-3">{user.phone || '—'}</td>
                  <td className="p-3">{user.role}</td>
                  <td className="p-3">{user.status}</td>
                </tr>
              ))}
              {filteredUsers.length === 0 && (
                <tr>
                  <td colSpan="5" className="p-6 text-center text-gray-400">
                    No users found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default Users