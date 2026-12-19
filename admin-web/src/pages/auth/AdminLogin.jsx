import { useState } from 'react'
import { Eye, EyeOff, ShieldCheck } from 'lucide-react'
import AuthLayout from '../../components/layout/AuthLayout'

function AdminLogin() {
  const [showPassword, setShowPassword] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')

  const handleLogin = (event) => {
    event.preventDefault()

    setMessage(
      'Login interface is working. Backend connection is pending.'
    )
  }

  return (
    <AuthLayout>
      <div className="w-full max-w-md rounded-2xl border border-white/10 bg-[#1b1030] p-8 shadow-2xl">
        <div className="mb-7 text-center">
          <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-xl bg-purple-600">
            <ShieldCheck size={30} />
          </div>

          <h1 className="text-3xl font-bold text-white">
            Giant Wheel
          </h1>

          <p className="mt-2 text-gray-400">
            Admin Panel Login
          </p>
        </div>

        <form onSubmit={handleLogin} className="space-y-5">
          <div>
            <label className="mb-2 block text-sm text-gray-300">
              Email Address
            </label>

            <input
              type="email"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="Enter your email"
              className="w-full rounded-lg border border-white/10 bg-[#100820] px-4 py-3 text-white outline-none focus:border-purple-500"
            />
          </div>

          <div>
            <label className="mb-2 block text-sm text-gray-300">
              Password
            </label>

            <div className="relative">
              <input
                type={showPassword ? 'text' : 'password'}
                required
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Enter your password"
                className="w-full rounded-lg border border-white/10 bg-[#100820] px-4 py-3 pr-12 text-white outline-none focus:border-purple-500"
              />

              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-white"
                aria-label={showPassword ? 'Hide password' : 'Show password'}
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          <button
            type="submit"
            className="w-full rounded-lg bg-purple-600 py-3 font-semibold text-white transition hover:bg-purple-700"
          >
            Login
          </button>

          {message && (
            <p className="text-center text-sm text-purple-300">
              {message}
            </p>
          )}
        </form>

        <p className="mt-7 text-center text-xs text-gray-500">
          Giant Wheel Admin Portal
        </p>
      </div>
    </AuthLayout>
  )
}

export default AdminLogin