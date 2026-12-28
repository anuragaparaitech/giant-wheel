function AuthLayout({ children }) {
  return (
    <main className="min-h-screen flex items-center justify-center bg-[#100820] px-4 py-10">
      {children}
    </main>
  )
}

export default AuthLayout