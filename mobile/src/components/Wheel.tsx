import { Animated, View } from 'react-native'
import Svg, { Circle, Path, Polygon } from 'react-native-svg'

export const COLORS = [
  '#a855f7', '#f59e0b', '#ef4444', '#22c55e',
  '#3b82f6', '#ec4899', '#14b8a6', '#f97316',
]

function point(angle: number) {
  const radians = ((angle - 90) * Math.PI) / 180
  return `${150 + 130 * Math.cos(radians)} ${150 + 130 * Math.sin(radians)}`
}

type Props = { weights: number[]; spin: Animated.Value }

export default function Wheel({ weights, spin }: Props) {
  const total = weights.reduce((sum, w) => sum + w, 0)
  const rotate = spin.interpolate({
    inputRange: [0, 360],
    outputRange: ['0deg', '360deg'],
  })
  let start = 0

  return (
    <View style={{ width: 300, height: 300 }}>
      <Animated.View style={{ transform: [{ rotate }] }}>
        <Svg width={300} height={300} viewBox="0 0 300 300">
          <Circle cx={150} cy={150} r={138} fill="#fbbf24" />
          <Circle cx={150} cy={150} r={130} fill="#2e2147" />
          {weights.map((weight, i) => {
            const angle = (weight / total) * 360
            const from = start
            start += angle
            const color = COLORS[i % COLORS.length]

            if (weights.length === 1) {
              return <Circle key={i} cx={150} cy={150} r={130} fill={color} />
            }

            const large = angle > 180 ? 1 : 0
            const d = `M 150 150 L ${point(from)} A 130 130 0 ${large} 1 ${point(start)} Z`
            return <Path key={i} d={d} fill={color} stroke="#ffffff" strokeWidth={1} />
          })}
          <Circle cx={150} cy={150} r={22} fill="#fbbf24" />
        </Svg>
      </Animated.View>

      {/* The pointer stays still while the wheel turns */}
      <Svg width={300} height={300} style={{ position: 'absolute' }}>
        <Polygon points="136,2 164,2 150,34" fill="#ffffff" />
      </Svg>
    </View>
  )
}