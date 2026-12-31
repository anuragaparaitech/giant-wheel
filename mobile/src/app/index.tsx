import { router } from 'expo-router'
import { useState } from 'react'
import { Pressable, StyleSheet, Text, TextInput, View } from 'react-native'
import { login } from '../lib/api'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleLogin() {
    setError('')
    setLoading(true)
    try {
      await login(email.trim(), password)
      router.replace('/home')
    } catch (e) {
      setError(
        e instanceof Error && e.message === 'Wrong email or password'
          ? e.message
          : 'Cannot reach the server. Check Wi-Fi and backend.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <View style={styles.screen}>
      <Text style={styles.title}>Giant Wheel</Text>
      <Text style={styles.subtitle}>SPIN • PLAY • WIN</Text>

      <TextInput
        style={styles.input}
        placeholder="Email"
        placeholderTextColor="#8b80a8"
        autoCapitalize="none"
        keyboardType="email-address"
        value={email}
        onChangeText={setEmail}
      />
      <TextInput
        style={styles.input}
        placeholder="Password"
        placeholderTextColor="#8b80a8"
        secureTextEntry
        value={password}
        onChangeText={setPassword}
      />

      {error ? <Text style={styles.error}>{error}</Text> : null}

      <Pressable style={styles.button} onPress={handleLogin} disabled={loading}>
        <Text style={styles.buttonText}>
          {loading ? 'Please wait...' : 'Login'}
        </Text>
      </Pressable>
    </View>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, justifyContent: 'center', padding: 24, backgroundColor: '#100820' },
  title: { color: '#fbbf24', fontSize: 38, fontWeight: 'bold', textAlign: 'center' },
  subtitle: { color: '#ffffff', textAlign: 'center', marginBottom: 36 },
  input: {
    backgroundColor: '#1b1030', color: '#ffffff', borderRadius: 12,
    padding: 16, marginBottom: 14,
  },
  error: { color: '#f87171', marginBottom: 12, textAlign: 'center' },
  button: { backgroundColor: '#7c3aed', borderRadius: 12, padding: 16 },
  buttonText: { color: '#ffffff', fontWeight: 'bold', textAlign: 'center' },
})