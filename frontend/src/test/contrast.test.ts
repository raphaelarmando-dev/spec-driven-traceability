import { describe, expect, it } from 'vitest'
import { contrastRatio, readColorTokens } from './contrast'

describe('contrastRatio', () => {
  it('gives 21:1 for black on white, the WCAG maximum', () => {
    expect(contrastRatio('#000000', '#ffffff')).toBeCloseTo(21, 5)
  })

  it('gives 1:1 for the same color and ignores argument order', () => {
    expect(contrastRatio('#7d5cff', '#7d5cff')).toBe(1)
    expect(contrastRatio('#ffffff', '#767676')).toBeCloseTo(contrastRatio('#767676', '#ffffff'), 10)
  })

  it('matches the known value for #767676 on white (about 4.54:1)', () => {
    expect(contrastRatio('#767676', '#ffffff')).toBeCloseTo(4.54, 2)
  })

  it('rejects colors that are not #rrggbb', () => {
    expect(() => contrastRatio('red', '#ffffff')).toThrow('Cor inválida')
  })
})

describe('readColorTokens', () => {
  it('reads hex custom properties and skips other values', () => {
    const css = ':root { --a: #010203; --b: rgb(1 2 3); --c:#ABCDEF; }'
    expect(readColorTokens(css)).toEqual({ '--a': '#010203', '--c': '#ABCDEF' })
  })
})
