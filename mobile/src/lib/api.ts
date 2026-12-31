import * as SecureStore from 'expo-secure-store'

// Your laptop's IPv4 address
const BASE_URL = 'http://192.168.1.10:8080'

async function request(path: string, body?: object) {
  const token = await SecureStore.getItemAsync('token')
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (token && !path.startsWith('/api/auth/')) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    method: body ? 'POST' : 'GET',
    headers,
    body: body ? JSON.stringify(body) : undefined,
  })

  const data = await response.json().catch(() => null)
  if (!response.ok) {
    throw new Error(data?.message || `Error ${response.status}`)
  }
  return data
}

export async function login(email: string, password: string) {
  try {
    const data = await request('/api/auth/login', { email, password })
    await SecureStore.setItemAsync('token', data.token)
  } catch (e) {
    if (e instanceof TypeError) throw e
    throw new Error('Wrong email or password')
  }
}

export const getMe = () => request('/api/users/me')
export const getCurrent = () => request('/api/campaigns/current')
export const joinCampaign = (campaignId: number, tier: number) =>
  request('/api/participations', { campaignId, tier })

export async function logout() {
  await SecureStore.deleteItemAsync('token')
}