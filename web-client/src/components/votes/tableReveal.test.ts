import { expect, it } from 'vitest'
import { drawSteps, knownAfter } from './tableReveal'

it('always stops on what was drawn, and slows down on the way', () => {
  for (const [options, chosen] of [[2, 0], [3, 2], [20, 11]] as const) {
    const steps = drawSteps(options, chosen)
    expect(steps.at(-1)!.index).toBe(chosen)
    expect(steps.at(-1)!.at - steps.at(-2)!.at).toBeGreaterThan(steps[1]!.at)
    expect(steps.at(-1)!.at).toBeLessThan(4200)
  }
})

it('has the table wait until the light of a draw stops, and no longer than two seconds for a secret', () => {
  const steps = drawSteps(3, 1)
  expect(knownAfter({ id: 'a', kind: 'drawn', sourceName: null, options: ['2', '3', '4'], chosen: '3' })).toBe(steps.at(-1)?.at)
  expect(knownAfter({ id: 'b', kind: 'secret', sourceName: null, choices: [] })).toBeLessThan(2000)
})
