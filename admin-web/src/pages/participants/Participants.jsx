import { useMemo, useState } from 'react'
import { Search, Users, CheckCircle, Clock, XCircle } from 'lucide-react'

const sampleParticipants = [
  {
    id: 1,
    name: 'Rahul Sharma',
    email: 'rahul@example.com',
    campaign: 'New Year Mega Wheel',
    tickets: 5,
    amount: '₹250',
    status: 'CONFIRMED',
  },
  {
    id: 2,
    name: 'Priya Patil',
    email: 'priya@example.com',
    campaign: 'Summer Bonanza',
    tickets: 3,
    amount: '₹150',
    status: 'CONFIRMED',
  },
  {
    id: 3,
    name: 'Amit Verma',
    email: 'amit@example.com',
    campaign: 'Diwali Lucky Draw',
    tickets: 2,
    amount: '₹100',
    status: 'PENDING',
  },
  {
    id: 4,
    name: 'Sneha Joshi',
    email: 'sneha@example.com',
    campaign: 'Weekend Special',
    tickets: 4,
    amount: '₹200',
    status: 'CANCELLED',
  },
  {
    id: 5,
    name: 'Karan Shah',
    email: 'karan@example.com',
    campaign: 'New Year Mega Wheel',
    tickets: 1,
    amount: '₹50',
    status: 'CONFIRMED',
  },
]

const statusStyles = {
  CONFIRMED: 'bg-green-500/10 text-green-400',
  PENDING: 'bg-yellow-500/10 text-yellow-400',
  CANCELLED: 'bg-red-500/10 text-red-400',
}

function Participants() {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const filteredParticipants = useMemo(() => {
    return sampleParticipants.filter((participant) => {
      const matchesSearch =
        participant.name.toLowerCase().includes(search.toLowerCase()) ||
        participant.email.toLowerCase().includes(search.toLowerCase()) ||
        participant.campaign.toLowerCase().includes(search.toLowerCase())

      const matchesStatus =
        statusFilter === 'ALL' || participant.status === statusFilter

      return matchesSearch && matchesStatus
    })
  }, [search, statusFilter])

  const confirmedCount = sampleParticipants.filter(
    (participant) => participant.status === 'CONFIRMED',
  ).length

  const pendingCount = sampleParticipants.filter(
    (participant) => participant.status === 'PENDING',
  ).length

  const cancelledCount = sampleParticipants.filter(
    (participant) => participant.status === 'CANCELLED',
  ).length

  const summaryCards = [
    {
      title: 'Total Participants',
      value: sampleParticipants.length,
      icon: Users,
      color: 'text-purple-400',
    },
    {
      title: 'Confirmed',
      value: confirmedCount,
      icon: CheckCircle,
      color: 'text-green-400',
    },
    {
      title: 'Pending',
      value: pendingCount,
      icon: Clock,
      color: 'text-yellow-400',
    },
    {
      title: 'Cancelled',
      value: cancelledCount,
      icon: XCircle,
      color: 'text-red-400',
    },
  ]

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-white">Participants</h1>
        <p className="mt-1 text-sm text-gray-400">
          View and manage campaign participants.
        </p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {summaryCards.map((card) => {
          const Icon = card.icon

          return (
            <div
              key={card.title}
              className="rounded-xl border border-white/10 bg-[#180d2b] p-5"
            >
              <div className="flex items-center justify-between">
                <p className="text-sm text-gray-400">{card.title}</p>
                <Icon size={21} className={card.color} />
              </div>
              <p className="mt-4 text-3xl font-bold text-white">
                {card.value}
              </p>
            </div>
          )
        })}
      </div>

      <div className="rounded-xl border border-white/10 bg-[#180d2b] p-5">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative w-full sm:max-w-sm">
            <Search
              size={18}
              className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-500"
            />
            <input
              type="text"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search name, email or campaign..."
              className="w-full rounded-lg border border-white/10 bg-[#100820] py-2.5 pl-10 pr-4 text-sm text-white outline-none placeholder:text-gray-500 focus:border-purple-500"
            />
          </div>

          <select
            value={statusFilter}
            onChange={(event) => setStatusFilter(event.target.value)}
            className="rounded-lg border border-white/10 bg-[#100820] px-4 py-2.5 text-sm text-white outline-none focus:border-purple-500"
          >
            <option value="ALL">All statuses</option>
            <option value="CONFIRMED">Confirmed</option>
            <option value="PENDING">Pending</option>
            <option value="CANCELLED">Cancelled</option>
          </select>
        </div>

        <div className="mt-6 overflow-x-auto">
          <table className="w-full min-w-[750px] text-left text-sm">
            <thead>
              <tr className="border-b border-white/10 text-gray-400">
                <th className="px-4 py-3 font-medium">Participant</th>
                <th className="px-4 py-3 font-medium">Campaign</th>
                <th className="px-4 py-3 font-medium">Tickets</th>
                <th className="px-4 py-3 font-medium">Amount</th>
                <th className="px-4 py-3 font-medium">Status</th>
              </tr>
            </thead>

            <tbody>
              {filteredParticipants.map((participant) => (
                <tr
                  key={participant.id}
                  className="border-b border-white/5 text-gray-200 last:border-0"
                >
                  <td className="px-4 py-4">
                    <p className="font-medium text-white">
                      {participant.name}
                    </p>
                    <p className="mt-1 text-xs text-gray-500">
                      {participant.email}
                    </p>
                  </td>
                  <td className="px-4 py-4">{participant.campaign}</td>
                  <td className="px-4 py-4">{participant.tickets}</td>
                  <td className="px-4 py-4">{participant.amount}</td>
                  <td className="px-4 py-4">
                    <span
                      className={`rounded-full px-3 py-1 text-xs font-medium ${
                        statusStyles[participant.status]
                      }`}
                    >
                      {participant.status}
                    </span>
                  </td>
                </tr>
              ))}

              {filteredParticipants.length === 0 && (
                <tr>
                  <td
                    colSpan="5"
                    className="px-4 py-10 text-center text-gray-500"
                  >
                    No participants found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        <p className="mt-4 text-xs text-gray-500">
          Showing {filteredParticipants.length} of {sampleParticipants.length}{' '}
          participants
        </p>
      </div>
    </div>
  )
}

export default Participants