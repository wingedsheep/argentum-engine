import { describe, it, expect } from 'vitest'
import { computePhases, dropXCountPickerAtZero, enterPhase, mergeResult } from './pipelinePhases'
import type { LegalActionInfo } from '@/types/messages'
import type { PipelinePhase } from '../types'

/**
 * Minimal CastSpell LegalActionInfo factory — only the fields computePhases reads matter.
 */
function castAction(over: Record<string, unknown>): LegalActionInfo {
  return {
    actionType: 'CastSpellModal',
    description: 'Cast Test',
    action: { type: 'CastSpell', playerId: 'p1', cardId: 'c1' },
    ...over,
  } as unknown as LegalActionInfo
}

describe('computePhases — choose-N modal', () => {
  it('plain choose-N modal (Spree) runs only the modalModes phase', () => {
    const info = castAction({
      modalEnumeration: {
        chooseCount: 3,
        minChooseCount: 1,
        allowRepeat: true,
        modes: [],
      },
    })
    expect(computePhases(info)).toEqual([{ type: 'modalModes' }])
  })

  it('"choose both if you blight" modal (Pyrrhic Strike) also collects the blight target', () => {
    // The engine forces every mode on the blight variant but only unlocks the extra modes
    // once the submitted action carries blightTargets. The client must therefore run a
    // costPayment phase to pick the creature to blight — otherwise the action submits with
    // no blight and the engine rejects it ("Too many modes chosen").
    const info = castAction({
      modalEnumeration: {
        chooseCount: 2,
        minChooseCount: 2,
        allowRepeat: false,
        modes: [],
      },
      additionalCostInfo: {
        costType: 'Blight',
        description: 'creature to blight',
        validBlightTargets: ['fodder1'],
        blightAmount: 2,
      },
    })
    expect(computePhases(info)).toEqual([{ type: 'modalModes' }, { type: 'costPayment' }])
  })

  it('an entwined cast paid by sacrifice (Betrayal of Flesh) collects the lands after the modes', () => {
    // "Entwine—Sacrifice three lands" rides the declared cast variant; the engine rejects the
    // action unless it carries the sacrificed lands, so the modal path must run costPayment.
    const info = castAction({
      modalEnumeration: {
        chooseCount: 2,
        minChooseCount: 2,
        allowRepeat: false,
        modes: [],
      },
      additionalCostInfo: {
        costType: 'SacrificePermanent',
        description: 'Sacrifice three lands',
        validSacrificeTargets: ['land1', 'land2', 'land3', 'land4'],
        sacrificeCount: 3,
      },
    })
    expect(computePhases(info)).toEqual([{ type: 'modalModes' }, { type: 'costPayment' }])
  })

  it('a choose-N modal with an {X} cost (Profane Command) still announces X', () => {
    // CR 601.2b announces the modes first and the value of X second. Dropping the xSelection
    // phase cast the spell at X = 0 — every chosen mode read that 0 and did nothing.
    const info = castAction({
      manaCostString: '{X}{B}{B}',
      hasXCost: true,
      maxAffordableX: 4,
      modalEnumeration: {
        chooseCount: 2,
        minChooseCount: 2,
        allowRepeat: false,
        modes: [],
      },
    })
    expect(computePhases(info)).toEqual([{ type: 'modalModes' }, { type: 'xSelection' }])
  })
})

describe('computePhases — emerge sacrifice', () => {
  function emergeAction(): LegalActionInfo {
    return castAction({
      actionType: 'CastWithAlternativeCost',
      action: {
        type: 'CastSpell',
        playerId: 'p1',
        cardId: 'c1',
        useAlternativeCost: true,
        alternativeCostType: 'EMERGE',
      },
      manaCostString: '{5}{U}',
      additionalCostInfo: {
        costType: 'SacrificePermanent',
        description: 'a creature to sacrifice (its mana value reduces the emerge cost)',
        validSacrificeTargets: ['bear', 'ogre'],
        sacrificeCount: 1,
        costAfterSacrifice: { bear: '{3}{U}', ogre: '{U}' },
      },
      availableManaSources: [{ entityId: 'island', producesColors: ['U'] }],
    })
  }

  it('picks the sacrifice BEFORE manual mana-source selection, since it changes the cost owed', () => {
    // With auto-tap off the mana step would otherwise run first and price the cast against the
    // un-reduced emerge cost — the player would be asked to tap for {5}{U} and then discover the
    // sacrifice made it {U}.
    expect(computePhases(emergeAction(), { autoTapEnabled: false })).toEqual([
      { type: 'costPayment' },
      { type: 'manaSource' },
    ])
  })

  it('runs the sacrifice step exactly once when auto-tap handles the mana', () => {
    expect(computePhases(emergeAction(), { autoTapEnabled: true })).toEqual([
      { type: 'costPayment' },
    ])
  })
})

describe('computePhases — tap-for-generic (improvise / waterbend)', () => {
  function tapAction(): LegalActionInfo {
    return castAction({
      actionType: 'CastSpell',
      manaCostString: '{4}{U}',
      hasTapForGeneric: true,
      tapForGenericLabel: 'improvise',
      validTapForGenericPermanents: [{ entityId: 'rock', name: 'Arc Reactor', isCreature: false }],
      availableManaSources: [{ entityId: 'island', producesColors: ['U'] }],
    })
  }

  it('offers the tap step but leaves auto-tap alone', () => {
    // Improvise is grantable over a whole card type (Ironheart, Clever Champion gives every
    // noncreature spell you cast improvise), so forcing the manaSource phase the way delve and
    // convoke do would silently disable auto-tap for the rest of the game. The server applies the
    // taps and auto-solves the remainder, so the extra confirmation buys nothing.
    expect(computePhases(tapAction(), { autoTapEnabled: true })).toEqual([
      { type: 'tapForGeneric' },
    ])
  })

  it('still runs manual mana selection after the taps when auto-tap is off', () => {
    expect(computePhases(tapAction(), { autoTapEnabled: false })).toEqual([
      { type: 'tapForGeneric' },
      { type: 'manaSource' },
    ])
  })

  it('waterbend gets the same treatment — the taps do not force a mana-source confirm', () => {
    // Waterbend used to sit alongside delve and convoke in the force-manaSource list. It was
    // moved out with improvise deliberately, not incidentally: the server applies the taps and
    // then auto-solves the remainder for both mechanics, so under auto-tap the extra confirm
    // step bought nothing on either. Pinned here so the older mechanic's UX can't drift back
    // unnoticed.
    const waterbendAction = castAction({
      actionType: 'CastSpell',
      manaCostString: '{3}{U}',
      hasTapForGeneric: true,
      tapForGenericLabel: 'waterbend',
      tapForGenericAmount: 2,
      validTapForGenericPermanents: [{ entityId: 'bender', name: 'Katara', isCreature: true }],
      availableManaSources: [{ entityId: 'island', producesColors: ['U'] }],
    })
    expect(computePhases(waterbendAction, { autoTapEnabled: true })).toEqual([
      { type: 'tapForGeneric' },
    ])
  })
})

describe('computePhases — Phyrexian mana', () => {
  it('opens manual payment even when auto-tap is enabled so life is selectable', () => {
    const info = castAction({
      manaCostString: '{1}{B/P}{B/P}',
      availableManaSources: [{ entityId: 'swamp', producesColors: ['B'] }],
    })

    expect(computePhases(info, { autoTapEnabled: true })).toEqual([{ type: 'manaSource' }])
  })

  it('opens manual payment for a Phyrexian-only cost with no mana sources', () => {
    const info = castAction({
      manaCostString: '{B/P}',
      availableManaSources: [],
    })

    expect(computePhases(info, { autoTapEnabled: true })).toEqual([{ type: 'manaSource' }])
  })
})

describe('Force of Vigor hand-exile payment', () => {
  const info = castAction({
    actionType: 'CastWithAlternativeCost',
    description: 'Cast Force of Vigor ({0})',
    action: {
      type: 'CastSpell',
      playerId: 'p1',
      cardId: 'force',
      useAlternativeCost: true,
      alternativeCostType: 'SELF_ALTERNATIVE',
    },
    additionalCostInfo: {
      costType: 'ExileFromHand',
      description: 'Exile a green card from your hand',
      validExileTargets: ['green-card'],
      exileMinCount: 1,
      exileMaxCount: 1,
    },
  })

  it('opens a hand selection phase and exposes the eligible green card', () => {
    expect(computePhases(info, { autoTapEnabled: true })).toEqual([{ type: 'costPayment' }])

    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store)

    expect(captured).toMatchObject({
      validTargets: ['green-card'],
      minTargets: 1,
      maxTargets: 1,
      targetZone: 'Hand',
    })
  })

  it('submits the chosen card through additionalCostPayment.exiledCards', () => {
    const action = mergeResult(
      info.action,
      info,
      { type: 'costPayment', costType: 'ExileFromHand', selectedTargets: ['green-card' as never] },
      {} as never,
    )
    expect(action).toMatchObject({
      additionalCostPayment: { exiledCards: ['green-card'] },
    })
  })
})

describe('several selection costs on one spell (Ruthless Disposal)', () => {
  const info = castAction({
    actionType: 'CastSpell',
    description: 'Cast Ruthless Disposal',
    action: { type: 'CastSpell', playerId: 'p1', cardId: 'disposal' },
    additionalCostInfo: {
      costType: 'SacrificePermanent',
      description: 'Sacrifice a creature',
      validSacrificeTargets: ['bear'],
      sacrificeCount: 1,
      alsoRequired: [
        {
          costType: 'DiscardCard',
          description: 'Discard a card',
          validDiscardTargets: ['rock'],
          discardCount: 1,
        },
      ],
    },
  })

  it('runs one picker per cost, in order', () => {
    expect(computePhases(info, { autoTapEnabled: true })).toEqual([
      { type: 'costPayment' },
      { type: 'costPayment', costIndex: 1 },
    ])
  })

  it('each picker offers its own cost\'s candidates', () => {
    const captured: Record<string, unknown>[] = []
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured.push(arg) },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store)
    enterPhase({ type: 'costPayment', costIndex: 1 }, info, info.action, store)
    expect(captured[0]).toMatchObject({ validTargets: ['bear'], minTargets: 1, maxTargets: 1 })
    expect(captured[1]).toMatchObject({ validTargets: ['rock'], minTargets: 1, isDiscardSelection: true })
  })

  it('both picks land in the submitted payment', () => {
    const afterSacrifice = mergeResult(
      info.action,
      info,
      { type: 'costPayment', costType: 'SacrificePermanent', selectedTargets: ['bear' as never] },
      {} as never,
    )
    const afterDiscard = mergeResult(
      afterSacrifice,
      info,
      { type: 'costPayment', costType: 'DiscardCard', selectedTargets: ['rock' as never] },
      {} as never,
    )
    expect(afterDiscard).toMatchObject({
      additionalCostPayment: { sacrificedPermanents: ['bear'], discardedCards: ['rock'] },
    })
  })
})

describe('two pickers that fill the same list (Soaring Stoneglider escaping under Underworld Breach)', () => {
  const info = castAction({
    actionType: 'CastSpell',
    description: 'Cast Soaring Stoneglider',
    action: { type: 'CastSpell', playerId: 'p1', cardId: 'glider' },
    additionalCostInfo: {
      costType: 'ExileFromGraveyard',
      description: 'Exile two cards from your graveyard',
      validExileTargets: ['a', 'b', 'c', 'd', 'e'],
      exileMinCount: 2,
      exileMaxCount: 2,
      alsoRequired: [
        {
          costType: 'ExileFromGraveyard',
          description: 'Exile three other cards from your graveyard',
          validExileTargets: ['a', 'b', 'c', 'd', 'e'],
          exileMinCount: 3,
          exileMaxCount: 3,
        },
      ],
    },
  })

  it('the second picker appends to the first, and offers only what the first left', () => {
    const afterFirst = mergeResult(
      info.action,
      info,
      { type: 'costPayment', costType: 'ExileFromGraveyard', selectedTargets: ['a' as never, 'b' as never] },
      {} as never,
    )
    const captured: Record<string, unknown>[] = []
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured.push(arg) },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment', costIndex: 1 }, info, afterFirst, store)
    expect(captured[0]).toMatchObject({ validTargets: ['c', 'd', 'e'], minTargets: 3 })

    const afterSecond = mergeResult(
      afterFirst,
      info,
      { type: 'costPayment', costType: 'ExileFromGraveyard', selectedTargets: ['c' as never, 'd' as never, 'e' as never] },
      {} as never,
    )
    expect(afterSecond).toMatchObject({ additionalCostPayment: { exiledCards: ['a', 'b', 'c', 'd', 'e'] } })
  })
})

describe('enterPhase — sum-gated graveyard exile costs', () => {
  /**
   * Collect evidence N (CR 701.59a) and Baron Helmut Zemo's pip total are the same picker: any
   * number of graveyard cards, gated on a summed measure the *server* computes. Both are pinned
   * here because the two used to be separate client branches — one summing card mana values it
   * looked up itself, one summing a server weight table — and the shared branch is only correct
   * as long as the server ships weights for both.
   */
  function exileCostAction(costType: string, costInfo: Record<string, unknown>): LegalActionInfo {
    return castAction({
      actionType: 'ActivateAbility',
      description: 'Activate Baron Helmut Zemo',
      additionalCostInfo: { costType, description: 'Exile cards', ...costInfo },
    })
  }

  function captureTargeting(info: LegalActionInfo): Record<string, unknown> | null {
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => {
        captured = arg
      },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store)
    return captured
  }

  it('collect evidence gates Confirm on the server weight table, not on client-side mana values', () => {
    const captured = captureTargeting(
      exileCostAction('CollectEvidence', {
        validExileTargets: ['a', 'b'],
        exileMinCount: 1,
        exileMaxCount: 2,
        exileMinTotalWeight: 6,
        exileCardWeights: { a: 4, b: 2 },
        exileWeightUnit: 'mana value',
      }),
    )
    expect(captured).toMatchObject({
      validTargets: ['a', 'b'],
      minTargets: 1,
      maxTargets: 2,
      minTotalWeight: 6,
      cardWeights: { a: 4, b: 2 },
      weightUnit: 'mana value',
      targetZone: 'Graveyard',
    })
  })

  it('an ExileFromStack cost is clicked on the stack, with no zone picker', () => {
    const captured = captureTargeting(
      exileCostAction('ExileFromStack', {
        description: 'Exile an instant or sorcery spell you control',
        validExileTargets: ['spell'],
        exileMinCount: 1,
        exileMaxCount: 1,
      }),
    )
    expect(captured).toMatchObject({
      validTargets: ['spell'],
      minTargets: 1,
      maxTargets: 1,
      isSacrificeSelection: true,
      targetDescription: 'Exile an instant or sorcery spell you control',
    })
    expect(captured).not.toHaveProperty('targetZone')
  })

  it('an ExileFromStack cost asks for its pick and submits it as exiled cards', () => {
    const info = {
      ...exileCostAction('ExileFromStack', { validExileTargets: ['a', 'b'], exileMinCount: 1, exileMaxCount: 1 }),
      action: { type: 'ActivateAbility', playerId: 'p1', sourceId: 'nivmagus', abilityId: 'ab' },
    } as unknown as LegalActionInfo
    expect(computePhases(info).map((p) => p.type)).toContain('costPayment')
    const merged = mergeResult(
      info.action,
      info,
      { type: 'costPayment', costType: 'ExileFromStack', selectedTargets: ['b' as never] },
      {} as never,
    )
    expect(merged).toMatchObject({ costPayment: { exiledCards: ['b'] } })
  })

  it('an ExileForTotal cost takes the identical path with its own unit', () => {
    const captured = captureTargeting(
      exileCostAction('ExileForTotal', {
        validExileTargets: ['x', 'y'],
        exileMinCount: 1,
        exileMaxCount: 2,
        exileMinTotalWeight: 15,
        exileCardWeights: { x: 9, y: 6 },
        exileWeightUnit: 'black mana symbols',
      }),
    )
    expect(captured).toMatchObject({
      minTotalWeight: 15,
      cardWeights: { x: 9, y: 6 },
      weightUnit: 'black mana symbols',
    })
  })
  it('a union-measured ExileForTotal (card types among them) carries each card\'s types', () => {
    const captured = captureTargeting(
      exileCostAction('ExileForTotal', {
        validExileTargets: ['golem', 'bolt'],
        exileMinCount: 1,
        exileMaxCount: 2,
        exileMinTotalWeight: 4,
        exileCardWeights: { golem: 2, bolt: 1 },
        exileWeightUnit: 'card types',
        exileCardTypes: { golem: ['ARTIFACT', 'CREATURE'], bolt: ['INSTANT'] },
      }),
    )
    expect(captured).toMatchObject({
      minTotalWeight: 4,
      weightUnit: 'card types',
      cardTypes: { golem: ['ARTIFACT', 'CREATURE'], bolt: ['INSTANT'] },
    })
  })

  it('a summed ExileForTotal carries no card types', () => {
    const captured = captureTargeting(
      exileCostAction('ExileForTotal', {
        validExileTargets: ['x'],
        exileMinTotalWeight: 1,
        exileCardWeights: { x: 1 },
        exileCardTypes: {},
      }),
    )
    expect((captured as { cardTypes?: unknown }).cardTypes).toBeUndefined()
  })
})

describe('computePhases — per-target mana tax (Officious Interrogation)', () => {
  /**
   * `manaCostString` on a per-target-taxed spell is only the one-target minimum, so picking mana
   * sources before targeting would always under-tap and the server would reject the cast. The
   * targeting phase therefore has to come first, exactly as an X cost puts `xSelection` first.
   */
  function interrogation(over: Record<string, unknown> = {}): LegalActionInfo {
    return castAction({
      actionType: 'CastSpell',
      manaCostString: '{W}{U}',
      requiresTargets: true,
      validTargets: ['p1', 'p2'],
      availableManaSources: [{ entityId: 'plains1' }, { entityId: 'island1' }],
      ...over,
    })
  }

  it('defers the manaSource phase past targeting when the cost scales with targets', () => {
    const phases = computePhases(interrogation({ manaCostByTargetCount: { 1: '{W}{U}', 2: '{W}{U}{W}{U}' } }), {
      autoTapEnabled: false,
    })
    expect(phases).toEqual([{ type: 'targeting' }, { type: 'manaSource' }])
  })

  it('keeps manaSource before targeting for an ordinary spell', () => {
    const phases = computePhases(interrogation(), { autoTapEnabled: false })
    expect(phases).toEqual([{ type: 'manaSource' }, { type: 'targeting' }])
  })

  it('runs no manaSource phase at all under auto-tap — the server prices the targets', () => {
    const phases = computePhases(interrogation({ manaCostByTargetCount: { 1: '{W}{U}', 2: '{W}{U}{W}{U}' } }), {
      autoTapEnabled: true,
    })
    expect(phases).toEqual([{ type: 'targeting' }])
  })
})

describe('computePhases — target-priced collect evidence (Urgent Necropsy)', () => {
  /**
   * "Collect evidence X, where X is the total mana value of the permanents this spell targets."
   * The threshold is determined at CR 601.2f, after the targets are announced at 601.2c — so the
   * evidence picker cannot run before the targeting step, and once it does run it has to be priced
   * on what was actually chosen. `exileWeightPerTarget` carries both facts: the per-target prices,
   * and (by being present at all) the instruction to defer.
   */
  function necropsy(costInfo: Record<string, unknown> = {}): LegalActionInfo {
    return castAction({
      actionType: 'CastSpell',
      description: 'Cast Urgent Necropsy',
      manaCostString: '{2}{B}{G}',
      requiresTargets: true,
      validTargets: ['artifact1', 'creature1'],
      additionalCostInfo: {
        costType: 'CollectEvidence',
        description: 'Collect evidence X',
        validExileTargets: ['gy1', 'gy2'],
        exileMinTotalWeight: 0,
        exileCardWeights: { gy1: 5, gy2: 2 },
        exileWeightUnit: 'mana value',
        exileWeightPerTarget: { artifact1: 1, creature1: 2 },
        ...costInfo,
      },
    })
  }

  function captureEvidencePicker(
    info: LegalActionInfo,
    targets: unknown[],
  ): Record<string, unknown> | null {
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => {
        captured = arg
      },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, { ...info.action, targets } as never, store)
    return captured
  }

  it('runs the evidence picker after targeting, never before', () => {
    expect(computePhases(necropsy(), { autoTapEnabled: true })).toEqual([
      { type: 'targeting' },
      { type: 'costPayment' },
    ])
  })

  it('keeps costPayment before targeting when the threshold is printed, not derived', () => {
    const phases = computePhases(necropsy({ exileWeightPerTarget: {}, exileMinTotalWeight: 6 }), {
      autoTapEnabled: true,
    })
    expect(phases).toEqual([{ type: 'costPayment' }, { type: 'targeting' }])
  })

  it('prices the picker on the targets the caster chose', () => {
    const captured = captureEvidencePicker(necropsy(), [
      { type: 'Permanent', entityId: 'artifact1' },
      { type: 'Permanent', entityId: 'creature1' },
    ])
    expect(captured).toMatchObject({
      minTotalWeight: 3, // 1 + 2
      minTargets: 1,
      cardWeights: { gy1: 5, gy2: 2 },
    })
  })

  it('counts only the chosen targets, not every legal one', () => {
    const captured = captureEvidencePicker(necropsy(), [
      { type: 'Permanent', entityId: 'creature1' },
    ])
    expect(captured).toMatchObject({ minTotalWeight: 2, minTargets: 1 })
  })

  it('a cast with no targets asks for evidence 0 and lets the player confirm with none', () => {
    const captured = captureEvidencePicker(necropsy(), [])
    expect(captured).toMatchObject({ minTotalWeight: 0, minTargets: 0 })
  })
})

describe('enterPhase — X-driven target counts', () => {
  /**
   * "Up to X target creatures" caps the targeting overlay at the chosen X; "X target creatures"
   * (Icy Blast) is exact, so the chosen X is the minimum too. The server says which with
   * `xConstrainsTargetCountExactly` — the client never reads Oracle wording.
   */
  function captureXTargeting(over: Record<string, unknown>, xValue: number): Record<string, unknown> | null {
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => {
        captured = arg
      },
    } as unknown as Parameters<typeof enterPhase>[3]
    const info = castAction({
      actionType: 'CastSpell',
      requiresTargets: true,
      validTargets: ['a', 'b', 'c'],
      targetCount: 1,
      minTargets: 0,
      hasXCost: true,
      xConstrainsTargetCount: true,
      ...over,
    })
    const action = { type: 'CastSpell', playerId: 'p1', cardId: 'c1', xValue } as unknown as LegalActionInfo['action']
    const gameState = {
      cards: { a: { power: -1 }, b: { power: 2 }, c: { power: 3 } },
      players: [],
    } as unknown as Parameters<typeof enterPhase>[4]
    enterPhase({ type: 'targeting' }, info, action, store, gameState)
    return captured
  }

  it('keeps lower powers for Gang Up and only the exact power for Ent-Draught Basin', () => {
    const ceiling = { xConstrainsTargetCount: false, xConstrainsTargetPowerAtMost: true }
    expect(captureXTargeting(ceiling, 2)?.validTargets).toEqual(['a', 'b'])
    expect(captureXTargeting(ceiling, 0)?.validTargets).toEqual(['a'])
    expect(captureXTargeting({ xConstrainsTargetPower: true }, 2)?.validTargets).toEqual(['b'])
  })

  it('checks power ceilings on later targets with a per-prefix choice list', () => {
    const first = { index: 0, description: 'player', minTargets: 1, maxTargets: 1, validTargets: ['p1'] }
    const second = {
      ...first, index: 1, description: 'creature', validTargets: ['a', 'b', 'c'],
      validTargetsByPrefix: { p1: ['b', 'c'] }, xConstrainsPowerAtMost: true,
    }
    expect(captureXTargeting({ targetRequirements: [first, second] }, 2)).toMatchObject({
      targetRequirements: [first, { validTargets: ['a', 'b'], validTargetsByPrefix: { p1: ['b'] } }],
    })
  })

  it('"up to X" lets the player pick anywhere from zero to X', () => {
    expect(captureXTargeting({}, 2)).toMatchObject({ minTargets: 0, maxTargets: 2 })
  })

  it('"X target" requires exactly X', () => {
    expect(captureXTargeting({ xConstrainsTargetCountExactly: true }, 2)).toMatchObject({ minTargets: 2, maxTargets: 2 })
  })

  it('"X target" with X = 0 requires no targets', () => {
    expect(captureXTargeting({ xConstrainsTargetCountExactly: true }, 0)).toMatchObject({ minTargets: 0, maxTargets: 0 })
  })

  it('names the chosen X in the banner', () => {
    expect(captureXTargeting({ targetDescription: 'up to X target creatures' }, 2))
      .toMatchObject({ targetDescription: 'up to 2 target creatures' })
    const req = {
      index: 0,
      description: 'up to X target creatures or planeswalkers',
      minTargets: 0,
      maxTargets: 1,
      validTargets: ['a'],
      xConstrainsCount: true,
    }
    expect(captureXTargeting({ targetRequirements: [req] }, 3))
      .toMatchObject({ targetDescription: 'up to 3 target creatures or planeswalkers' })
  })

  it('per-requirement exactness applies to multi-requirement actions', () => {
    const req = (index: number, exact: boolean) => ({
      index,
      description: `req ${index}`,
      minTargets: 0,
      maxTargets: 1,
      validTargets: ['a', 'b', 'c'],
      xConstrainsCount: true,
      xConstrainsCountExactly: exact,
    })
    expect(captureXTargeting({ targetRequirements: [req(0, true), req(1, false)] }, 3))
      .toMatchObject({ minTargets: 3, maxTargets: 3 })
  })
})

describe('Casualty — sacrifice picker', () => {
  function casualtyAction(over: Record<string, unknown> = {}): LegalActionInfo {
    return castAction({
      actionType: 'CastWithCasualty',
      description: 'Cast Ob Nixilis, the Adversary (Casualty X)',
      hasXCost: true,
      maxAffordableX: 3,
      additionalCostInfo: {
        costType: 'Casualty',
        description: 'Sacrifice a creature with power X or greater',
        validSacrificeTargets: ['thopter', 'bears', 'courser'],
        sacrificeCount: 1,
        sacrificeMinPowerIsX: true,
      },
      ...over,
    })
  }
  const gameState = {
    cards: { thopter: { power: 0 }, bears: { power: 2 }, courser: { power: 3 } },
    players: [],
  } as unknown as Parameters<typeof enterPhase>[4]

  it('announces X before the sacrifice is picked', () => {
    expect(computePhases(casualtyAction(), { autoTapEnabled: true })).toEqual([
      { type: 'xSelection' },
      { type: 'costPayment' },
    ])
  })

  it('offers only creatures with power at least the chosen X', () => {
    const info = casualtyAction()
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, { ...info.action, xValue: 2 } as never, store, gameState)
    expect(captured).toMatchObject({
      validTargets: ['bears', 'courser'],
      minTargets: 1,
      maxTargets: 1,
      isSacrificeSelection: true,
      targetDescription: 'Sacrifice a creature with power 2 or greater',
    })
  })

  it('casualty N offers every candidate the server sent', () => {
    const info = casualtyAction({
      hasXCost: false,
      maxAffordableX: undefined,
      additionalCostInfo: {
        costType: 'Casualty',
        description: 'Sacrifice a creature with power 1 or greater',
        validSacrificeTargets: ['bears', 'courser'],
        sacrificeCount: 1,
      },
    })
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store, gameState)
    expect(captured).toMatchObject({ validTargets: ['bears', 'courser'] })
  })

  it('merges the picked creature into casualtyCreature', () => {
    const info = casualtyAction()
    const merged = mergeResult(
      { ...info.action, xValue: 2 } as never,
      info,
      { type: 'costPayment', costType: 'Casualty', selectedTargets: ['courser' as never] },
      {} as never,
    )
    expect(merged).toMatchObject({ casualtyCreature: 'courser', xValue: 2 })
  })
})

describe('X life beside an {X} mana cost (Bond of Agony)', () => {
  const bond = (overrides: Partial<LegalActionInfo> = {}) => castAction({
    description: 'Cast Bond of Agony', manaCostString: '{X}{B}', hasXCost: true, maxAffordableX: 4, xAlsoPaidInLife: true, ...overrides,
  })

  it('asks for X once', () => {
    expect(computePhases(bond(), { autoTapEnabled: true })).toEqual([{ type: 'xSelection' }])
  })

  it('announces that one X on the cast, with no life amount of its own', () => {
    const merged = mergeResult(bond().action, bond(), { type: 'xSelection', xValue: 3 }, {} as never)
    expect(merged).toMatchObject({ xValue: 3 })
    expect(merged).not.toHaveProperty('additionalCostPayment')
  })

  it('offers up to the server maximum but starts at no life paid', () => {
    let captured: Record<string, unknown> | null = null
    const store = {
      startXSelection: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'xSelection' }, bond(), bond().action, store, undefined)
    expect(captured).toMatchObject({ minX: 0, maxX: 4, selectedX: 0 })
    enterPhase({ type: 'xSelection' }, bond({ xAlsoPaidInLife: false }), bond().action, store, undefined)
    expect(captured).toMatchObject({ selectedX: 4 })
  })
})

describe('Sacrifice X creatures — exact-X sacrifice picker', () => {
  function sacrificeXAction(): LegalActionInfo {
    return castAction({
      description: 'Cast Eliminate the Competition',
      hasXCost: true,
      maxAffordableX: 3,
      additionalCostInfo: {
        costType: 'SacrificeVariable',
        description: 'Sacrifice X creatures you control',
        validSacrificeTargets: ['a', 'b', 'c'],
        sacrificeCount: 0,
        countIsX: true,
      },
    })
  }

  it('announces X before the sacrifice is picked', () => {
    expect(computePhases(sacrificeXAction(), { autoTapEnabled: true })).toEqual([
      { type: 'xSelection' },
      { type: 'costPayment' },
    ])
  })

  it('requires exactly the chosen X sacrifices', () => {
    const info = sacrificeXAction()
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, { ...info.action, xValue: 2 } as never, store, undefined)
    expect(captured).toMatchObject({
      validTargets: ['a', 'b', 'c'],
      minTargets: 2,
      maxTargets: 2,
      isSacrificeSelection: true,
      targetDescription: 'Sacrifice 2 creatures you control',
    })
  })

  it('names a single sacrifice in the singular at X = 1', () => {
    const info = sacrificeXAction()
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, { ...info.action, xValue: 1 } as never, store, undefined)
    expect(captured).toMatchObject({ minTargets: 1, maxTargets: 1, targetDescription: 'Sacrifice 1 creature you control' })
  })

  it('skips the sacrifice picker when X is 0', () => {
    const info = sacrificeXAction()
    const rest: PipelinePhase[] = [{ type: 'costPayment' }, { type: 'targeting' } as PipelinePhase]
    expect(dropXCountPickerAtZero(rest, info, 0)).toEqual([{ type: 'targeting' }])
    expect(dropXCountPickerAtZero(rest, info, 2)).toEqual(rest)
  })
})

describe('Discard X cards — exact-X discard picker', () => {
  function discardXAction(): LegalActionInfo {
    return castAction({
      description: "Cast Nahiri's Wrath",
      hasXCost: true,
      maxAffordableX: 3,
      additionalCostInfo: {
        costType: 'DiscardCard',
        description: 'Discard X cards',
        validDiscardTargets: ['a', 'b', 'c'],
        discardCount: 0,
        discardMaxCount: 3,
        countIsX: true,
      },
    })
  }

  it('announces X before the discard is picked', () => {
    expect(computePhases(discardXAction(), { autoTapEnabled: true })[0]).toEqual({ type: 'xSelection' })
  })

  it('requires exactly the chosen X discards', () => {
    const info = discardXAction()
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, { ...info.action, xValue: 2 } as never, store, undefined)
    expect(captured).toMatchObject({
      validTargets: ['a', 'b', 'c'],
      minTargets: 2,
      maxTargets: 2,
      isDiscardSelection: true,
    })
  })

  it('skips the discard picker when X is 0', () => {
    const info = discardXAction()
    const rest: PipelinePhase[] = [{ type: 'costPayment' }, { type: 'targeting' } as PipelinePhase]
    expect(dropXCountPickerAtZero(rest, info, 0)).toEqual([{ type: 'targeting' }])
  })
})

describe('Name-constrained discard cost picker', () => {
  it('prevents paying a different-names cost twice from the same name group', () => {
    const groups = [['bear1', 'bear2'], ['shock'], ['forest']]
    const info = castAction({
      additionalCostInfo: {
        costType: 'DiscardCard',
        description: 'Discard three cards with different names',
        validDiscardTargets: groups.flat(),
        discardCount: 3,
        discardSelectionGroups: groups,
        discardDistinctNames: true,
      },
    })
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store, undefined)
    expect(captured).toMatchObject({ minTargets: 3, maxTargets: 3, isDiscardSelection: true, exclusiveGroups: groups })
  })

  it('narrows picks to one name group', () => {
    const info = castAction({
      description: 'Activate Sphinx of the Chimes',
      additionalCostInfo: {
        costType: 'DiscardCard',
        description: 'Discard two nonland cards with the same name',
        validDiscardTargets: ['bear1', 'bear2', 'shock1', 'shock2'],
        discardCount: 2,
        discardSelectionGroups: [['bear1', 'bear2'], ['shock1', 'shock2']],
      },
    })
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store, undefined)
    expect(captured).toMatchObject({
      minTargets: 2,
      maxTargets: 2,
      isDiscardSelection: true,
      selectionGroups: [['bear1', 'bear2'], ['shock1', 'shock2']],
      targetDescription: 'Discard two nonland cards with the same name',
    })
  })
})

describe('Tap any number of creatures — variable tap picker', () => {
  function tapVariableAction(): LegalActionInfo {
    return castAction({
      description: 'Cast Burn at the Stake',
      additionalCostInfo: {
        costType: 'TapVariable',
        description: 'Tap any number of untapped creatures you control',
        validTapTargets: ['a', 'b', 'c'],
        tapCount: 0,
      },
    })
  }

  it('lets the caster tap none up to every untapped creature', () => {
    const info = tapVariableAction()
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store, undefined)
    expect(captured).toMatchObject({
      validTargets: ['a', 'b', 'c'],
      minTargets: 0,
      maxTargets: 3,
      isTapPermanentSelection: true,
      targetDescription: 'Tap any number of untapped creatures you control',
    })
  })

  it('pays through the variable-count permanent channel', () => {
    const info = tapVariableAction()
    const merged = mergeResult(
      info.action as never,
      info,
      { type: 'costPayment', costType: 'TapVariable', selectedTargets: ['a' as never, 'c' as never] },
      {} as never,
    )
    expect(merged).toMatchObject({ additionalCostPayment: { variableCostPermanents: ['a', 'c'] } })
  })
})

describe('Suspend X (Aeon Chronicler)', () => {
  const info = {
    actionType: 'SuspendCardFromHand',
    description: 'Suspend Aeon Chronicler',
    manaCostString: '{X}{3}{U}',
    hasXCost: true,
    minX: 1,
    maxAffordableX: 3,
    action: { type: 'SuspendCardFromHand', playerId: 'p1', cardId: 'c1' },
  } as unknown as LegalActionInfo

  it('announces X first and submits it on the suspend action', () => {
    expect(computePhases(info)).toEqual([{ type: 'xSelection' }])
    expect(mergeResult(info.action, info, { type: 'xSelection', xValue: 2 }, {} as never)).toMatchObject({
      type: 'SuspendCardFromHand',
      xValue: 2,
    })
  })
  it('pays with the hand-picked lands for the announced X', () => {
    const manual = { ...info, availableManaSources: [{ entityId: 'l1' }, { entityId: 'l2' }] } as unknown as LegalActionInfo
    expect(computePhases(manual, { autoTapEnabled: false })).toEqual([{ type: 'xSelection' }, { type: 'manaSource' }])
    const withX = mergeResult(manual.action, manual, { type: 'xSelection', xValue: 2 }, {} as never)
    const paid = mergeResult(withX, manual, { type: 'manaSource', selectedSources: ['l1', 'l2'] as never }, {} as never)
    expect(paid).toMatchObject({
      xValue: 2,
      paymentStrategy: { type: 'Explicit', manaAbilitiesToActivate: ['l1', 'l2'] },
    })
  })
})

describe('cycling with a non-mana cost (Edge of Autumn, Street Wraith)', () => {
  const cycle = (additionalCostInfo: Record<string, unknown>) =>
    castAction({ actionType: 'CycleCard', action: { type: 'CycleCard', playerId: 'p1', cardId: 'edge' }, additionalCostInfo })

  it('picks the land to sacrifice and submits it beside the chosen mana', () => {
    const info = cycle({ costType: 'SacrificePermanent', description: 'Sacrifice a land', validSacrificeTargets: ['forest'], sacrificeCount: 1 })
    expect(computePhases(info).map((p) => p.type)).toEqual(['costPayment'])
    const paidFrom = { ...info.action, paymentStrategy: { type: 'Explicit', manaAbilitiesToActivate: ['island'] } } as never
    expect(
      mergeResult(paidFrom, info, { type: 'costPayment', costType: 'SacrificePermanent', selectedTargets: ['forest' as never] }, {} as never),
    ).toMatchObject({
      costPayment: { sacrificedPermanents: ['forest'] },
      paymentStrategy: { type: 'Explicit', manaAbilitiesToActivate: ['island'] },
    })
  })

  it('asks nothing for a life payment', () => {
    expect(computePhases(cycle({ costType: 'PayLife', description: 'Pay 2 life' }))).toEqual([])
  })
})

it('returns exactly the announced number of Swamps for Infernal Harvest', () => {
  const info = castAction({
    description: 'Cast Infernal Harvest',
    hasXCost: true,
    maxAffordableX: 3,
    additionalCostInfo: {
      costType: 'BouncePermanent',
      description: "Return X Swamps you control to their owner's hand",
      validBounceTargets: ['a', 'b', 'c'],
      bounceCount: 0,
      countIsX: true,
    },
  })
  let captured: Record<string, unknown> | null = null
  const store = {
    startTargeting: (arg: Record<string, unknown>) => { captured = arg },
  } as unknown as Parameters<typeof enterPhase>[3]
  enterPhase({ type: 'costPayment' }, info, { ...info.action, xValue: 2 } as never, store, undefined)
  expect(captured).toMatchObject({
    validTargets: ['a', 'b', 'c'],
    minTargets: 2,
    maxTargets: 2,
    isBounceSelection: true,
    targetDescription: "Return 2 Swamps you control to their owner's hand",
  })
})

describe('exiling cards to ignore a static effect', () => {
  it('lets the payer replace the default three graveyard cards with their own selection', () => {
    const info = castAction({
      actionType: 'IgnoreStaticEffect',
      description: "Exile 3 cards from your graveyard: ignore Test Aura's effect this turn",
      action: { type: 'IgnoreStaticEffect', playerId: 'p1', sourceId: 'aura', exiledCards: ['a', 'b', 'c'] },
      additionalCostInfo: {
        costType: 'ExileFromGraveyard',
        description: 'Exile 3 cards from your graveyard',
        validExileTargets: ['a', 'b', 'c', 'd'],
        exileMinCount: 3,
        exileMaxCount: 3,
      },
    })
    expect(computePhases(info)).toEqual([{ type: 'costPayment' }])
    let captured: Record<string, unknown> | null = null
    const store = {
      startTargeting: (arg: Record<string, unknown>) => { captured = arg },
    } as unknown as Parameters<typeof enterPhase>[3]
    enterPhase({ type: 'costPayment' }, info, info.action, store)
    expect(captured).not.toHaveProperty('sourceCardName')
    const gameState = { cards: { aura: { name: 'Test Aura' } } } as unknown as Parameters<typeof enterPhase>[4]
    enterPhase({ type: 'costPayment' }, info, info.action, store, gameState)
    expect(captured).toMatchObject({
      isSacrificeSelection: true,
      sourceCardName: 'Test Aura',
      targetDescription: 'Exile 3 cards from your graveyard',
      validTargets: ['a', 'b', 'c', 'd'], minTargets: 3, maxTargets: 3, targetZone: 'Graveyard',
    })
    const picked = mergeResult(info.action, info, {
      type: 'costPayment', costType: 'ExileFromGraveyard', selectedTargets: ['b' as never, 'c' as never, 'd' as never],
    }, {} as never)
    expect(picked).toEqual({ type: 'IgnoreStaticEffect', playerId: 'p1', sourceId: 'aura', exiledCards: ['b', 'c', 'd'] })
  })
})

describe("sacrificing to ignore a static effect (Volrath's Curse)", () => {
  it('submits the picked permanent instead of the default one', () => {
    const info = castAction({
      actionType: 'IgnoreStaticEffect',
      action: { type: 'IgnoreStaticEffect', playerId: 'p1', sourceId: 'curse', sacrificeId: 'bear' },
      additionalCostInfo: { costType: 'SacrificePermanent', description: 'a permanent', validSacrificeTargets: ['bear', 'forest'], sacrificeCount: 1 },
    })
    expect(computePhases(info).map((p) => p.type)).toEqual(['costPayment'])
    expect(
      mergeResult(info.action, info, { type: 'costPayment', costType: 'SacrificePermanent', selectedTargets: ['forest' as never] }, {} as never),
    ).toMatchObject({ type: 'IgnoreStaticEffect', sourceId: 'curse', sacrificeId: 'forest' })
  })
})
