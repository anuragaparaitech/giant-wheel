import {
  Users,
  CreditCard,
  Megaphone,
  Activity,
  ArrowUpRight,
  Clock3,
} from 'lucide-react'

import AdminLayout from '../../components/layout/AdminLayout'

const statistics = [
  {
    title: 'Total Users',
    value: '—',
    description: 'User statistics pending API integration',
    icon: Users,
  },
  {
    title: 'Total Payments',
    value: '—',
    description: 'Payment statistics pending API integration',
    icon: CreditCard,
  },
  {
    title: 'Active Campaigns',
    value: '—',
    description: 'Campaign statistics pending API integration',
    icon: Megaphone,
  },
  {
    title: 'Platform Activity',
    value: '—',
    description: 'Activity statistics pending API integration',
    icon: Activity,
  },
]

function AdminDashboard() {
  return (
    <AdminLayout>
      <div className="space-y-8">
        <section>
          <p className="mb-2 text-sm text-purple-400">
            Overview
          </p>

          <h1 className="text-2xl font-bold sm:text-3xl">
            Welcome to Giant Wheel Admin
          </h1>

          <p className="mt-2 text-sm text-gray-400">
            Monitor and manage your platform from one place.
          </p>
        </section>

        <section className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
          {statistics.map((stat) => {
            const Icon = stat.icon

            return (
              <div
                key={stat.title}
                className="rounded-2xl border border-white/10 bg-[#1b1030] p-5 transition hover:border-purple-500/50"
              >
                <div className="mb-5 flex items-center justify-between">
                  <p className="text-sm text-gray-400">{stat.title}</p>

                  <div className="rounded-xl bg-purple-500/15 p-3 text-purple-400">
                    <Icon size={21} />
                  </div>
                </div>

                <h2 className="text-3xl font-bold">{stat.value}</h2>

                <p className="mt-2 text-xs text-gray-500">
                  {stat.description}
                </p>
              </div>
            )
          })}
        </section>

        <section className="grid gap-5 xl:grid-cols-2">
          <div className="rounded-2xl border border-white/10 bg-[#1b1030] p-6">
            <div className="mb-5 flex items-center gap-3">
              <div className="rounded-lg bg-purple-500/15 p-2 text-purple-400">
                <Activity size={20} />
              </div>

              <div>
                <h2 className="font-semibold">Platform Overview</h2>
                <p className="text-xs text-gray-400">Dashboard summary</p>
              </div>
            </div>

            <div className="flex min-h-36 flex-col items-center justify-center text-center">
              <ArrowUpRight size={28} className="mb-3 text-purple-400" />

              <p className="text-sm text-gray-300">
                Dashboard analytics will appear here.
              </p>

              <p className="mt-2 text-xs text-gray-500">
                Waiting for backend API integration.
              </p>
            </div>
          </div>

          <div className="rounded-2xl border border-white/10 bg-[#1b1030] p-6">
            <div className="mb-5 flex items-center gap-3">
              <div className="rounded-lg bg-purple-500/15 p-2 text-purple-400">
                <Clock3 size={20} />
              </div>

              <div>
                <h2 className="font-semibold">Recent Activity</h2>
                <p className="text-xs text-gray-400">Latest platform updates</p>
              </div>
            </div>

            <div className="flex min-h-36 flex-col items-center justify-center text-center">
              <p className="text-sm text-gray-300">
                No activity data available yet.
              </p>

              <p className="mt-2 text-xs text-gray-500">
                Activity records will appear after API integration.
              </p>
            </div>
          </div>
        </section>
      </div>
    </AdminLayout>
  )
}

export default AdminDashboard
