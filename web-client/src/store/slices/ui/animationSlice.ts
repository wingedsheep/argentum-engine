/**
 * Animation sub-slice — handles card selection, hover, all 5 animation types,
 * revealed cards/hand, match intro, and auto-tap preview.
 */
import type { TableReveal } from '@/components/votes/tableReveal'
import { setHoverPosition } from '@/store/hoverPosition'
import type { ClashInfo } from '../handlers/clash'
import type { VoteBoard } from '../handlers/votes'
import type {
  SliceCreator,
  EntityId,
  DrawAnimation,
  DamageAnimation,
  RevealAnimation,
  CoinFlip,
  DiceRoll,
  FlipShow,
  RandomPickShow,
  TargetReselectedAnimation,
  MatchIntro,
  SubgameTransition,
} from '../types'

const BEHOLD_PULSE_FLOOR_MS = 2000

export interface AnimationSliceState {
  selectedCardId: EntityId | null
  hoveredCardId: EntityId | null
  isCardHeld: boolean
  autoTapPreview: readonly EntityId[] | null
  revealedHandCardIds: readonly EntityId[] | null
  revealedCardsInfo: {
    cardIds: readonly EntityId[]
    cardNames: readonly string[]
    imageUris: readonly (string | null)[]
    source: string | null
    isYourReveal: boolean
    /**
     * Whether each revealed card (parallel to cardIds) belongs to the viewing player. Present when
     * any card isn't the revealing player's own (Psychic Battle, clash, "target player reveals").
     */
    cardOwnerIsYours?: readonly boolean[]
    /**
     * Owner of each revealed card (parallel to cardIds), present alongside [cardOwnerIsYours].
     * Lets the overlay name *whose* cards these are.
     */
    cardOwnerIds?: readonly EntityId[]
    /** Player whose effect revealed the cards, not necessarily their owner; absent for locally-triggered reveals. */
    revealingPlayerId?: EntityId
    /** Reveals by several players were merged; [revealingPlayerId] is only the first of them. */
    multipleRevealers?: boolean
    fromZone?: string | null
    toZone?: string | null
    /** The cards came one by one until these turned up (possibly none); absent for an ordinary reveal. */
    soughtIds?: readonly EntityId[]
  } | null
  clashInfo: ClashInfo | null
  /** The vote being taken, or just finished. */
  voteBoard: VoteBoard | null
  dismissVoteBoard: () => void
  drawAnimations: readonly DrawAnimation[]
  damageAnimations: readonly DamageAnimation[]
  revealAnimations: readonly RevealAnimation[]
  coinFlips: readonly CoinFlip[]
  /** Rolls waiting to be shown, oldest first; the first is on screen. */
  diceRolls: readonly DiceRoll[]
  flipShow: FlipShow | null
  tableReveal: TableReveal | null
  dismissTableReveal: () => void
  randomPickShow: RandomPickShow | null
  targetReselectedAnimations: readonly TargetReselectedAnimation[]
  beholdPulses: readonly { cardId: EntityId; sourceName: string; floorUntil: number }[]
  matchIntro: MatchIntro | null
  subgameTransition: SubgameTransition | null
}

export interface AnimationSliceActions {
  selectCard: (cardId: EntityId | null) => void
  hoverCard: (cardId: EntityId | null, position?: { x: number; y: number }, held?: boolean) => void
  setAutoTapPreview: (preview: readonly EntityId[] | null) => void
  showRevealedHand: (cardIds: readonly EntityId[]) => void
  dismissRevealedHand: () => void
  showRevealedCards: (cardIds: readonly EntityId[], cardNames: readonly string[], imageUris: readonly (string | null)[], source: string | null, isYourReveal: boolean, fromZone?: string | null, toZone?: string | null) => void
  dismissRevealedCards: () => void
  dismissClash: () => void
  addDrawAnimation: (animation: DrawAnimation) => void
  removeDrawAnimation: (id: string) => void
  addDamageAnimation: (animation: DamageAnimation) => void
  removeDamageAnimation: (id: string) => void
  addRevealAnimation: (animation: RevealAnimation) => void
  removeRevealAnimation: (id: string) => void
  removeCoinFlip: (id: string) => void
  removeDiceRoll: (id: string) => void
  setFlipShow: (show: FlipShow | null) => void
  addTargetReselectedAnimation: (animation: TargetReselectedAnimation) => void
  removeTargetReselectedAnimation: (id: string) => void
  addBeholdPulse: (cardId: EntityId, sourceName: string) => void
  reconcileBeholdPulses: (stackItemNames: readonly string[]) => void
  setMatchIntro: (intro: MatchIntro) => void
  clearMatchIntro: () => void
  clearSubgameTransition: () => void
}

export type AnimationSlice = AnimationSliceState & AnimationSliceActions

export const createAnimationSlice: SliceCreator<AnimationSlice> = (set, get) => ({
  selectedCardId: null,
  hoveredCardId: null,
  isCardHeld: false,
  autoTapPreview: null,
  revealedHandCardIds: null,
  revealedCardsInfo: null,
  clashInfo: null,
  voteBoard: null,
  drawAnimations: [],
  damageAnimations: [],
  revealAnimations: [],
  coinFlips: [],
  diceRolls: [],
  flipShow: null,
  tableReveal: null,
  randomPickShow: null,
  targetReselectedAnimations: [],
  beholdPulses: [],
  matchIntro: null,
  subgameTransition: null,

  // Card selection actions
  selectCard: (cardId) => {
    // Opening a card's action menu drops any hover preview: the pointer is still over the card
    // that was clicked, and the preview would sit on top of the menu's buttons.
    set(cardId ? { selectedCardId: cardId, hoveredCardId: null, isCardHeld: false, autoTapPreview: null } : { selectedCardId: cardId })
  },

  hoverCard: (cardId, position, held = false) => {
    let autoTapPreview: readonly EntityId[] | null = null
    if (cardId) {
      const { legalActions, pendingDecision } = get()
      if (!pendingDecision) {
        const castAction = legalActions.find(
          (a) => a.action.type === 'CastSpell' && a.action.cardId === cardId
        )
        if (castAction?.autoTapPreview) {
          autoTapPreview = castAction.autoTapPreview
        } else {
          const turnFaceUpAction = legalActions.find(
            (a) => a.action.type === 'TurnFaceUp' && a.action.sourceId === cardId
          )
          if (turnFaceUpAction?.autoTapPreview) {
            autoTapPreview = turnFaceUpAction.autoTapPreview
          }
        }
      }
    }
    // Entering (or leaving) a card is a real change of *what* is previewed — apply it now rather
    // than on the next frame.
    setHoverPosition(position ?? null)
    set({ hoveredCardId: cardId, isCardHeld: held, autoTapPreview })
  },

  setAutoTapPreview: (preview) => {
    set({ autoTapPreview: preview })
  },

  // Revealed cards actions
  showRevealedHand: (cardIds) => {
    set({ revealedHandCardIds: cardIds })
  },

  dismissRevealedHand: () => {
    set({ revealedHandCardIds: null })
  },

  showRevealedCards: (cardIds, cardNames, imageUris, source, isYourReveal, fromZone, toZone) => {
    set({
      revealedCardsInfo: {
        cardIds,
        cardNames,
        imageUris,
        source,
        isYourReveal,
        ...(fromZone !== undefined ? { fromZone } : {}),
        ...(toZone !== undefined ? { toZone } : {}),
      },
    })
  },

  dismissRevealedCards: () => {
    set({ revealedCardsInfo: null })
  },

  dismissVoteBoard: () => set({ voteBoard: null }),

  dismissClash: () => {
    set({ clashInfo: null })
  },

  // Animation actions
  addDrawAnimation: (animation) => {
    set((state) => ({
      drawAnimations: [...state.drawAnimations, animation],
    }))
  },

  removeDrawAnimation: (id) => {
    set((state) => ({
      drawAnimations: state.drawAnimations.filter((a) => a.id !== id),
    }))
  },

  addDamageAnimation: (animation) => {
    set((state) => ({
      damageAnimations: [...state.damageAnimations, animation],
    }))
  },

  removeDamageAnimation: (id) => {
    set((state) => ({
      damageAnimations: state.damageAnimations.filter((a) => a.id !== id),
    }))
  },

  addRevealAnimation: (animation) => {
    set((state) => ({
      revealAnimations: [...state.revealAnimations, animation],
    }))
  },

  removeRevealAnimation: (id) => {
    set((state) => ({
      revealAnimations: state.revealAnimations.filter((a) => a.id !== id),
    }))
  },

  setFlipShow: (show) => set({ flipShow: show }),

  dismissTableReveal: () => set({ tableReveal: null }),

  removeDiceRoll: (id) => {
    set((state) => ({ diceRolls: state.diceRolls.filter((r) => r.id !== id) }))
  },

  removeCoinFlip: (id) => {
    set((state) => ({ coinFlips: state.coinFlips.filter((f) => f.id !== id) }))
  },

  addTargetReselectedAnimation: (animation) => {
    set((state) => ({
      targetReselectedAnimations: [...state.targetReselectedAnimations, animation],
    }))
  },

  removeTargetReselectedAnimation: (id) => {
    set((state) => ({
      targetReselectedAnimations: state.targetReselectedAnimations.filter((a) => a.id !== id),
    }))
  },

  addBeholdPulse: (cardId, sourceName) => {
    const floorUntil = Date.now() + BEHOLD_PULSE_FLOOR_MS
    set((state) => (
      state.beholdPulses.some((p) => p.cardId === cardId && p.sourceName === sourceName)
        ? state
        : { beholdPulses: [...state.beholdPulses, { cardId, sourceName, floorUntil }] }
    ))
    // If the beholding spell auto-resolves before the next state update, the stack
    // will no longer contain the source when reconcile runs. Reschedule a reconcile
    // after the floor elapses so the pulse stays visible for at least BEHOLD_PULSE_FLOOR_MS.
    setTimeout(() => {
      const gameState = get().gameState
      if (!gameState) {
        get().reconcileBeholdPulses([])
        return
      }
      const stackZone = gameState.zones.find((z) => z.zoneId.zoneType === 'Stack')
      const stackItemNames = (stackZone?.cardIds ?? [])
        .map((id) => gameState.cards[id]?.name)
        .filter((n): n is string => typeof n === 'string')
      get().reconcileBeholdPulses(stackItemNames)
    }, BEHOLD_PULSE_FLOOR_MS + 50)
  },

  reconcileBeholdPulses: (stackItemNames) => {
    set((state) => {
      if (state.beholdPulses.length === 0) return state
      const names = new Set(stackItemNames)
      const now = Date.now()
      const kept = state.beholdPulses.filter((p) => names.has(p.sourceName) || p.floorUntil > now)
      return kept.length === state.beholdPulses.length ? state : { beholdPulses: kept }
    })
  },

  setMatchIntro: (intro) => {
    set({ matchIntro: intro })
  },

  clearMatchIntro: () => {
    set({ matchIntro: null })
  },

  clearSubgameTransition: () => {
    set({ subgameTransition: null })
  },
})
