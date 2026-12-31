import { useEffect, useState } from 'react'
import api from '../../api/client'

const emptyForm = { name: '', targetAmount: '', startDate: '', endDate: '' }

const fields = [
  { name: 'name', label: 'Campaign name', type: 'text' },
  { name: 'targetAmount', label: 'Target (demo credits)', type: 'number' },
  { name: 'startDate', label: 'Start date', type: 'date' },
  { name: 'endDate', label: 'End date', type: 'date' },
]

function Campaigns() {
  const [campaigns, setCampaigns] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [message, setMessage] = useState('')

  const load = () =>
    api
      .get('/api/admin/campaigns')
      .then((response) => setCampaigns(response.data))
      .catch(() => setMessage('Could not load campaigns.'))

  useEffect(() => {
    load()
  }, [])

  const handleChange = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setMessage('')
    try {
      await api.post('/api/admin/campaigns', form)
      setForm(emptyForm)
      load()
    } catch {
      setMessage('Could not save. Check the dates and target.')
    }
  }

  const handleDraw = async (id) => {
    if (!window.confirm('Draw the winner? This cannot be undone.')) return
    try {
      const response = await api.post(`/api/admin/campaigns/${id}/draw`)
      setMessage(`Winner: ${response.data.winner}`)
      load()
    } catch (error) {
      setMessage(error.response?.data?.message || 'Draw failed.')
    }
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Campaigns</h1>

      <form
        onSubmit={handleSubmit}
        className="grid gap-4 rounded-xl bg-[#1b1030] p-5 sm:grid-cols-2"
      >
        {fields.map((field) => (
          <label key={field.name} className="text-sm text-gray-400">
            {field.label}
            <input
              name={field.name}
              type={field.type}
              required
              value={form[field.name]}
              onChange={handleChange}
              className="mt-1 w-full rounded-lg border border-white/10 bg-[#100820] px-4 py-2 text-white [color-scheme:dark]"
            />
          </label>
        ))}
        <button
          type="submit"
          className="rounded-lg bg-purple-600 px-4 py-2 font-semibold sm:col-span-2"
        >
          Create Campaign
        </button>
      </form>

      {message && <p className="text-amber-400">{message}</p>}

      <div className="overflow-x-auto rounded-xl bg-[#1b1030] p-5">
        <table className="w-full text-left text-sm">
          <thead className="text-gray-400">
            <tr>
              <th className="p-3">Name</th>
              <th className="p-3">Target</th>
              <th className="p-3">End</th>
              <th className="p-3">Status</th>
              <th className="p-3">Draw</th>
            </tr>
          </thead>
          <tbody>
            {campaigns.map((campaign) => (
              <tr key={campaign.id} className="border-t border-white/10">
                <td className="p-3">{campaign.name}</td>
                <td className="p-3">{campaign.targetAmount}</td>
                <td className="p-3">{campaign.endDate}</td>
                <td className="p-3">{campaign.status}</td>
                <td className="p-3">
                  {campaign.status === 'ACTIVE' && (
                    <button
                      type="button"
                      onClick={() => handleDraw(campaign.id)}
                      className="rounded-lg bg-amber-500 px-3 py-1 font-semibold text-black"
                    >
                      Draw Winner
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default Campaigns