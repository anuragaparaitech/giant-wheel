import { useEffect, useState } from 'react'
import api from '../../api/client'

function Participants() {
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    api
      .get('/api/admin/participations')
      .then((response) => setRows(response.data))
      .catch(() => setError('Could not load participants. Log in again.'))
  }, [])

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Participants</h1>
      {error && <p className="text-red-400">{error}</p>}

      <div className="overflow-x-auto rounded-xl bg-[#1b1030] p-5">
        <table className="w-full text-left text-sm">
          <thead className="text-gray-400">
            <tr>
              <th className="p-3">Name</th>
              <th className="p-3">Email</th>
              <th className="p-3">Campaign</th>
              <th className="p-3">Credits</th>
              <th className="p-3">Weight</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.id} className="border-t border-white/10">
                <td className="p-3">{row.userName}</td>
                <td className="p-3">{row.email}</td>
                <td className="p-3">{row.campaignName}</td>
                <td className="p-3">{row.tier}</td>
                <td className="p-3">{row.weight}</td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr>
                <td colSpan="5" className="p-6 text-center text-gray-400">
                  No participants yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default Participants