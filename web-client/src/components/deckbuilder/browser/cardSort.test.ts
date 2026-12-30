import { describe, expect, it } from 'vitest'
import { compareNames } from './cardSort'

describe('compareNames', () => {
  it('puts names that open on a blank, a quote or a digit after Z', () => {
    expect(['_____ Goblin', 'Zombify', '+2 Mace', '"Lifetime" Pass Holder', 'Éomer of the Riddermark', 'Ancestral Recall'].sort(compareNames))
      .toEqual(['Ancestral Recall', 'Éomer of the Riddermark', 'Zombify', '_____ Goblin', '"Lifetime" Pass Holder', '+2 Mace'])
  })
})
