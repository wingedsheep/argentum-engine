import { describe, expect, it, vi } from 'vitest'
import { shallow } from 'zustand/shallow'
import type { EntityId } from '@/types'

// The module pulls in gameStore.ts, whose gameplay slice reads localStorage at init — a browser
// global the Node vitest environment doesn't provide (see store/selectors.test.ts).
vi.stubGlobal('localStorage', {
  getItem: () => null,
  setItem: () => {},
  removeItem: () => {},
})

const { interactionSources, selectCardInteraction } = await import('./useCardInteractionState')
type GameStore = Parameters<typeof selectCardInteraction>[0]

const id = (s: string) => s as EntityId
/** Enough ids to push a list past the short-list scan and into the Set cache. */
const many = (prefix: string, n = 40) => Array.from({ length: n }, (_, i) => id(`${prefix}${i}`))

/** A store with no interaction in progress; tests spread in the slice they exercise. */
function store(overrides: Record<string, unknown> = {}): GameStore {
  return {
    gameState: { hotseat: false, combat: null },
    spectatingState: null,
    targetingState: null,
    pendingDecision: null,
    decisionSelectionState: null,
    distributeState: null,
    counterDistributionState: null,
    manaSelectionState: null,
    tapForPowerSelectionState: null,
    convokeSelectionState: null,
    tapForGenericSelectionState: null,
    harmonizeSelectionState: null,
    combatState: null,
    draggingAttackerId: null,
    draggingBlockerId: null,
    ...overrides,
  } as unknown as GameStore
}

const input = (cardId: string, extra: Partial<{ isCreature: boolean; isOpponentCard: boolean }> = {}) => ({
  cardId: id(cardId),
  isCreature: true,
  isOpponentCard: false,
  ...extra,
})

function combat(overrides: Record<string, unknown>) {
  return {
    mode: 'declareAttackers',
    selectedAttackers: [],
    attackerTargets: {},
    validAttackTargets: [],
    attackTargetsByAttacker: {},
    blockerAssignments: {},
    validCreatures: [],
    attackingCreatures: [],
    mustBeBlockedAttackers: [],
    bands: [],
    ...overrides,
  }
}

describe('selectCardInteraction', () => {
  it('locks other counter sources while allowing another kind on the same permanent', () => {
    const state = store({
      counterDistributionState: {
        actionInfo: { additionalCostInfo: { counterRemovalSingleObject: true } },
        creatures: [{ entityId: id('golem') }, { entityId: id('vision') }],
        distribution: { golem: { time: 0, charge: 1 }, vision: { time: 0 } },
      },
    })
    expect(selectCardInteraction(state, input('golem')).counterDistFull).toBe(false)
    expect(selectCardInteraction(state, input('vision')).counterDistFull).toBe(true)
  })

  it('reports a counter removal as full only for a candidate of a fixed total that is allocated', () => {
    const dist = (n: number, requiredTotal?: number) => store({
      counterDistributionState: {
        creatures: [{ entityId: id('golem'), name: 'Golem', availableCounters: 2 }],
        distribution: { golem: { time: 0 }, vision: { time: n } },
        ...(requiredTotal != null ? { requiredTotal } : {}),
      },
    })
    expect(selectCardInteraction(dist(1, 1), input('golem')).counterDistFull).toBe(true)
    expect(selectCardInteraction(dist(0, 1), input('golem')).counterDistFull).toBe(false)
    expect(selectCardInteraction(dist(1, 1), input('bears')).counterDistFull).toBe(false)
    // An X cost has no fixed total to fill.
    expect(selectCardInteraction(dist(1), input('golem')).counterDistFull).toBe(false)
  })

  it('answers targeting membership for long lists, not just short ones', () => {
    const valid = many('t')
    const s = store({ targetingState: { action: { type: 'CastSpell', cardId: id('bolt') }, validTargets: valid, selectedTargets: [valid[30]] } })
    expect(selectCardInteraction(s, input('t30'))).toMatchObject({ isInTargetingMode: true, isValidTarget: true, isSelectedTarget: true, isBeingCast: false })
    expect(selectCardInteraction(s, input('t5'))).toMatchObject({ isValidTarget: true, isSelectedTarget: false })
    expect(selectCardInteraction(s, input('elsewhere'))).toMatchObject({ isValidTarget: false, isSelectedTarget: false })
    expect(selectCardInteraction(s, input('bolt'))).toMatchObject({ isBeingCast: true, isBeingCycled: false })
  })

  it('tells a card being cycled from one being cast', () => {
    const s = store({ targetingState: { action: { type: 'CycleCard', cardId: id('edge') }, validTargets: [id('forest')], selectedTargets: [] } })
    expect(selectCardInteraction(s, input('edge'))).toMatchObject({ isBeingCast: true, isBeingCycled: true })
    expect(selectCardInteraction(s, input('forest')).isBeingCycled).toBe(false)
  })

  it('leaves a card whose answers did not change shallow-equal, so it is not re-rendered', () => {
    const valid = many('t')
    const before = store({ targetingState: { action: { type: 'PassPriority' }, validTargets: valid, selectedTargets: [valid[1]] } })
    const after = store({ targetingState: { action: { type: 'PassPriority' }, validTargets: valid, selectedTargets: [valid[2]] } })
    expect(shallow(selectCardInteraction(before, input('t7')), selectCardInteraction(after, input('t7')))).toBe(true)
    expect(shallow(selectCardInteraction(before, input('t2')), selectCardInteraction(after, input('t2')))).toBe(false)
  })

  it('keys attacker validity off the row, except in hotseat', () => {
    const c = combat({ validCreatures: [id('bear')] })
    expect(selectCardInteraction(store({ combatState: c }), input('bear')).isValidAttacker).toBe(true)
    expect(selectCardInteraction(store({ combatState: c }), input('bear', { isOpponentCard: true })).isValidAttacker).toBe(false)
    const hotseat = store({ combatState: c, gameState: { hotseat: true, combat: null } })
    expect(selectCardInteraction(hotseat, input('bear', { isOpponentCard: true })).isValidAttacker).toBe(true)
    expect(selectCardInteraction(hotseat, input('bear', { isCreature: false })).isValidAttacker).toBe(false)
  })

  it('lets you pick every server-listed blocker regardless of its board row', () => {
    // Brutal Hordechief / Master Warcraft: the legal action is the opponent's DeclareBlockers.
    const routed = combat({ mode: 'declareBlockers', actingSeat: id('p2'), validCreatures: [id('giant')] })
    const mine = combat({ mode: 'declareBlockers', actingSeat: id('p1'), validCreatures: [id('giant')] })
    const theirGiant = input('giant', { isOpponentCard: true })
    expect(selectCardInteraction(store({ playerId: id('p1'), combatState: routed }), theirGiant).isValidBlocker).toBe(true)
    // A shared-turn teammate's creature is selectable in our joint declaration, too.
    expect(selectCardInteraction(store({ playerId: id('p1'), combatState: mine }), theirGiant).isValidBlocker).toBe(true)
    expect(selectCardInteraction(store({ playerId: id('p1'), combatState: mine }), input('other', { isOpponentCard: true })).isValidBlocker).toBe(false)
  })

  it('shows a submitted teammate block without making it editable by the next chooser', () => {
    const state = store({ combatState: combat({
      mode: 'declareBlockers',
      validCreatures: [id('mine')],
      attackingCreatures: [id('attacker')],
      proposedBlockerAssignments: { ally: [id('attacker')] },
    }) })
    expect(selectCardInteraction(state, input('ally', { isOpponentCard: true }))).toMatchObject({
      isSelectedAsBlocker: true,
      isValidBlocker: false,
    })
    expect(selectCardInteraction(state, input('attacker'))).toMatchObject({ isAttackingInBlockerMode: true })
  })

  it('reads hotseat and server combat from the spectated game when spectating', () => {
    const c = combat({ validCreatures: [id('bear')] })
    const s = store({
      combatState: c,
      gameState: { hotseat: false, combat: null },
      spectatingState: { gameState: { hotseat: true, combat: null } },
    })
    expect(selectCardInteraction(s, input('bear', { isOpponentCard: true })).isValidAttacker).toBe(true)
  })

  it('numbers bands from the local declaration first, then from the server by first appearance', () => {
    const local = store({ combatState: combat({ bands: [[id('a'), id('b')], [id('c')]] }) })
    expect(selectCardInteraction(local, input('b')).bandIndex).toBe(0)
    expect(selectCardInteraction(local, input('c')).bandIndex).toBe(1)
    expect(selectCardInteraction(local, input('z')).bandIndex).toBe(-1)

    const attackers = [
      { creatureId: id('x'), bandId: 'band-P' },
      { creatureId: id('y'), bandId: null },
      { creatureId: id('w'), bandId: 'band-Q' },
      { creatureId: id('v'), bandId: 'band-P' },
    ]
    const server = store({ gameState: { hotseat: false, combat: { attackers } } })
    expect(selectCardInteraction(server, input('x')).bandIndex).toBe(0)
    expect(selectCardInteraction(server, input('v')).bandIndex).toBe(0)
    expect(selectCardInteraction(server, input('w')).bandIndex).toBe(1)
    expect(selectCardInteraction(server, input('y')).bandIndex).toBe(-1)
  })

  it('dims a multiplayer attacker that attacks someone else while you block', () => {
    const attackers = [{ creatureId: id('mine') }, { creatureId: id('theirs') }]
    const s = store({
      combatState: combat({ mode: 'declareBlockers', attackingCreatures: [id('mine')], validCreatures: [id('wall')] }),
      gameState: { hotseat: false, combat: { attackers } },
    })
    expect(selectCardInteraction(s, input('theirs', { isOpponentCard: true }))).toMatchObject({ isBystanderAttacker: true, isAttackingInBlockerMode: false })
    expect(selectCardInteraction(s, input('mine', { isOpponentCard: true }))).toMatchObject({ isBystanderAttacker: false, isAttackingInBlockerMode: true })
    expect(selectCardInteraction(s, input('wall')).isValidBlocker).toBe(true)
  })

  it('fills distribute totals in only for a distribute target', () => {
    const s = store({ distributeState: { targets: [id('a'), id('b')], distribution: { a: 2, b: 1 }, totalAmount: 5, minPerTarget: 1, maxPerTarget: { a: 2 } } })
    expect(selectCardInteraction(s, input('a'))).toMatchObject({
      isDistributeTarget: true, distributeAllocated: 2, distributeRemaining: 2, distributeMinPerTarget: 1, distributeMaxForCard: 2,
    })
    expect(selectCardInteraction(s, input('c'))).toMatchObject({ isDistributeTarget: false, distributeAllocated: 0, distributeRemaining: 0 })
  })

  it('answers the entity-object lists used by the payment modes', () => {
    const creatures = many('k').map((entityId) => ({ entityId }))
    const s = store({
      convokeSelectionState: { validCreatures: creatures, selectedCreatures: [{ entityId: id('k20'), payingColor: null }] },
      tapForPowerSelectionState: { validCreatures: creatures, selectedCreatures: [id('k3')] },
    })
    expect(selectCardInteraction(s, input('k20'))).toMatchObject({ isValidConvokeCreature: true, isSelectedConvokeCreature: true, isValidTapForPowerCreature: true, isSelectedTapForPowerCreature: false })
    expect(selectCardInteraction(s, input('nope'))).toMatchObject({ isValidConvokeCreature: false, isValidTapForPowerCreature: false })
  })
})

it('equality-group decisions highlight the narrowed selection pool', () => {
  const state = store({
    pendingDecision: { type: 'ChooseTargetsDecision', targetRequirements: [{ index: 0 }], legalTargets: { 0: [id('a'), id('b')] }, context: {} },
    decisionSelectionState: { validOptions: [id('a')], selectedOptions: [id('a')] },
  })
  const result = selectCardInteraction(state, input('b'))
  expect(result.isValidDecisionTarget).toBe(false)
  expect(result.isValidDecisionSelection).toBe(false)
})

describe('interactionSources', () => {
  it('keeps its reference through writes no interaction depends on', () => {
    const before = interactionSources(store())
    expect(interactionSources(store({ hoveredCardId: id('x') }))).toBe(before)
    expect(interactionSources(store({ gameState: { hotseat: false, combat: null, cards: { x: {} } } }))).toBe(before)
  })

  it('changes when an interaction starts and when the server declares attackers', () => {
    const idle = interactionSources(store())
    const targeting = interactionSources(store({ targetingState: { validTargets: [id('a')], selectedTargets: [], action: null } }))
    expect(targeting).not.toBe(idle)
    const attacked = interactionSources(store({ gameState: { hotseat: false, combat: { attackers: [{ creatureId: id('a') }] } } }))
    expect(attacked).not.toBe(targeting)
    expect(attacked.serverAttackers).toHaveLength(1)
  })
})
