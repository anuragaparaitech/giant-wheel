
import { useState } from 'react'

const sampleCampaigns = [
  {
    id: 1,
    name: 'New Year Mega Wheel',
    description: 'Special New Year lucky draw campaign',
    entryFee: 100,
    prize: '₹50,000',
    participants: 250,
    status: 'ACTIVE',
  },
  {
    id: 2,
    name: 'Summer Bonanza',
    description: 'Summer season special rewards',
    entryFee: 50,
    prize: '₹25,000',
    participants: 180,
    status: 'ACTIVE',
  },
  {
    id: 3,
    name: 'Diwali Lucky Draw',
    description: 'Festive season lucky draw',
    entryFee: 200,
    prize: '₹1,00,000',
    participants: 500,
    status: 'COMPLETED',
  },
  {
    id: 4,
    name: 'Weekend Special',
    description: 'Weekend rewards campaign',
    entryFee: 30,
    prize: '₹10,000',
    participants: 90,
    status: 'DRAFT',
  },
]

function Campaigns() {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const filteredCampaigns = sampleCampaigns.filter((campaign) => {
    const matchesSearch = campaign.name
      .toLowerCase()
      .includes(search.toLowerCase())

    const matchesStatus =
      statusFilter === 'ALL' || campaign.status === statusFilter

    return matchesSearch && matchesStatus
  })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-800">Campaigns</h1>
        <p className="mt-1 text-sm text-gray-500">
          View and manage Giant Wheel campaigns.
        </p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Total Campaigns</p>
          <h2 className="mt-2 text-2xl font-bold text-gray-800">
            {sampleCampaigns.length}
          </h2>
        </div>

        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Active Campaigns</p>
          <h2 className="mt-2 text-2xl font-bold text-green-600">
            {sampleCampaigns.filter((item) => item.status === 'ACTIVE').length}
          </h2>
        </div>

        <div className="rounded-xl bg-white p-5 shadow-sm">
          <p className="text-sm text-gray-500">Total Participants</p>
          <h2 className="mt-2 text-2xl font-bold text-blue-600">
            {sampleCampaigns.reduce(
              (total, item) => total + item.participants,
              0
            )}
          </h2>
        </div>
      </div>

      <div className="rounded-xl bg-white p-5 shadow-sm">
        <div className="mb-5 flex flex-col gap-3 sm:flex-row">
          <input
            type="text"
            placeholder="Search campaign..."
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
            <option value="COMPLETED">Completed</option>
            <option value="DRAFT">Draft</option>
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-600">
              <tr>
                <th className="p-3">Campaign</th>
                <th className="p-3">Entry Fee</th>
                <th className="p-3">Prize</th>
                <th className="p-3">Participants</th>
                <th className="p-3">Status</th>
              </tr>
            </thead>

            <tbody>
              {filteredCampaigns.map((campaign) => (
                <tr key={campaign.id} className="border-b border-gray-100">
                  <td className="p-3">
                    <p className="font-medium text-gray-800">
                      {campaign.name}
                    </p>
                    <p className="mt-1 text-xs text-gray-500">
                      {campaign.description}
                    </p>
                  </td>
                  <td className="p-3 text-gray-600">
                    ₹{campaign.entryFee}
                  </td>
                  <td className="p-3 text-gray-600">{campaign.prize}</td>
                  <td className="p-3 text-gray-600">
                    {campaign.participants}
                  </td>
                  <td className="p-3">
                    <span
                      className={`rounded-full px-3 py-1 text-xs ${
                        campaign.status === 'ACTIVE'
                          ? 'bg-green-100 text-green-700'
                          : campaign.status === 'COMPLETED'
                            ? 'bg-blue-100 text-blue-700'
                            : 'bg-yellow-100 text-yellow-700'
                      }`}
                    >
                      {campaign.status}
                    </span>
                  </td>
                </tr>
              ))}

              {filteredCampaigns.length === 0 && (
                <tr>
                  <td colSpan="5" className="p-6 text-center text-gray-500">
                    No campaigns found.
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

export default Campaigns
