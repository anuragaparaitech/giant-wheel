import { router } from 'expo-router'
import { useEffect, useRef, useState } from 'react'
import { Animated, Easing, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native'
import Wheel, { COLORS } from '../components/Wheel'
import { getCurrent, getMe, joinCampaign, logout } from '../lib/api'

type Entry = { name: string; tier: number; weight: number; mine: boolean }
type Current = {
  campaignId: number
  name: string
  target: number
  total: number
  status: string
  winnerIndex: number | null
  entries: Entry[]
}

export default function Home() {
  const [name, setName] = useState('')
  const [data, setData] = useState<Current | null>(null)
  const [message, setMessage] = useState('')
  const [spinning, setSpinning] = useState(false)
  const [winner, setWinner] = useState('')
  const spin = useRef(new Animated.Value(0)).current

  async function load() {
    setMessage('')
    try {
      setData(await getCurrent())
    } catch (e) {
      setMessage(e instanceof Error ? e.message : 'Could not load')
    }
  }

  useEffect(() => {
    getMe()
      .then((user) => {
        setName(user.fullName)
        load()
      })
      .catch(() => router.replace('/'))
  }, [])

  async function handleJoin(tier: number) {
    if (!data) return
    try {
      await joinCampaign(data.campaignId, tier)
      await load()
    } catch (e) {
      setMessage(e instanceof Error ? e.message : 'Could not join')
    }
  }

  function handleSpin() {
    if (!data || data.winnerIndex === null) return
    const index = data.winnerIndex
    const weights = data.entries.map((e) => e.weight)
    const total = weights.reduce((s, w) => s + w, 0)
    const before = weights.slice(0, index).reduce((s, w) => s + w, 0)
    const middle = ((before + weights[index] / 2) / total) * 360

    setWinner('')
    setSpinning(true)
    spin.setValue(0)
    Animated.timing(spin, {
      toValue: 360 * 6 + (360 - middle),
      duration: 5000,
      easing: Easing.out(Easing.cubic),
      useNativeDriver: true,
    }).start(() => {
      setSpinning(false)
      setWinner(data.entries[index].name)
    })
  }

  async function handleLogout() {
    await logout()
    router.replace('/')
  }

  const joined = data?.entries.some((entry) => entry.mine)
  const progress = data ? Math.min(100, (data.total / data.target) * 100) : 0
  const totalWeight = data?.entries.reduce((s, e) => s + e.weight, 0) || 1

  return (
    <ScrollView style={styles.screen} contentContainerStyle={styles.content}>
      <Text style={styles.title}>Hello, {name}</Text>
      {message ? <Text style={styles.message}>{message}</Text> : null}

      {data && (
        <>
          <Text style={styles.campaign}>{data.name}</Text>
          <Wheel weights={data.entries.map((e) => e.weight)} spin={spin} />

          {winner ? (
            <View style={styles.winner}>
              <Text style={styles.trophy}>🏆</Text>
              <Text style={styles.title}>{winner} wins!</Text>
            </View>
          ) : null}

          {data.status === 'COMPLETED' ? (
            <Pressable style={styles.spin} onPress={handleSpin} disabled={spinning}>
              <Text style={styles.buttonText}>{spinning ? 'Spinning...' : 'SPIN'}</Text>
            </Pressable>
          ) : (
            <Text style={styles.text}>Waiting for the draw</Text>
          )}

          <View style={styles.bar}>
            <View style={[styles.fill, { width: `${progress}%` }]} />
          </View>
          <Text style={styles.text}>{data.total} / {data.target} demo credits</Text>

          {!joined && data.status === 'ACTIVE' && (
            <View style={styles.row}>
              {[1, 50, 100].map((tier) => (
                <Pressable key={tier} style={styles.button} onPress={() => handleJoin(tier)}>
                  <Text style={styles.buttonText}>{tier} credits</Text>
                </Pressable>
              ))}
            </View>
          )}

          {data.entries.map((entry, i) => (
            <View key={i} style={styles.entry}>
              <View style={[styles.dot, { backgroundColor: COLORS[i % COLORS.length] }]} />
              <Text style={styles.text}>
                {entry.name}: {entry.tier} credits (
                {((entry.weight / totalWeight) * 100).toFixed(1)}%)
              </Text>
            </View>
          ))}
        </>
      )}

      <Pressable style={styles.button} onPress={load} disabled={spinning}>
        <Text style={styles.buttonText}>Refresh</Text>
      </Pressable>
      <Pressable style={styles.button} onPress={handleLogout}>
        <Text style={styles.buttonText}>Logout</Text>
      </Pressable>
    </ScrollView>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: '#100820' },
  content: { alignItems: 'center', padding: 24, paddingTop: 60, gap: 14 },
  title: { color: '#ffffff', fontSize: 26, fontWeight: 'bold' },
  campaign: { color: '#fbbf24', fontSize: 18 },
  message: { color: '#f87171' },
  text: { color: '#ffffff' },
  winner: { alignItems: 'center' },
  trophy: { fontSize: 56 },
  spin: { backgroundColor: '#a855f7', borderRadius: 30, paddingVertical: 16, paddingHorizontal: 60 },
  bar: { width: '100%', height: 10, borderRadius: 5, backgroundColor: '#2e2147' },
  fill: { height: 10, borderRadius: 5, backgroundColor: '#a855f7' },
  row: { flexDirection: 'row', gap: 10 },
  button: { backgroundColor: '#7c3aed', borderRadius: 12, padding: 14 },
  buttonText: { color: '#ffffff', fontWeight: 'bold', textAlign: 'center' },
  entry: { flexDirection: 'row', alignItems: 'center', gap: 10, alignSelf: 'stretch' },
  dot: { width: 14, height: 14, borderRadius: 7 },
})