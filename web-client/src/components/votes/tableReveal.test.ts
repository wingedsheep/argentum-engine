import { expect, it } from 'vitest'
import { drawSteps } from './tableReveal'

it('always stops on what was drawn, and slows down on the way', () => {
  for (const [options, chosen] of [[2, 0], [3, 2], [20, 11]] as const) {
    const steps = drawSteps(options, chosen)
    expect(steps.at(-1)!.index).toBe(chosen)
    expect(steps.at(-1)!.at - steps.at(-2)!.at).toBeGreaterThan(steps[1]!.at)
    expect(steps.at(-1)!.at).toBeLessThan(4200)
  }
})
