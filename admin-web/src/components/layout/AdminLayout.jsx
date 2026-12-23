/*
import { useState } from 'react'
import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  Megaphone,
  CreditCard,
  Ticket,
  Settings,
  ClipboardList,
  Menu,
  Bell,
  ChevronDown,
  LogOut,
} from 'lucide-react'

const navigation = [
  { name: 'Dashboard', icon: LayoutDashboard, path: '/dashboard', active: true },
  { name: 'Users', icon: Users },
  { name: 'Campaigns', icon: Megaphone },
  { name: 'Payments', icon: CreditCard },
  { name: 'Draws', icon: Ticket },
  { name: 'Wheel Configuration', icon: Settings },
  { name: 'Audit Logs', icon: ClipboardList },
]

function AdminLayout({ children }) {
  const [menuOpen, setMenuOpen] = useState(false)

  return (
    <div className="min-h-screen bg-[#100820] text-white">
      {menuOpen && (
        <button
          type="button"
          aria-label="Close sidebar"
          onClick={() => setMenuOpen(false)}
          className="fixed inset-0 z-40 bg-black/60 lg:hidden"
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-50 flex w-64 flex-col border-r border-white/10 bg-[#180d2b] transition-transform duration-200 lg:translate-x-0 ${
          menuOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-20 items-center gap-3 border-b border-white/10 px-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-600 text-xl font-bold">
            G
          </div>
          <div>
            <h1 className="text-lg font-bold">Giant Wheel</h1>
            <p className="text-xs text-gray-400">Admin Portal</p>
          </div>
        </div>

        <div className="px-4 py-6">
          <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-gray-500">
            Main Menu
          </p>

          <nav className="space-y-1">
            {navigation.map((item) => {
              const Icon = item.icon

              return item.path ? (
                <NavLink
                  key={item.name}
                  to={item.path}
                  onClick={() => setMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-lg px-3 py-3 text-sm transition ${
                      isActive
                        ? 'bg-purple-600 text-white'
                        : 'text-gray-400 hover:bg-white/5 hover:text-white'
                    }`
                  }
                >
                  <Icon size={19} />
                  {item.name}
                </NavLink>
              ) : (
                <div
                  key={item.name}
                  title="Feature coming soon"
                  className="flex cursor-not-allowed items-center gap-3 rounded-lg px-3 py-3 text-sm text-gray-500"
                >
                  <Icon size={19} />
                  <span className="flex-1">{item.name}</span>
                  <span className="text-[10px] text-gray-600">Soon</span>
                </div>
              )
            })}
          </nav>
        </div>

        <div className="mt-auto border-t border-white/10 p-4">
          <div className="flex items-center gap-3 rounded-lg bg-white/5 p-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-purple-600 font-semibold">
              A
            </div>
            <div className="min-w-0 flex-1">
              <p className="text-sm font-medium">Administrator</p>
              <p className="text-xs text-gray-400">Admin Account</p>
            </div>
            <LogOut size={17} className="text-gray-400" />
          </div>
        </div>
      </aside>

      <div className="min-h-screen lg:pl-64">
        <header className="sticky top-0 z-30 flex h-20 items-center justify-between border-b border-white/10 bg-[#100820]/95 px-4 backdrop-blur-md sm:px-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setMenuOpen(true)}
              className="rounded-lg p-2 text-gray-300 hover:bg-white/10 lg:hidden"
              aria-label="Open sidebar"
            >
              <Menu size={23} />
            </button>

            <div>
              <p className="text-sm font-semibold">Admin Dashboard</p>
              <p className="text-xs text-gray-400">Manage your Giant Wheel platform</p>
            </div>
          </div>

          <div className="flex items-center gap-3 sm:gap-5">
            <button
              type="button"
              aria-label="Notifications"
              title="Notifications"
              className="rounded-lg p-2 text-gray-400 hover:bg-white/10 hover:text-white"
            >
              <Bell size={20} />
            </button>

            <div className="hidden items-center gap-2 sm:flex">
              <div className="flex h-9 w-9 items-center justify-center rounded-full bg-purple-600 text-sm font-semibold">
                A
              </div>
              <span className="text-sm text-gray-200">Admin</span>
              <ChevronDown size={16} className="text-gray-400" />
            </div>
          </div>
        </header>

        <main className="p-4 sm:p-8">
          {children}
        </main>
      </div>
    </div>
  )
}

export default AdminLayout
*/



import { useState } from 'react'
import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  Megaphone,
  CreditCard,
  Ticket,
  Settings,
  ClipboardList,
  Menu,
  Bell,
  ChevronDown,
  LogOut,
} from 'lucide-react'

const navigation = [
  { name: 'Dashboard', icon: LayoutDashboard, path: '/dashboard' },
  { name: 'Users', icon: Users, path: '/users' },
  { name: 'Campaigns', icon: Megaphone, path: '/campaigns' },
  { name: 'Participants', icon: Users, path: '/participants' },
  { name: 'Payments', icon: CreditCard },
  { name: 'Draws', icon: Ticket },
  { name: 'Wheel Configuration', icon: Settings },
  { name: 'Audit Logs', icon: ClipboardList },
]

function AdminLayout({ children }) {
  const [menuOpen, setMenuOpen] = useState(false)

  return (
    <div className="min-h-screen bg-[#100820] text-white">
      {menuOpen && (
        <button
          type="button"
          aria-label="Close sidebar"
          onClick={() => setMenuOpen(false)}
          className="fixed inset-0 z-40 bg-black/60 lg:hidden"
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-50 flex w-64 flex-col border-r border-white/10 bg-[#180d2b] transition-transform duration-200 lg:translate-x-0 ${
          menuOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-20 items-center gap-3 border-b border-white/10 px-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-600 text-xl font-bold">
            G
          </div>
          <div>
            <h1 className="text-lg font-bold">Giant Wheel</h1>
            <p className="text-xs text-gray-400">Admin Portal</p>
          </div>
        </div>

        <div className="px-4 py-6">
          <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-gray-500">
            Main Menu
          </p>

          <nav className="space-y-1">
            {navigation.map((item) => {
              const Icon = item.icon

              return item.path ? (
                <NavLink
                  key={item.name}
                  to={item.path}
                  onClick={() => setMenuOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-lg px-3 py-3 text-sm transition ${
                      isActive
                        ? 'bg-purple-600 text-white'
                        : 'text-gray-400 hover:bg-white/5 hover:text-white'
                    }`
                  }
                >
                  <Icon size={19} />
                  {item.name}
                </NavLink>
              ) : (
                <div
                  key={item.name}
                  title="Feature coming soon"
                  className="flex cursor-not-allowed items-center gap-3 rounded-lg px-3 py-3 text-sm text-gray-500"
                >
                  <Icon size={19} />
                  <span className="flex-1">{item.name}</span>
                  <span className="text-[10px] text-gray-600">Soon</span>
                </div>
              )
            })}
          </nav>
        </div>

        <div className="mt-auto border-t border-white/10 p-4">
          <div className="flex items-center gap-3 rounded-lg bg-white/5 p-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-purple-600 font-semibold">
              A
            </div>
            <div className="min-w-0 flex-1">
              <p className="text-sm font-medium">Administrator</p>
              <p className="text-xs text-gray-400">Admin Account</p>
            </div>
            <LogOut size={17} className="text-gray-400" />
          </div>
        </div>
      </aside>

      <div className="min-h-screen lg:pl-64">
        <header className="sticky top-0 z-30 flex h-20 items-center justify-between border-b border-white/10 bg-[#100820]/95 px-4 backdrop-blur-md sm:px-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setMenuOpen(true)}
              className="rounded-lg p-2 text-gray-300 hover:bg-white/10 lg:hidden"
              aria-label="Open sidebar"
            >
              <Menu size={23} />
            </button>

            <div>
              <p className="text-sm font-semibold">Admin Dashboard</p>
              <p className="text-xs text-gray-400">
                Manage your Giant Wheel platform
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3 sm:gap-5">
            <button
              type="button"
              aria-label="Notifications"
              title="Notifications"
              className="rounded-lg p-2 text-gray-400 hover:bg-white/10 hover:text-white"
            >
              <Bell size={20} />
            </button>

            <div className="hidden items-center gap-2 sm:flex">
              <div className="flex h-9 w-9 items-center justify-center rounded-full bg-purple-600 text-sm font-semibold">
                A
              </div>
              <span className="text-sm text-gray-200">Admin</span>
              <ChevronDown size={16} className="text-gray-400" />
            </div>
          </div>
        </header>

        <main className="p-4 sm:p-8">
          {children}
        </main>
      </div>
    </div>
  )
}

export default AdminLayout
