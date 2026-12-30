/**
 * Who leads a pasted list. Many sites export 100 cards with no commander marked; the lobby used to
 * call such a deck legal and still refuse to submit it, with no way to say which card leads it.
 */
import { describe, expect, it } from 'vitest'
import type { CardSummary } from '../../deckbuilder/cardFilter'
import { commanderOptions, effectiveCommanders, partnerOptions } from '../pasteCommanders'

const card = (name: string, colorIdentity: string[], extra: Partial<CardSummary> = {}): CardSummary =>
  ({ name, colorIdentity, supertypes: [], cardTypes: ['CREATURE'], subtypes: [], canBeCommander: false, ...extra }) as unknown as CardSummary

const CATALOG = [
  card('Hearthhull, the Worldseed', ['BLACK', 'RED', 'GREEN'], { canBeCommander: true, cardTypes: ['ARTIFACT'] }),
  card('Korvold, Fae-Cursed King', ['BLACK', 'RED', 'GREEN'], { canBeCommander: true }),
  card('Azusa, Lost but Seeking', ['GREEN'], { canBeCommander: true }),
  card('Putrefy', ['BLACK', 'GREEN'], { cardTypes: ['INSTANT'] }),
  card('Rakdos Charm', ['BLACK', 'RED'], { cardTypes: ['INSTANT'] }),
  card('Tymna the Weaver', ['WHITE', 'BLACK'], { canBeCommander: true, partnerAbilities: ['Partner'] }),
  card('Thrasios, Triton Hero', ['GREEN', 'BLUE'], { canBeCommander: true, partnerAbilities: ['Partner'] }),
]
const lookup = (name: string) => CATALOG.find((c) => c.name === name)
const LIST = {
  'Azusa, Lost but Seeking': 1, 'Korvold, Fae-Cursed King': 1, Putrefy: 1, 'Rakdos Charm': 1,
  'Hearthhull, the Worldseed': 1, 'Some Unimplemented Card': 1,
}

describe('commander options for a pasted list', () => {
  it('offers the legends whose colours cover the deck first, a Spacecraft among them', () => {
    expect(commanderOptions(LIST, lookup)).toEqual({
      covering: ['Hearthhull, the Worldseed', 'Korvold, Fae-Cursed King'],
      others: ['Azusa, Lost but Seeking'],
    })
  })

  it('offers only cards that can legally pair as the second commander', () => {
    const list = { ...LIST, 'Tymna the Weaver': 1, 'Thrasios, Triton Hero': 1 }
    expect(partnerOptions('Tymna the Weaver', list, lookup)).toEqual(['Thrasios, Triton Hero'])
    expect(partnerOptions('Korvold, Fae-Cursed King', list, lookup)).toEqual([])
  })
})

describe('the commander in force', () => {
  const picked = { over: [], names: ['Hearthhull, the Worldseed'] }

  it('is the pick, over what the text says', () => {
    expect(effectiveCommanders([], picked, LIST)).toEqual(['Hearthhull, the Worldseed'])
    const korvold = ['Korvold, Fae-Cursed King']
    expect(effectiveCommanders(korvold, { over: korvold, names: [] }, LIST)).toEqual([])
    expect(effectiveCommanders(korvold, null, LIST)).toEqual(korvold)
  })

  it('falls back to the text once the picked card is gone or another list names its own', () => {
    expect(effectiveCommanders([], picked, { Putrefy: 1 })).toEqual([])
    expect(effectiveCommanders(['Korvold, Fae-Cursed King'], picked, LIST)).toEqual(['Korvold, Fae-Cursed King'])
  })
})
