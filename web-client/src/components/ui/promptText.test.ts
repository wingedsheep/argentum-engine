import { describe, expect, it } from 'vitest'
import { choiceHeading, noPicksLabel, progressLabel } from './promptText'

describe('progressLabel', () => {
  it('names an exact count, a range and an optional pick', () => {
    expect(progressLabel(0, 2, 2)).toBe('0 of 2')
    expect(progressLabel(1, 1, 3)).toBe('1 of 1–3')
    expect(progressLabel(0, 0, 3)).toBe('0 of up to 3')
  })
})

describe('noPicksLabel', () => {
  it('says where the unpicked cards go', () => {
    expect(noPicksLabel(undefined, 'Put on top', 2)).toBe('Put all on top')
    expect(noPicksLabel(undefined, 'Leave in graveyard', 3)).toBe('Leave all in graveyard')
    expect(noPicksLabel(undefined, 'Pile 2', 3)).toBe('All: Pile 2')
    expect(noPicksLabel(undefined, 'Put on top', 1)).toBe('Put on top')
  })

  it("keeps the prompt's own wording, and falls back to Select None", () => {
    expect(noPicksLabel("Don't discard", 'Keep in hand', 2)).toBe("Don't discard")
    expect(noPicksLabel(undefined, undefined, 2)).toBe('Select None')
  })
})

describe('choiceHeading', () => {
  it('turns a target description into an instruction and leaves a full one alone', () => {
    expect(choiceHeading('target creature')).toBe('Choose target creature')
    expect(choiceHeading('Select a player')).toBe('Select a player')
  })
})
