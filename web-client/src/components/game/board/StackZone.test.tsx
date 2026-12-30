import { renderToStaticMarkup } from 'react-dom/server'
import { afterEach, describe, expect, it } from 'vitest'
import { SpectatorContext } from '@/contexts/SpectatorContext'
import { useGameStore } from '@/store/gameStore.ts'
import { useResponsive } from '@/hooks/useResponsive.ts'
import { entityId, ZoneType, type ClientCard, type ClientGameState, type LegalActionInfo } from '@/types'
import { TARGET_GLOW } from '@/styles/targetingColors.ts'
import { ResponsiveContext } from './shared'
import { StackDisplay } from './StackZone'

/**
 * The text box under the stack used to clamp an ability to five lines, so the Speed trigger read
 * "This ability triggers only once.." — a different rule from the one on the stack. These pin that
 * the whole text is rendered, never clipped, and that it is also offered on hover.
 */

const SPEED_TRIGGER =
  'Whenever one or more opponents lose life during your turn, if your speed is less than 4, ' +
  'your speed increases by 1. This ability triggers only once each turn.'

function stackWith(card: ClientCard): ClientGameState {
  return {
    viewingPlayerId: entityId('p1'),
    players: [{ playerId: entityId('p1'), name: 'Alice' }, { playerId: entityId('p2'), name: 'Bob' }],
    cards: { [card.id]: card },
    zones: [{ zoneId: { zoneType: ZoneType.STACK }, cardIds: [card.id] }],
  } as unknown as ClientGameState
}

function Harness() {
  return (
    <ResponsiveContext.Provider value={useResponsive()}>
      <StackDisplay />
    </ResponsiveContext.Provider>
  )
}

// Server rendering reads zustand's *initial* snapshot, not the live one, so the board is staged
// there and put back afterwards.
const initial = useGameStore.getInitialState()
const { gameState: initialGameState, legalActions: initialLegalActions } = initial
function stage(gameState: ClientGameState, legalActions: readonly LegalActionInfo[] = []) {
  Object.assign(initial, { gameState, legalActions })
}
afterEach(() => {
  Object.assign(initial, { gameState: initialGameState, legalActions: initialLegalActions, targetingState: null })
})

describe('stack ability text', () => {
  it('shows a long triggered ability whole, without a line clamp', () => {
    const trigger = {
      id: entityId('speed-trigger'),
      name: 'Speed trigger',
      typeLine: 'Triggered Ability',
      cardTypes: ['Ability'],
      subtypes: [],
      keywords: [],
      oracleText: SPEED_TRIGGER,
      controllerId: entityId('p1'),
      counters: {},
    } as unknown as ClientCard
    stage(stackWith(trigger))

    const html = renderToStaticMarkup(<Harness />)
    // Nothing on the stack is clamped — the old box was `-webkit-line-clamp: 5`.
    expect(html).not.toMatch(/line-clamp/i)
    // The full text is also on hover.
    expect(html).toContain(`title="${SPEED_TRIGGER}"`)
    expect(html).toContain('only once each turn.')
  })
})

describe('a spell with an ability of its own', () => {
  const storm = {
    id: entityId('storm'),
    name: 'Lightning Storm',
    typeLine: 'Instant',
    cardTypes: ['Instant'],
    subtypes: [],
    keywords: [],
    oracleText: '',
    controllerId: entityId('p2'),
    counters: { CHARGE: 4 },
  } as unknown as ClientCard
  const activate = {
    actionType: 'ActivateAbility',
    description: 'Discard a land card: Put two charge counters on Lightning Storm.',
    action: { type: 'ActivateAbility', playerId: 'p1', sourceId: 'storm', abilityId: 'a' },
    sourceZone: 'STACK',
  } as unknown as LegalActionInfo

  it('shows its counters', () => {
    stage(stackWith(storm))
    expect(renderToStaticMarkup(<Harness />)).toContain('title="Charge counters: 4"')
  })

  it('keeps its counters in the visible top strip when an ability covers it', () => {
    const ability = { ...storm, id: entityId('ability'), name: 'Lightning Storm ability', counters: {} } as ClientCard
    const state = stackWith(storm)
    stage({
      ...state,
      cards: { ...state.cards, [ability.id]: ability },
      zones: state.zones.map((zone) => ({ ...zone, cardIds: [storm.id, ability.id], size: 2 })),
    })
    const html = renderToStaticMarkup(<Harness />)
    expect(html).toContain('margin-left:auto"><div style="display:flex;gap:3px;pointer-events:auto"><div title="Charge counters: 4"')
  })

  it('glows only while the server offers the ability, and not while a target is being chosen', () => {
    stage(stackWith(storm))
    expect(renderToStaticMarkup(<Harness />)).not.toContain(TARGET_GLOW)
    stage(stackWith(storm), [activate])
    expect(renderToStaticMarkup(<Harness />)).toContain(TARGET_GLOW)
    Object.assign(initial, { targetingState: { validTargets: [], selectedTargets: [] } })
    expect(renderToStaticMarkup(<Harness />)).not.toContain(TARGET_GLOW)
  })
})

describe('portrait board choices', () => {
  function Portrait() {
    return (
      <ResponsiveContext.Provider value={{ ...useResponsive(), isMobile: true, viewportWidth: 390, viewportHeight: 844 }}>
        <StackDisplay />
      </ResponsiveContext.Provider>
    )
  }

  it('folds the resolving spell during proliferate but never hides an eligible stack item', () => {
    const spell = {
      id: entityId('spell'), name: 'Unnatural Restoration', typeLine: 'Sorcery',
      controllerId: entityId('p1'), counters: {}, keywords: [], subtypes: [], cardTypes: ['Sorcery'],
    } as unknown as ClientCard
    stage(stackWith(spell))
    const selection = { decisionId: 'proliferate', selectedOptions: [], validOptions: [entityId('giant')] }
    const original = initial.decisionSelectionState
    try {
      Object.assign(initial, { decisionSelectionState: selection })
      const folded = renderToStaticMarkup(<Portrait />)
      expect(folded).toContain('aria-expanded="false"')
      expect(folded).not.toContain('data-learn="stack"')
      expect(renderToStaticMarkup(<Harness />)).toContain('data-learn="stack"')
      selection.validOptions = [spell.id]
      expect(renderToStaticMarkup(<Portrait />)).toContain('data-learn="stack"')
    } finally {
      initial.decisionSelectionState = original
    }
  })
})

describe('watching someone else\'s stack', () => {
  const reanimation = {
    id: entityId('trigger'),
    name: 'Gravedigger trigger',
    typeLine: 'Triggered Ability',
    cardTypes: ['Ability'],
    subtypes: [],
    keywords: [],
    oracleText: 'Return target creature card from your graveyard to your hand.',
    controllerId: entityId('p1'),
    counters: {},
    abilityIdentity: { cardDefinitionId: 'Gravedigger', abilityId: 'etb' },
    targets: [{ type: 'Card', cardId: entityId('bears') }],
  } as unknown as ClientCard
  const bears = {
    id: entityId('bears'),
    name: 'Grizzly Bears',
    zone: { zoneType: ZoneType.GRAVEYARD, ownerId: entityId('p1') },
  } as unknown as ClientCard
  const board = (): ClientGameState => {
    const state = stackWith(reanimation)
    return { ...state, cards: { ...state.cards, [bears.id]: bears } }
  }

  function Spectating() {
    return (
      <SpectatorContext.Provider
        value={{ isSpectating: true, player1Id: 'p1', player2Id: 'p2', player1Name: 'Alice', player2Name: 'Bob' }}
      >
        <Harness />
      </SpectatorContext.Provider>
    )
  }

  it('offers yields to a player but not to a spectator', () => {
    stage(board())
    expect(renderToStaticMarkup(<Harness />)).toContain('Yield…')

    const { spectatingState } = initial
    try {
      stage(null as unknown as ClientGameState)
      Object.assign(initial, { spectatingState: { gameState: board() } })
      expect(renderToStaticMarkup(<Spectating />)).not.toContain('Yield…')
    } finally {
      Object.assign(initial, { spectatingState })
    }
  })

  it('names a graveyard target for a spectator by its owner', () => {
    stage(board())
    expect(renderToStaticMarkup(<Harness />)).toContain('Grizzly Bears (your graveyard)')

    const { spectatingState } = initial
    try {
      stage(null as unknown as ClientGameState)
      Object.assign(initial, { spectatingState: { gameState: board() } })
      expect(renderToStaticMarkup(<Spectating />)).toMatch(/Grizzly Bears \(Alice(&#x27;|')s graveyard\)/)
    } finally {
      Object.assign(initial, { spectatingState })
    }
  })
})
