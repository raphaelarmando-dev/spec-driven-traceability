import { render } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import Radar from './Radar.tsx'

describe('Radar', () => {
  it('[REQ-002/AC-4] each blip lights up at the moment the beam reaches it', () => {
    const { container } = render(<Radar />)
    const period = parseFloat(container.querySelector<SVGElement>('.radar__sweep')!.style.animationDuration)
    const blips = [...container.querySelectorAll<SVGElement>('.radar__blip')]

    expect(blips.length).toBeGreaterThan(0)
    for (const blip of blips) {
      // Instante em que a borda da frente (começa em 45°) chega ao ângulo do ponto
      const angle = Number(blip.dataset.angle)
      const passesAt = (((angle - 45 + 360) % 360) / 360) * period
      const delay = parseFloat(blip.style.animationDelay)

      expect(delay).toBeLessThanOrEqual(0)
      expect((delay + period) % period).toBeCloseTo(passesAt % period)
      expect(parseFloat(blip.style.animationDuration)).toBe(period)
    }
  })
})
