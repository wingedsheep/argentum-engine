import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it } from 'vitest'
import { ActionMenu } from '@/components/ui/ActionMenu'
import { useGameStore } from '@/store/gameStore'
import { mergeResult } from '@/store/slices/ui/pipelinePhases'
import { entityId, type ClientCard, type ClientGameState, type LegalActionInfo } from '@/types'
import { buildActionOptions, costFieldsFor, handCostRange, playCostRange, playLadderOptions } from './actionOptions'

/**
 * A card in hand, as far as `buildActionOptions` cares: a name, a printed cost, and its types.
 * The rest of `ClientCard` is board state the option list never reads.
 */
const card = (manaCost: string, extra: Partial<ClientCard> = {}): ClientCard =>
  ({ name: 'Test Card', manaCost, cardTypes: [], ...extra }) as unknown as ClientCard

/** A server legal action, with only the fields the option list reads. */
const action = (fields: Record<string, unknown>): LegalActionInfo =>
  ({
    action: { type: 'CastSpell' },
    actionType: 'CastSpell',
    description: 'Cast Test Card',
    ...fields,
  }) as unknown as LegalActionInfo

describe('costFieldsFor', () => {
  it('turns a convoke floor into a reduced-to cost and names what it costs to get there', () => {
    // Sun-Dappled Celebrant {4}{W}{W} with two white bodies: the server sends both ends.
    const fields = costFieldsFor(
      action({ manaCostString: '{4}{W}{W}', minimumManaCostString: '{4}', hasConvoke: true }),
      '{4}{W}{W}',
    )
    expect(fields.manaCost).toBe('{4}{W}{W}')
    expect(fields.manaCostReducedTo).toBe('{4}')
    expect(fields.hint).toContain('convoke')
  })

  it('names delve, harmonize, waterbend and improvise rather than saying "reduced" generically', () => {
    const floorFields = (extra: Record<string, unknown>) =>
      costFieldsFor(action({ manaCostString: '{5}{U}', minimumManaCostString: '{2}{U}', ...extra }), null)
    expect(floorFields({ hasDelve: true }).hint).toContain('delve')
    expect(floorFields({ hasHarmonize: true }).hint).toContain('harmonize')
    expect(floorFields({ hasTapForGeneric: true, tapForGenericLabel: 'waterbend' }).hint).toContain('waterbend')
    // The two tap-for-generic keywords share one carrier, so the label is what distinguishes them.
    expect(floorFields({ hasTapForGeneric: true, tapForGenericLabel: 'improvise' }).hint).toContain('improvise')
  })

  it('emerge prices its candidates, and the best of them wins over any generic floor', () => {
    // Emerge (CR 702.119a): the reduction depends on WHICH creature is sacrificed, so the server
    // sends one cost per candidate instead of a single floor.
    const fields = costFieldsFor(
      action({
        action: { type: 'CastSpell', alternativeCostType: 'EMERGE' },
        manaCostString: '{5}{U}',
        additionalCostInfo: { costAfterSacrifice: { a: '{3}{U}', b: '{2}{U}' } },
      }),
      null,
    )
    expect(fields.manaCostReducedTo).toBe('{2}{U}')
    expect(fields.hint).toContain('sacrifice')
  })

  it('a floor equal to the cost is not a reduction', () => {
    const fields = costFieldsFor(
      action({ manaCostString: '{2}{G}', minimumManaCostString: '{2}{G}', hasConvoke: true }),
      null,
    )
    expect(fields.manaCostReducedTo).toBeUndefined()
  })

  it('an explicit free cast shows {0} instead of falling back to the printed cost', () => {
    // A Weftwalking-style permission sends manaCostString: "" — a real price, not a missing one.
    expect(costFieldsFor(action({ manaCostString: '' }), '{6}{R}').manaCost).toBe('{0}')
    // A genuinely absent cost still falls back.
    expect(costFieldsFor(action({}), '{6}{R}').manaCost).toBe('{6}{R}')
  })
})

describe('handCostRange', () => {
  it("falls back to the server's current price only when nothing that plays the card is offered", () => {
    const council = card('{4}{G}', { castCost: '{3}{G}' })
    expect(handCostRange(council, [])).toMatchObject({ low: '{3}{G}', high: '{3}{G}', isRange: false })
    const offered = buildActionOptions(council, [action({ manaCostString: '{2}{G}' })])
    expect(handCostRange(council, offered)?.low).toBe('{2}{G}')
    expect(handCostRange(card('{4}{G}'), [])).toBeNull()
  })
})

describe('playCostRange', () => {
  it('a plain spell with one price is not a range', () => {
    const range = playCostRange(buildActionOptions(card('{2}{G}'), [action({ manaCostString: '{2}{G}' })]))
    expect(range).toMatchObject({ low: '{2}{G}', high: '{2}{G}', isRange: false, optionCount: 1 })
  })

  it('spans both faces of an adventure card', () => {
    // Bumbleflower's Sharepot — creature face {1}{G}, adventure face {G}. The old badge showed
    // whichever CastSpell the enumerator happened to emit first.
    const range = playCostRange(buildActionOptions(card('{1}{G}'), [
      action({ manaCostString: '{1}{G}', description: 'Cast Bumbleflower\'s Sharepot' }),
      action({ manaCostString: '{G}', description: 'Cast Sharepot (Adventure)' }),
    ]))
    expect(range).toMatchObject({ low: '{G}', high: '{1}{G}', isRange: true, optionCount: 2 })
  })

  it('two faces at the same mana value are still two prices', () => {
    // Questing Druid // Seek the Beast — {1}{G} as a creature, {1}{R} as its adventure. Comparing
    // mana values alone would call these one price and silently drop a face.
    const range = playCostRange(buildActionOptions(card('{1}{G}'), [
      action({ manaCostString: '{1}{G}', description: 'Cast Questing Druid' }),
      action({ manaCostString: '{1}{R}', description: 'Cast Seek the Beast (Adventure)' }),
    ]))
    expect(range).toMatchObject({ low: '{1}{G}', high: '{1}{R}', isRange: true, optionCount: 2 })
  })

  it('a kicker widens the top of the range, not the bottom', () => {
    const range = playCostRange(buildActionOptions(card('{1}{G}'), [
      action({ manaCostString: '{1}{G}' }),
      action({ actionType: 'CastWithKicker', manaCostString: '{4}{G}', description: 'Cast (Kicked)' }),
    ]))
    expect(range).toMatchObject({ low: '{1}{G}', high: '{4}{G}', isRange: true })
  })

  it('every kicker variant the server offers becomes its own option ("Kicker {G} and/or {1}{U}")', () => {
    const options = buildActionOptions(card('{1}{C}'), [
      action({ manaCostString: '{1}{C}' }),
      action({ actionType: 'CastWithKicker', manaCostString: '{1}{C}{G}', description: 'Cast (Kicked {G})' }),
      action({ actionType: 'CastWithKicker', manaCostString: '{2}{C}{U}', description: 'Cast (Kicked {1}{U})' }),
      action({ actionType: 'CastWithKicker', manaCostString: '{2}{C}{G}{U}', description: 'Cast (Kicked {G} + {1}{U})' }),
    ])
    const kicked = options.filter((o) => o.actionType === 'castWithKicker')
    expect(kicked.map((o) => o.label)).toEqual(['Cast (Kicked {G})', 'Cast (Kicked {1}{U})', 'Cast (Kicked {G} + {1}{U})'])
    expect(new Set(kicked.map((o) => o.key)).size).toBe(3)
    expect(playCostRange(options)).toMatchObject({ low: '{1}{C}', high: '{2}{C}{G}{U}', isRange: true })
  })

  it('a convoke floor opens a range on a card with only one cast option', () => {
    const range = playCostRange(buildActionOptions(card('{4}{W}{W}'), [
      action({ manaCostString: '{4}{W}{W}', minimumManaCostString: '{4}', hasConvoke: true }),
    ]))
    // The top end is what the cast asks for before the player taps anything.
    expect(range).toMatchObject({ low: '{4}', high: '{4}{W}{W}', isRange: true })
  })

  it('cycling does not widen the range — it is what you do instead of playing the card', () => {
    // A {5}{W} creature with cycling {1} must not read as a "{1} to {5}{W}" spell.
    const range = playCostRange(buildActionOptions(card('{5}{W}'), [
      action({ manaCostString: '{5}{W}' }),
      action({ action: { type: 'CycleCard' }, actionType: 'CycleCard', manaCostString: '{1}' }),
    ]))
    expect(range).toMatchObject({ low: '{5}{W}', high: '{5}{W}', isRange: false, optionCount: 1 })
  })

  it('morph counts as a way to play the card', () => {
    const range = playCostRange(buildActionOptions(card('{5}{G}'), [
      action({ manaCostString: '{5}{G}' }),
      action({ actionType: 'CastFaceDown', manaCostString: '{3}' }),
    ]))
    expect(range).toMatchObject({ low: '{3}', high: '{5}{G}', isRange: true })
  })

  it('reports whether any way to play it is affordable', () => {
    const options = buildActionOptions(card('{1}{G}'), [
      action({ manaCostString: '{1}{G}', isAffordable: false }),
      action({ actionType: 'CastWithKicker', manaCostString: '{4}{G}', isAffordable: false, description: 'Cast (Kicked)' }),
    ])
    expect(playCostRange(options)?.anyAffordable).toBe(false)
    expect(playCostRange(buildActionOptions(card('{1}{G}'), [action({ manaCostString: '{1}{G}' })]))?.anyAffordable).toBe(true)
  })

  it('a land drop has no price, so there is no range to show', () => {
    const range = playCostRange(buildActionOptions(
      card('', { cardTypes: ['LAND'] } as Partial<ClientCard>),
      [action({ action: { type: 'PlayLand' }, actionType: 'PlayLand' })],
    ))
    expect(range).toBeNull()
  })

  it('no actions at all means no range', () => {
    expect(playCostRange([])).toBeNull()
  })
})

describe('buildActionOptions — modal double-faced lands', () => {
  const pathwayCard = card('', { name: 'Riverglide Pathway', cardTypes: ['LAND'] } as Partial<ClientCard>)

  it('lists one entry per land face, labelled by the face rather than by the card', () => {
    // CR 712.12: the server sends one PlayLand per land face, each described by the face it plays.
    // `cardInfo.name` is the front face's name for both, so the descriptions are the only thing
    // telling them apart — a `find` here would silently drop the back face.
    const options = buildActionOptions(pathwayCard, [
      action({
        action: { type: 'PlayLand' },
        actionType: 'PlayLand',
        description: 'Play Riverglide Pathway',
      }),
      action({
        action: { type: 'PlayLand', asBackFace: true },
        actionType: 'PlayLand',
        description: 'Play Lavaglide Pathway',
      }),
    ])
    expect(options.map((o) => o.label)).toEqual([
      'Play Riverglide Pathway',
      'Play Lavaglide Pathway',
    ])
    expect(options.map((o) => o.key)).toEqual(['playLand', 'playLand-1'])
    expect(options.every((o) => o.actionType === 'playLand')).toBe(true)
  })

  it('an ordinary land still reads "Play <card name>"', () => {
    const options = buildActionOptions(
      card('', { name: 'Island', cardTypes: ['LAND'] } as Partial<ClientCard>),
      [action({ action: { type: 'PlayLand' }, actionType: 'PlayLand', description: 'Play Island' })],
    )
    expect(options.map((o) => o.label)).toEqual(['Play Island'])
  })
})

describe('buildActionOptions — spell-front // land-back modal DFCs', () => {
  // Pinnacle Monk {3}{R}{R} // Mystic Peak (MH3): cast the creature, or play the land.
  const pinnacleMonk = card('{3}{R}{R}', {
    name: 'Pinnacle Monk',
    typeLine: 'Creature — Djinn Monk',
    cardTypes: ['CREATURE'],
    backFaceName: 'Mystic Peak',
    backFaceTypeLine: 'Land',
  } as Partial<ClientCard>)
  const castMonk = action({ description: 'Cast Pinnacle Monk', manaCostString: '{3}{R}{R}' })
  const playPeak = action({
    action: { type: 'PlayLand', asBackFace: true },
    actionType: 'PlayLand',
    description: 'Play Mystic Peak',
  })

  it('names each option after its own face and says which side of the card it is', () => {
    const options = buildActionOptions(pinnacleMonk, [castMonk, playPeak])
    expect(options.map((o) => [o.label, o.face, o.faceHint])).toEqual([
      ['Cast Pinnacle Monk', 'front', 'Front face — Creature — Djinn Monk'],
      ['Play Mystic Peak', 'back', 'Back face — Land'],
    ])
  })

  it('a lone back-face land play is "Play Mystic Peak", never "Play Pinnacle Monk"', () => {
    // The front is unaffordable, so the server sends only the land play. It used to borrow the
    // card's (front) name, which read as playing the creature as a land.
    const options = buildActionOptions(pinnacleMonk, [playPeak])
    expect(options.map((o) => [o.label, o.isAvailable, o.face])).toEqual([
      ['Cast Pinnacle Monk', false, 'front'],
      ['Play Mystic Peak', true, 'back'],
    ])
  })

  it('a card offering no back face gets no face tags', () => {
    const options = buildActionOptions(pinnacleMonk, [castMonk])
    expect(options.map((o) => [o.label, o.face, o.faceHint])).toEqual([['Cast Pinnacle Monk', undefined, undefined]])
  })
})

describe('buildActionOptions — modal DFCs castable as either face', () => {
  it('puts each cast under the face the server says it casts', () => {
    const mila = card('{1}{W}{W}', {
      name: 'Mila, Crafty Companion',
      typeLine: 'Legendary Creature — Fox',
      backFaceName: 'Lukka, Wayward Bonder',
      backFaceTypeLine: 'Legendary Planeswalker — Lukka',
    } as Partial<ClientCard>)
    const options = buildActionOptions(mila, [
      action({ actionType: 'CastModalBackFace', description: 'Cast Lukka, Wayward Bonder', manaCostString: '{4}{R}{R}', castsTransformed: true }),
      action({ description: 'Cast Mila, Crafty Companion', manaCostString: '{1}{W}{W}', isAffordable: false }),
    ])
    expect(options.map((o) => [o.label, o.face, o.isAvailable])).toEqual([
      ['Cast Lukka, Wayward Bonder', 'back', true],
      ['Cast Mila, Crafty Companion', 'front', false],
    ])
  })
})

describe('buildActionOptions — casting a single face', () => {
  it('a prepare-spell copy is labelled and priced by the face it casts, not by the creature', () => {
    // The exiled copy of Bloodline Recollector casts its prepare spell (faceIndex 0). The server
    // names and prices that face; the card itself still reads as the {1}{B} creature.
    const options = buildActionOptions(
      card('{1}{B}', { name: 'Bloodline Recollector' } as Partial<ClientCard>),
      [action({
        action: { type: 'CastSpell', faceIndex: 0 },
        description: 'Cast Ancestral Craving',
        manaCostString: '{B}',
      })],
    )
    expect(options.map((o) => [o.label, o.manaCost])).toEqual([['Cast Ancestral Craving', '{B}']])
  })

  it('an ordinary cast still reads "Cast <card name>"', () => {
    const options = buildActionOptions(
      card('{1}{B}', { name: 'Leech Collector' } as Partial<ClientCard>),
      [action({ action: { type: 'CastSpell', faceIndex: null }, description: 'Cast Leech Collector' })],
    )
    expect(options.map((o) => o.label)).toEqual(['Cast Leech Collector'])
  })

  it('a disturb cast is named after the back face it casts, and says it is disturb', () => {
    // Mischievous Catgeist lies in the graveyard front face up, but disturb puts Catlike Curiosity
    // on the stack (CR 712.8c). It used to read "Cast Mischievous Catgeist" over a back-face hint.
    const catgeist = card('{1}{U}', {
      name: 'Mischievous Catgeist',
      typeLine: 'Creature — Cat Spirit',
      backFaceName: 'Catlike Curiosity',
      backFaceTypeLine: 'Enchantment — Aura',
    } as Partial<ClientCard>)
    const options = buildActionOptions(catgeist, [action({
      actionType: 'CastWithDisturb',
      description: 'Cast Catlike Curiosity (Disturb)',
      manaCostString: '{2}{U}',
      castsTransformed: true,
    })])
    expect(options.map((o) => [o.label, o.manaCost, o.face, o.faceHint])).toEqual([
      ['Cast Catlike Curiosity (Disturb)', '{2}{U}', 'back', 'Back face — Enchantment — Aura'],
    ])
  })

  it('a lone graveyard keyword cast names its mechanic', () => {
    const options = buildActionOptions(
      card('{R}', { name: 'Faithless Looting' } as Partial<ClientCard>),
      [action({ actionType: 'CastWithFlashback', description: 'Cast Faithless Looting (Flashback)' })],
    )
    expect(options.map((o) => o.label)).toEqual(['Cast Faithless Looting (Flashback)'])
  })
})

describe('playLadderOptions', () => {
  it('lists cycling alongside the cast, even though cycling stays out of the range', () => {
    const options = buildActionOptions(card('{5}{W}'), [
      action({ manaCostString: '{5}{W}' }),
      action({ action: { type: 'CycleCard' }, actionType: 'CycleCard', manaCostString: '{1}' }),
    ])
    expect(playLadderOptions(options).map((o) => o.actionType)).toEqual(['cast', 'cycle'])
  })

  it('offers each cycling ability a card holds — printed and granted in hand (Rhet-Tomb Mystic)', () => {
    const options = buildActionOptions(card('{5}{U}'), [
      action({ manaCostString: '{5}{U}' }),
      action({ action: { type: 'CycleCard' }, actionType: 'CycleCard', manaCostString: '{2}' }),
      action({ action: { type: 'CycleCard', grantedBy: 'mystic' }, actionType: 'CycleCard', manaCostString: '{1}{U}' }),
    ])
    const cycles = playLadderOptions(options).filter((o) => o.actionType === 'cycle')
    expect(cycles.map((o) => o.manaCost)).toEqual(['{2}', '{1}{U}'])
    expect(new Set(cycles.map((o) => o.key)).size).toBe(2)
  })

  it('names the non-mana cost of a cycle, and shows no mana price for it', () => {
    const options = buildActionOptions(card('{3}{B}{B}'), [
      action({
        action: { type: 'CycleCard' }, actionType: 'CycleCard',
        additionalCostInfo: { description: 'Pay 2 life', costType: 'PayLife' },
      }),
    ])
    const cycle = options.find((o) => o.actionType === 'cycle')
    expect(cycle?.hint).toBe('Pay 2 life')
    expect(cycle?.manaCost).toBeNull()
  })

  it('offers each typecycling ability a card prints, labelled by its land type (Igneous Pouncer)', () => {
    const options = buildActionOptions(card('{4}{B}{R}'), [
      action({ manaCostString: '{4}{B}{R}' }),
      action({ action: { type: 'TypecycleCard', variantIndex: 0 }, actionType: 'TypecycleCard', description: 'Swampcycling Igneous Pouncer', manaCostString: '{2}' }),
      action({ action: { type: 'TypecycleCard', variantIndex: 1 }, actionType: 'TypecycleCard', description: 'Mountaincycling Igneous Pouncer', manaCostString: '{2}' }),
    ])
    const cycles = playLadderOptions(options).filter((o) => o.actionType === 'cycle')
    expect(cycles.map((o) => o.label)).toEqual(['Swampcycling Igneous Pouncer', 'Mountaincycling Igneous Pouncer'])
    expect(new Set(cycles.map((o) => o.key)).size).toBe(2)
  })

  it('leaves a battlefield permanent\'s activated abilities off the "ways to play" list', () => {
    // Hovering a creature on the battlefield: its {2} tap ability is not a way to play the card, and
    // would read as a price for casting it.
    const options = buildActionOptions(card('{1}{G}'), [
      action({ action: { type: 'ActivateAbility' }, actionType: 'ActivateAbility', manaCostString: '{2}', description: 'Draw a card' }),
    ])
    expect(playLadderOptions(options)).toEqual([])
  })

  it('drops costless rows so a land drop never reads as a price', () => {
    const options = buildActionOptions(
      card('', { cardTypes: ['LAND'] } as Partial<ClientCard>),
      [action({ action: { type: 'PlayLand' }, actionType: 'PlayLand' })],
    )
    expect(playLadderOptions(options)).toEqual([])
  })
})

describe('buildActionOptions — keyword alternative costs (evoke, impending)', () => {
  const mulldrifter = card('{4}{U}', { name: 'Mulldrifter', evoke: { cost: '{2}{U}' } } as Partial<ClientCard>)

  it('offers the evoke price next to the printed one when only evoke is affordable', () => {
    // The server enumerates only the casts it can pay for, so an unaffordable hard cast arrives as
    // nothing at all. Before this, that left one option and the drag-to-play path fired it — you
    // evoked a Mulldrifter you meant to hard-cast, and sacrificed it, without being asked.
    const options = buildActionOptions(mulldrifter, [
      action({
        action: { type: 'CastSpell', alternativeCostType: 'EVOKE' },
        actionType: 'CastWithAlternativeCost',
        description: 'Evoke Mulldrifter ({2}{U})',
        manaCostString: '{2}{U}',
      }),
    ])
    expect(options.map((o) => o.key)).toEqual(['cast', 'evoke'])
    expect(options[0]).toMatchObject({ label: 'Cast Mulldrifter', manaCost: '{4}{U}', isAvailable: false, action: null })
    expect(options[1]).toMatchObject({ label: 'Evoke Mulldrifter', manaCost: '{2}{U}', isAvailable: true })
    expect(options[1]!.hint).toContain('sacrificed')
  })

  it('offers the evoke price grayed out when only the hard cast is affordable', () => {
    // The other direction: seven lands and no evoke action enumerated (it is affordable too, but a
    // server that omits it must not cost the player the choice).
    const options = buildActionOptions(mulldrifter, [
      action({ manaCostString: '{4}{U}' }),
    ])
    expect(options.map((o) => o.key)).toEqual(['cast', 'evoke'])
    expect(options[0]).toMatchObject({ isAvailable: true })
    expect(options[1]).toMatchObject({ label: 'Evoke Mulldrifter', manaCost: '{2}{U}', isAvailable: false, action: null })
  })

  it('wires both cast actions to their own option when the player can afford either', () => {
    const options = buildActionOptions(mulldrifter, [
      action({ manaCostString: '{4}{U}' }),
      action({
        action: { type: 'CastSpell', alternativeCostType: 'EVOKE' },
        actionType: 'CastWithAlternativeCost',
        description: 'Evoke Mulldrifter ({2}{U})',
        manaCostString: '{2}{U}',
      }),
    ])
    expect(options.map((o) => o.key)).toEqual(['cast', 'evoke'])
    expect(options.every((o) => o.isAvailable && o.action !== null)).toBe(true)
  })

  it('names a non-mana evoke cost in the hint instead of letting {0} stand alone (Endurance)', () => {
    const endurance = card('{1}{G}{G}', {
      name: 'Endurance',
      evoke: { cost: '', additionalCostDescription: 'Exile a green card from your hand' },
    } as Partial<ClientCard>)
    const options = buildActionOptions(endurance, [action({ manaCostString: '{1}{G}{G}' })])
    expect(options.map((o) => o.key)).toEqual(['cast', 'evoke'])
    expect(options[1]).toMatchObject({ label: 'Evoke Endurance', manaCost: '{0}', isAvailable: false })
    expect(options[1]!.hint).toBe('exile a green card from your hand — sacrificed as it enters')
  })

  it('still pairs impending with the printed cost, keeping its time-counter glyph', () => {
    const overlord = card('{5}{W}{W}', {
      name: 'Overlord of the Mistmoors',
      impending: { cost: '{2}{W}{W}', time: 4 },
    } as Partial<ClientCard>)
    const options = buildActionOptions(overlord, [
      action({
        action: { type: 'CastSpell', alternativeCostType: 'IMPENDING' },
        actionType: 'CastWithAlternativeCost',
        description: 'Impending Overlord of the Mistmoors ({2}{W}{W})',
        manaCostString: '{2}{W}{W}',
      }),
    ])
    expect(options.map((o) => o.key)).toEqual(['cast', 'impending'])
    expect(options[1]).toMatchObject({ label: 'Cast for Impending', manaCost: '{2}{W}{W}', impendingTime: 4 })
  })

  it('keeps any further cost variant the server offered alongside the pair', () => {
    const options = buildActionOptions(mulldrifter, [
      action({ manaCostString: '{4}{U}' }),
      action({
        action: { type: 'CastSpell', alternativeCostType: 'EVOKE' },
        actionType: 'CastWithAlternativeCost',
        description: 'Evoke Mulldrifter ({2}{U})',
        manaCostString: '{2}{U}',
      }),
      action({
        action: { type: 'CastSpell', alternativeCostType: 'GRANTED' },
        actionType: 'CastWithAlternativeCost',
        description: 'Cast Mulldrifter (Omniscience)',
        manaCostString: '{0}',
      }),
    ])
    expect(options.map((o) => o.key)).toEqual(['cast', 'evoke', 'cast-extra-0'])
  })
})


describe('buildActionOptions — bestow', () => {
  const creature = card('{1}{G}', { name: 'Test Bestow', bestow: { cost: '{3}{G}' } })
  const normal = action({ manaCostString: '{1}{G}' })
  const bestow = action({
    action: { type: 'CastSpell', alternativeCostType: 'BESTOW', useAlternativeCost: true },
    actionType: 'CastWithAlternativeCost',
    manaCostString: '{3}{G}',
    validTargets: [{ targetId: 'creature' }],
  })

  it.each([
    { actions: [normal], enabled: [true, false] },
    { actions: [bestow], enabled: [false, true] },
    { actions: [normal, bestow], enabled: [true, true] },
  ])('shows both prices and follows server availability: $enabled', ({ actions, enabled }) => {
    const options = buildActionOptions(creature, actions)
    expect(options.map(o => o.key)).toEqual(['cast', 'bestow'])
    expect(options.map(o => o.isAvailable)).toEqual(enabled)
    expect(options[1]).toMatchObject({ label: 'Bestow Test Bestow', manaCost: '{3}{G}' })
    expect(options[1]!.hint).toContain('Aura')
    if (enabled[1]) expect(options[1]!.action).toBe(bestow)
    else expect(options[1]!.action).toBeNull()
  })

  it('shows the nonmana payment even when bestow is unavailable', () => {
    const options = buildActionOptions(card('{1}{G}', {
      bestow: { cost: '{G}', additionalCostDescription: 'Pay 2 life' },
    }), [normal])
    expect(options[1]).toMatchObject({ manaCost: '{G}', isAvailable: false, action: null })
    expect(options[1]!.hint).toContain('Pay 2 life')
  })
})

describe('buildActionOptions — mutate', () => {
  const creature = card('{3}{G}', { name: 'Test Mutate', mutate: '{1}{G}{G}' })
  const normal = action({ manaCostString: '{3}{G}' })
  const mutate = action({
    action: { type: 'CastSpell', alternativeCostType: 'MUTATE', useAlternativeCost: true },
    actionType: 'CastWithAlternativeCost',
    manaCostString: '{1}{G}{G}',
    validTargets: [{ targetId: 'creature' }],
  })

  it.each([
    { actions: [normal], enabled: [true, false] },
    { actions: [mutate], enabled: [false, true] },
    { actions: [normal, mutate], enabled: [true, true] },
  ])('shows both prices and follows server availability: $enabled', ({ actions, enabled }) => {
    const options = buildActionOptions(creature, actions)
    expect(options.map(o => o.key)).toEqual(['cast', 'mutate'])
    expect(options.map(o => o.isAvailable)).toEqual(enabled)
    expect(options[1]).toMatchObject({ label: 'Mutate Test Mutate', manaCost: '{1}{G}{G}' })
    if (enabled[1]) expect(options[1]!.action).toBe(mutate)
    else expect(options[1]!.action).toBeNull()
  })
})

describe('graveyard cast options', () => {
  it('keeps the life payment on a lone cast and alongside a keyword alternative', () => {
    const permission = action({ sourceZone: 'GRAVEYARD', description: 'Cast Test Card (pay 1 life)' })
    for (const spell of [card('{R}'), card('{R}', { evoke: { cost: '{R}' } })]) {
      const normal = buildActionOptions(spell, [permission]).find(o => o.action === permission)
      expect(normal?.label).toBe('Cast Test Card (pay 1 life)')
    }
  })

  it.each(['Flashback', 'Harmonize'])('shows both kicked %s totals and targets the chosen offer', (keyword) => {
    const playerId = entityId('p1')
    const opponent = entityId('p2')
    const spell = card('{R}', { id: entityId('spell') })
    const gameState = { players: [{ playerId: opponent }], cards: { [spell.id]: spell } } as unknown as ClientGameState
    const kicked = (cost: string, total: string, isAffordable: boolean): LegalActionInfo => ({
      actionType: 'CastWithKicker', sourceZone: 'GRAVEYARD', isAffordable, manaCostString: total,
      description: `Cast Test Card (${keyword} ${cost}) (Kicked)`,
      requiresTargets: true, validTargets: [opponent],
      action: {
        type: 'CastSpell', playerId, cardId: spell.id, declaredCostSlot: 'KICKED',
        useAlternativeCost: true, alternativeCostType: keyword.toUpperCase(),
        ...(keyword === 'Flashback' ? { flashbackAbility: { cost } } : { harmonizeAbility: { cost } }),
      },
    })
    const cheap = kicked('{R}', '{4}{R}', true)
    const legalActions = [cheap, kicked('{2}{R}', '{6}{R}', false)]
    const initial = useGameStore.getInitialState()
    const { gameState: previous, legalActions: previousActions, selectedCardId } = initial
    try {
      Object.assign(initial, { gameState, legalActions, selectedCardId: spell.id })
      const html = renderToStaticMarkup(createElement(ActionMenu))
      const rows = html.match(/<button[^>]*>.*?<\/button>/gs) ?? []
      expect(rows[0]).toContain(keyword)
      expect(rows[0]).toMatch(/Total.*alt="\{4\}".*alt="\{R\}"/s)
      expect(rows[0]).not.toContain('disabled')
      expect(rows[1]).toContain('disabled')
      expect(rows[1]).toMatch(/Total.*alt="\{6\}".*alt="\{R\}"/s)
    } finally {
      Object.assign(initial, { gameState: previous, legalActions: previousActions, selectedCardId })
    }
    const selected = buildActionOptions(spell, legalActions).find(o => o.isAvailable)!.action!
    const aimed = mergeResult(selected.action, selected, { type: 'targeting', selectedTargets: [opponent] }, gameState)
    expect(aimed).toEqual({ ...cheap.action, targets: [{ type: 'Player', playerId: opponent }] })
  })
})

describe('Fuse cast options', () => {
  const split = card('', { name: 'Wear // Tear', cardTypes: ['INSTANT'] })
  const fused = action({
    action: { type: 'CastSpell', castFused: true },
    description: 'Cast Wear // Tear (fused)', manaCostString: '{1}{R}{W}',
  })
  it('keeps the fused label and combined cost when it is the only offered cast', () => {
    const option = buildActionOptions(split, [fused])[0]!
    expect(option.label).toBe('Cast Wear // Tear (fused)')
    expect(option.manaCost).toBe('{1}{R}{W}')
    expect(option.action?.action).toEqual({ type: 'CastSpell', castFused: true })
  })
  it('shows both halves and the fused option using the server descriptions', () => {
    const options = buildActionOptions(split, [
      action({ action: { type: 'CastSpell', faceIndex: 0 }, description: 'Cast Wear', manaCostString: '{1}{R}' }),
      action({ action: { type: 'CastSpell', faceIndex: 1 }, description: 'Cast Tear', manaCostString: '{W}' }), fused,
    ])
    expect(options.filter((o) => o.actionType === 'cast').map((o) => o.label)).toEqual(['Cast Wear', 'Cast Tear', 'Cast Wear // Tear (fused)'])
  })
})

describe('an ability that would do nothing right now', () => {
  it('stays clickable, and is marked with the server\'s reason (Figure of Fable)', () => {
    const options = buildActionOptions(card('{G/W}', { cardTypes: ['CREATURE'] }), [
      action({
        action: { type: 'ActivateAbility' },
        actionType: 'ActivateAbility',
        description: 'Become a Soldier',
        inertReason: "Does nothing right now: this isn't a Scout",
      }),
    ])
    expect(options[0]).toMatchObject({
      isAvailable: true,
      inert: true,
      hint: "Does nothing right now: this isn't a Scout",
    })
  })
})
