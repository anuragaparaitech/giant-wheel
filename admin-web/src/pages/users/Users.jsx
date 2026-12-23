
import { useState } from 'react'

const sampleUsers = [
  {
    id: 1,
    name: 'Rahul Sharma',
    email: 'rahul@gmail.com',
    phone: '9876543210',
    role: 'USER',
    status: 'ACTIVE',
  },
  {
    id: 2,
    name: 'Priya Patil',
    email: 'priya@gmail.com',
    phone: '9876543211',
    role: 'USER',
    status: 'ACTIVE',
  },
  {
    id: 3,
    name: 'Amit Verma',
    email: 'amit@gmail.com',
    phone: '9876543212',
    role: 'ADMIN',
    status: 'ACTIVE',
  },
  {
    id: 4,
    name: 'Sneha Joshi',
    email: 'sneha@gmail.com',
    phone: '9876543213',
    role: 'USER',
    status: 'INACTIVE',
  },
  {
    id: 5,
    name: 'Karan Shah',
    email: 'karan@gmail.com',
    phone: '9876543214',
    role: 'USER',
    status: 'ACTIVE',
  },
]

function Users() {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const filteredUsers = sampleUsers.filter((user) => {
    const matchesSearch =
      user.name.toLowerCase().includes(search.toLowerCase()) ||
      user.email.toLowerCase().includes(search.toLowerCase())

    const matchesStatus =
      statusFilter === 'ALL' || user.status === statusFilter

    return matchesSearch && matchesStatus
  })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Users</h1>
        <p className="mt-1 text-sm text-gray-500">
          Manage and view registered users.
        </p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Total Users</p>
          <h2 className="mt-2 text-2xl font-bold text-gray-800">
            {sampleUsers.length}
          </h2>
        </div>

        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Active Users</p>
          <h2 className="mt-2 text-2xl font-bold text-green-600">
            {sampleUsers.filter((user) => user.status === 'ACTIVE').length}
          </h2>
        </div>

        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Administrators</p>
          <h2 className="mt-2 text-2xl font-bold text-blue-600">
            {sampleUsers.filter((user) => user.role === 'ADMIN').length}
          </h2>
        </div>
      </div>

      <div className="rounded-xl bg-white p-5 shadow-sm">
        <div className="mb-5 flex flex-col gap-3 sm:flex-row">
          <input
            type="text"
            placeholder="Search by name or email..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            className="w-full rounded-lg border border-gray-300 px-4 py-2 outline-none focus:border-blue-500"
          />

          <select
            value={statusFilter}
            onChange={(event) => setStatusFilter(event.target.value)}
            className="rounded-lg border border-gray-300 px-4 py-2 outline-none"
          >
            <option value="ALL">All Status</option>
            <option value="ACTIVE">Active</option>
            <option value="INACTIVE">Inactive</option>
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-600">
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
                <tr key={user.id} className="border-b border-gray-100">
                  <td className="p-3 font-medium text-gray-800">
                    {user.name}
                  </td>
                  <td className="p-3 text-gray-600">{user.email}</td>
                  <td className="p-3 text-gray-600">{user.phone}</td>
                  <td className="p-3">
                    <span className="rounded-full bg-blue-100 px-3 py-1 text-xs text-blue-700">
                      {user.role}
                    </span>
                  </td>
                  <td className="p-3">
                    <span
                      className={`rounded-full px-3 py-1 text-xs ${
                        user.status === 'ACTIVE'
                          ? 'bg-green-100 text-green-700'
                          : 'bg-red-100 text-red-700'
                      }`}
                    >
                      {user.status}
                    </span>
                  </td>
                </tr>
              ))}

              {filteredUsers.length === 0 && (
                <tr>
                  <td colSpan="5" className="p-6 text-center text-gray-500">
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
