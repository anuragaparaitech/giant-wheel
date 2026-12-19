function AdminDashboard() {
  return (
    <div className="min-h-screen bg-[#100820] p-8 text-white">
      <h1 className="text-3xl font-bold">
        Giant Wheel Admin Dashboard
      </h1>

      <p className="mt-3 text-gray-400">
        Welcome to the Admin Panel.
      </p>

      <div className="mt-8 grid gap-5 md:grid-cols-3">
        <div className="rounded-xl bg-[#1b1030] p-6">
          <h2 className="text-lg font-semibold">Users</h2>
          <p className="mt-2 text-gray-400">User management</p>
        </div>

        <div className="rounded-xl bg-[#1b1030] p-6">
          <h2 className="text-lg font-semibold">Payments</h2>
          <p className="mt-2 text-gray-400">Payment management</p>
        </div>

        <div className="rounded-xl bg-[#1b1030] p-6">
          <h2 className="text-lg font-semibold">Campaigns</h2>
          <p className="mt-2 text-gray-400">Campaign management</p>
        </div>
      </div>
    </div>
  )
}

export default AdminDashboard