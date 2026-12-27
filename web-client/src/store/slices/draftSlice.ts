/**
 * Draft slice - handles sealed deck building and drafting logic.
 */
import type { DraftSelections } from '@/types'
import type { SliceCreator, DeckBuildingState, PickScore, AutoBuildResult } from './types'
import {
  createCreateSealedGameMessage,
  createJoinSealedGameMessage,
  createSubmitSealedDeckMessage,
  createUnsubmitDeckMessage,
  createMakePickMessage,
  createWinstonTakePileMessage,
  createWinstonSkipPileMessage,
  createGridDraftPickMessage,
} from '@/types'
import { trackEvent } from '@/utils/analytics.ts'
import {
  suggestPick as apiSuggestPick,
  autoBuildDeck as apiAutoBuildDeck,
} from '@/api/aiAssist'
import { getWebSocket, saveDeckState, saveDraftSelections } from './shared'
import { sameDeck, type AssistUndo, type DeckSnapshot } from './assistDeck'
import { rulesFromLobbySettings } from '@/components/lobby/axes'

export type { PickScore }

/**
 * Split a built decklist (name → count, spells + basics mixed) into the flat non-land card list and
 * basic-land counts that {@link DraftSliceActions.setDeck} expects. `basicNames` are the pool's basic
 * land names; everything else is treated as a deck card with one entry per copy.
 */
function splitDeckList(
  deckList: Readonly<Record<string, number>>,
  basicNames: ReadonlySet<string>,
): { deck: string[]; landCounts: Record<string, number> } {
  const deck: string[] = []
  const landCounts: Record<string, number> = {}
  for (const [name, count] of Object.entries(deckList)) {
    if (basicNames.has(name)) {
      landCounts[name] = count
    } else {
      for (let i = 0; i < count; i++) deck.push(name)
    }
  }
  return { deck, landCounts }
}

export interface DraftSliceState {
  deckBuildingState: DeckBuildingState | null
  /**
   * AI "Suggest Pick" results for the current pack: card name → score/reason. Null until the player
   * asks for a suggestion; cleared by the draft handlers when the pack changes.
   */
  pickScores: Readonly<Record<string, PickScore>> | null
  /** Card names the AI recommends taking this pick (highlighted in the pack grid). */
  recommendedPick: readonly string[]
  /** True while a suggest-pick / auto-build request is in flight. */
  aiAssistBusy: boolean
  /** Last AI-assist error message (e.g. assistance disabled), or null. */
  aiAssistError: string | null
  /** Candidate decks + applied index from the most recent Auto-build, or null until one runs. */
  autoBuildResult: AutoBuildResult | null
  /** Engine the player selected in the draft "Suggest Pick" dropdown; persists across edits. */
  draftAdvisorId: string | null
  /** Engine the player selected in the deckbuild "Auto-build" dropdown; persists across edits. */
  deckbuildAdvisorId: string | null
  /**
   * Per-card AI scores for the deck builder pool: card name → score/reason. Null until the player
   * asks for them; persists across edits (re-score to refresh) so the badges stay visible.
   */
  deckCardScores: Readonly<Record<string, PickScore>> | null
  /** The deck the card scores were computed against (their colour context), to tell when they're stale. */
  deckCardScoresContext: DeckSnapshot | null
  /** Which deck-builder request `aiAssistBusy` is for, so the UI can say what it's waiting on. */
  deckAssistTask: 'build' | 'score' | null
  /** The deck before the last Auto-build, for Undo. */
  assistUndo: AssistUndo | null
}

export interface DraftSliceActions {
  createSealedGame: (setCode: string) => void
  joinSealedGame: (sessionId: string) => void
  addCardToDeck: (cardName: string) => void
  removeCardFromDeck: (cardName: string) => void
  clearDeck: () => void
  setLandCount: (landType: string, count: number) => void
  setDeck: (deck: readonly string[], landCounts: Record<string, number>) => void
  /**
   * Set the commander designation for Commander Draft / Sealed lobbies: none, one, or a partner
   * pair (CR 702.124). Further names are ignored.
   */
  setCommanders: (cardNames: readonly string[]) => void
  /** Remember the pregame choices, so they survive leaving the deck builder and a page refresh. */
  setDraftSelections: (draftSelections: DraftSelections | undefined) => void
  submitSealedDeck: (draftSelections?: DraftSelections) => void
  unsubmitDeck: () => void
  makePick: (cardNames: string[], draftAction?: number, revision?: number) => void
  winstonTakePile: () => void
  winstonSkipPile: () => void
  gridDraftPick: (selection: string) => void
  /** Ask the chosen AI engine to score the current pack and recommend the best pick(s). */
  suggestPick: (advisorId?: string) => Promise<void>
  /** Clear the current pick suggestion overlay. */
  clearPickSuggestion: () => void
  /** Build (empty deck) or complete (partial deck) the deck from the pool with the chosen engine. */
  autoBuildDeck: (advisorId?: string) => Promise<void>
  /** Switch the deck to a different Auto-build candidate (by index into `autoBuildResult.options`). */
  applyAutoBuildOption: (index: number) => void
  /** Remember the selected draft "Suggest Pick" engine. */
  setDraftAdvisorId: (advisorId: string | null) => void
  /** Remember the selected deckbuild "Auto-build" engine. */
  setDeckbuildAdvisorId: (advisorId: string | null) => void
  /** Score every card in the deck-builder pool with the chosen engine (deck = colour context). */
  scoreDeckCards: (advisorId?: string) => Promise<void>
  /** Hide the deck-builder per-card score badges. */
  clearDeckCardScores: () => void
  /** Replace the deck with an Auto-build, remembering the deck it replaced so it can be undone. */
  applyAssistDeck: (deck: readonly string[], landCounts: Record<string, number>) => void
  /** Restore the deck from before the last Auto-build. */
  undoAssistDeck: () => void
  /** Dismiss the Auto-build outcome (its build choices and Undo). */
  clearAutoBuildResult: () => void
  /** Dismiss the last AI-assist error. */
  clearAiAssistError: () => void
}

export type DraftSlice = DraftSliceState & DraftSliceActions

export const createDraftSlice: SliceCreator<DraftSlice> = (set, get) => ({
  // Initial state
  deckBuildingState: null,
  pickScores: null,
  recommendedPick: [],
  aiAssistBusy: false,
  aiAssistError: null,
  autoBuildResult: null,
  draftAdvisorId: null,
  deckbuildAdvisorId: null,
  deckCardScores: null,
  deckCardScoresContext: null,
  deckAssistTask: null,
  assistUndo: null,

  // Actions
  createSealedGame: (setCode) => {
    trackEvent('sealed_game_created', { set_code: setCode })
    getWebSocket()?.send(createCreateSealedGameMessage(setCode))
  },

  joinSealedGame: (sessionId) => {
    getWebSocket()?.send(createJoinSealedGameMessage(sessionId))
  },

  addCardToDeck: (cardName) => {
    set((state) => {
      if (!state.deckBuildingState) return state

      // Enforce the lobby's copy cap, if any (basic lands are managed via landCounts)
      const cap = state.deckBuildingState.maxCopiesPerCard
      const currentCount = state.deckBuildingState.deck.filter((c) => c === cardName).length
      if (cap != null && currentCount >= cap) return state

      const newDeck = [...state.deckBuildingState.deck, cardName]
      saveDeckState(newDeck, state.deckBuildingState.landCounts)

      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          deck: newDeck,
        },
      }
    })
  },

  removeCardFromDeck: (cardName) => {
    set((state) => {
      if (!state.deckBuildingState) return state

      const index = state.deckBuildingState.deck.indexOf(cardName)
      if (index === -1) return state

      const newDeck = [...state.deckBuildingState.deck]
      newDeck.splice(index, 1)
      saveDeckState(newDeck, state.deckBuildingState.landCounts)

      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          deck: newDeck,
        },
      }
    })
  },

  clearDeck: () => {
    set((state) => {
      if (!state.deckBuildingState) return state

      const emptyLandCounts = Object.fromEntries(
        Object.keys(state.deckBuildingState.landCounts).map((k) => [k, 0])
      )
      saveDeckState([], emptyLandCounts)

      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          deck: [],
          landCounts: emptyLandCounts,
        },
      }
    })
  },

  setLandCount: (landType, count) => {
    set((state) => {
      if (!state.deckBuildingState) return state

      const newLandCounts = {
        ...state.deckBuildingState.landCounts,
        [landType]: Math.max(0, count),
      }
      saveDeckState(state.deckBuildingState.deck, newLandCounts)

      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          landCounts: newLandCounts,
        },
      }
    })
  },

  setDeck: (deck, landCounts) => {
    set((state) => {
      if (!state.deckBuildingState) return state

      // Cap each non-basic card at the available pool count and at the lobby's copy cap, if any.
      const poolCounts: Record<string, number> = {}
      for (const card of state.deckBuildingState.cardPool) {
        poolCounts[card.name] = (poolCounts[card.name] ?? 0) + 1
      }

      const requested: Record<string, number> = {}
      for (const name of deck) {
        requested[name] = (requested[name] ?? 0) + 1
      }

      const newDeck: string[] = []
      for (const [name, requestedCount] of Object.entries(requested)) {
        const cap = Math.min(poolCounts[name] ?? 0, state.deckBuildingState.maxCopiesPerCard ?? Infinity)
        const final = Math.min(requestedCount, cap)
        for (let i = 0; i < final; i++) newDeck.push(name)
      }

      // Sanitize land counts: only keep known basic land keys, clamp to >= 0.
      const baseLandKeys = Object.keys(state.deckBuildingState.landCounts)
      const newLandCounts: Record<string, number> = {}
      for (const key of baseLandKeys) {
        newLandCounts[key] = Math.max(0, landCounts[key] ?? 0)
      }
      // Allow extra basic land names that the server's basicLands set knows about.
      for (const card of state.deckBuildingState.basicLands) {
        if (!(card.name in newLandCounts)) {
          newLandCounts[card.name] = Math.max(0, landCounts[card.name] ?? 0)
        }
      }

      saveDeckState(newDeck, newLandCounts)

      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          deck: newDeck,
          landCounts: newLandCounts,
        },
      }
    })
  },

  setCommanders: (cardNames) => {
    set((state) => {
      if (!state.deckBuildingState) return state
      return {
        deckBuildingState: {
          ...state.deckBuildingState,
          commander: cardNames[0] ?? null,
          secondCommander: cardNames[1] ?? null,
        },
      }
    })
  },

  setDraftSelections: (draftSelections) => {
    const { deckBuildingState } = get()
    if (!deckBuildingState || deckBuildingState.draftSelections === draftSelections) return
    saveDraftSelections(draftSelections)
    set({ deckBuildingState: { ...deckBuildingState, draftSelections } })
  },

  submitSealedDeck: (draftSelections) => {
    const { deckBuildingState } = get()
    if (!deckBuildingState) return

    const deckList: Record<string, number> = {}

    // Count non-land cards
    for (const cardName of deckBuildingState.deck) {
      deckList[cardName] = (deckList[cardName] || 0) + 1
    }

    // Add basic lands
    for (const [landType, count] of Object.entries(deckBuildingState.landCounts)) {
      if (count > 0) {
        deckList[landType] = count
      }
    }

    // Commander is sent both as the dedicated field and merged into deckList — the server's
    // stripCommanderFromCards subtracts the merged copy when building Deck.cards. The
    // DeckBuilderOverlay invariant ("commander must be in state.deck", enforced by the
    // clearing effect) means the commander is already counted from `deckBuildingState.deck`
    // above, so only add the +1 when it isn't — otherwise the server strips one too few and
    // the pool gets allocated twice for the commander, surfacing as "not enough copies of
    // your commander" on a singleton sealed pool.
    // A partner pair's second commander (CR 702.124) follows the same rule.
    const commander = deckBuildingState.commander
    const secondCommander = commander ? deckBuildingState.secondCommander : null
    const commanders = [commander, secondCommander].filter((c): c is string => !!c)
    let commandersOutsideDeck = 0
    for (const name of commanders) {
      if (!(name in deckList)) {
        deckList[name] = 1
        commandersOutsideDeck++
      }
    }

    const landCount = Object.values(deckBuildingState.landCounts).reduce((a, b) => a + b, 0)
    trackEvent('sealed_deck_submitted', {
      deck_size: deckBuildingState.deck.length + landCount + commandersOutsideDeck,
      land_count: landCount,
      nonland_count: deckBuildingState.deck.length,
    })
    getWebSocket()?.send(
      createSubmitSealedDeckMessage(deckList, commander, undefined, undefined, undefined, secondCommander, undefined, undefined, draftSelections),
    )
  },

  unsubmitDeck: () => {
    getWebSocket()?.send(createUnsubmitDeckMessage())
  },

  makePick: (cardNames, draftAction, revision) => {
    if (cardNames.length) trackEvent('draft_pick_made', { card_names: cardNames })
    getWebSocket()?.send(createMakePickMessage(cardNames, draftAction, revision))
  },

  winstonTakePile: () => {
    trackEvent('winston_take_pile')
    getWebSocket()?.send(createWinstonTakePileMessage())
  },

  winstonSkipPile: () => {
    trackEvent('winston_skip_pile')
    getWebSocket()?.send(createWinstonSkipPileMessage())
  },

  gridDraftPick: (selection) => {
    trackEvent('grid_draft_pick', { selection })
    getWebSocket()?.send(createGridDraftPickMessage(selection))
  },

  suggestPick: async (advisorId) => {
    const { lobbyState } = get()
    const draft = lobbyState?.draftState
    if (!draft || draft.currentPack.length === 0) return

    trackEvent('draft_suggest_pick', { advisor: advisorId ?? 'default' })
    // Remember which pack this request is for; if the pack advances (pick timer fires, or the
    // player picks) while the request is in flight, a late response must not write the previous
    // pack's scores onto the new pack.
    const requestedPack = draft.packNumber
    const requestedPick = draft.pickNumber
    set({ aiAssistBusy: true, aiAssistError: null })
    try {
      const advice = await apiSuggestPick({
        lobbyId: lobbyState?.lobbyId ?? null,
        advisorId: advisorId ?? null,
        pack: draft.currentPack.map((c) => c.name),
        pickedSoFar: draft.pickedCards.map((c) => c.name),
        packNumber: draft.packNumber,
        pickNumber: draft.pickNumber,
        picksRequired: draft.picksPerRound,
        setCodes: lobbyState?.settings.setCodes ?? [],
      })
      const current = get().lobbyState?.draftState
      if (!current || current.packNumber !== requestedPack || current.pickNumber !== requestedPick) {
        // The pack moved on while we were waiting — drop this stale result, but clear the spinner.
        set({ aiAssistBusy: false })
        return
      }
      const scores: Record<string, PickScore> = {}
      for (const s of advice.scores) scores[s.cardName] = { score: s.score, reason: s.reason }
      set({ pickScores: scores, recommendedPick: advice.recommended, aiAssistBusy: false })
    } catch (e) {
      set({
        aiAssistBusy: false,
        aiAssistError: e instanceof Error ? e.message : 'Suggestion failed',
        pickScores: null,
        recommendedPick: [],
      })
    }
  },

  clearPickSuggestion: () => set({ pickScores: null, recommendedPick: [], aiAssistError: null }),

  autoBuildDeck: async (advisorId) => {
    const { deckBuildingState, lobbyState } = get()
    if (!deckBuildingState) return

    trackEvent('deckbuild_auto_build', { advisor: advisorId ?? 'default' })
    set({ aiAssistBusy: true, aiAssistError: null, deckAssistTask: 'build' })
    try {
      // Treat the player's current deck (non-land picks + basic lands) as locked, so an empty deck
      // builds fresh and a partial deck is completed without dropping their existing cards.
      const lockedDeck: Record<string, number> = {}
      for (const name of deckBuildingState.deck) lockedDeck[name] = (lockedDeck[name] ?? 0) + 1
      for (const [land, count] of Object.entries(deckBuildingState.landCounts)) {
        if (count > 0) lockedDeck[land] = (lockedDeck[land] ?? 0) + count
      }

      // Auto-build targets the deck size the lobby will actually validate against, so it follows the
      // Rules axis rather than the pack format — a Commander game over ordinary draft packs still
      // wants 60 cards, not 40.
      const isCommander = lobbyState !== null &&
        rulesFromLobbySettings(lobbyState.settings) === 'COMMANDER'
      const targetSize = isCommander ? lobbyState?.settings.deckSizeMin ?? 60 : 40

      const result = await apiAutoBuildDeck({
        lobbyId: lobbyState?.lobbyId ?? null,
        advisorId: advisorId ?? null,
        pool: deckBuildingState.cardPool.filter((c) => !c.conspiracy).map((c) => c.name),
        basics: deckBuildingState.basicLands.map((c) => c.name),
        lockedDeck,
        targetSize,
        setCodes: lobbyState?.settings.setCodes ?? [],
      })

      if (result.builds.length === 0) {
        set({ aiAssistBusy: false, deckAssistTask: null, aiAssistError: 'Auto-build produced no deck', autoBuildResult: null })
        return
      }

      // Apply the recommended build immediately; keep every candidate so the player can switch.
      const applied = Math.min(Math.max(result.recommended, 0), result.builds.length - 1)
      const basicNames = new Set(deckBuildingState.basicLands.map((c) => c.name))
      const { deck, landCounts } = splitDeckList(result.builds[applied]!.deckList, basicNames)
      get().applyAssistDeck(deck, landCounts)
      set({
        aiAssistBusy: false,
        deckAssistTask: null,
        autoBuildResult: {
          advisorId: result.advisorId,
          options: result.builds.map((b) => ({
            score: b.score,
            archetype: b.archetype,
            colors: b.colors,
            deckList: b.deckList,
          })),
          appliedIndex: applied,
        },
      })
    } catch (e) {
      set({
        aiAssistBusy: false,
        deckAssistTask: null,
        aiAssistError: e instanceof Error ? e.message : 'Auto-build failed',
        autoBuildResult: null,
      })
    }
  },

  applyAutoBuildOption: (index) => {
    const { deckBuildingState, autoBuildResult } = get()
    if (!deckBuildingState || !autoBuildResult) return
    const option = autoBuildResult.options[index]
    if (!option) return

    // Re-applying the build already on the table is a no-op unless the player has edited it since.
    const basicNames = new Set(deckBuildingState.basicLands.map((c) => c.name))
    const { deck, landCounts } = splitDeckList(option.deckList, basicNames)
    get().applyAssistDeck(deck, landCounts)
    set({ autoBuildResult: { ...autoBuildResult, appliedIndex: index } })
  },

  setDraftAdvisorId: (advisorId) => set({ draftAdvisorId: advisorId }),
  setDeckbuildAdvisorId: (advisorId) => set({ deckbuildAdvisorId: advisorId }),

  scoreDeckCards: async (advisorId) => {
    const { deckBuildingState, lobbyState } = get()
    if (!deckBuildingState) return

    trackEvent('deckbuild_score_cards', { advisor: advisorId ?? 'default' })
    set({ aiAssistBusy: true, aiAssistError: null, deckAssistTask: 'score' })
    try {
      // Score every distinct pool card via the per-card scorer, using the current deck as colour
      // context (the suggest-pick endpoint returns a score for every card in `pack`).
      const poolNames = Array.from(new Set(deckBuildingState.cardPool.map((c) => c.name)))
      const advice = await apiSuggestPick({
        lobbyId: lobbyState?.lobbyId ?? null,
        advisorId: advisorId ?? null,
        pack: poolNames,
        pickedSoFar: deckBuildingState.deck,
        packNumber: 1,
        pickNumber: 1,
        picksRequired: 1,
        setCodes: lobbyState?.settings.setCodes ?? [],
      })
      const scores: Record<string, PickScore> = {}
      for (const s of advice.scores) scores[s.cardName] = { score: s.score, reason: s.reason }
      set({
        deckCardScores: scores,
        deckCardScoresContext: {
          deck: deckBuildingState.deck,
          landCounts: deckBuildingState.landCounts,
        },
        aiAssistBusy: false,
        deckAssistTask: null,
      })
    } catch (e) {
      set({
        aiAssistBusy: false,
        deckAssistTask: null,
        aiAssistError: e instanceof Error ? e.message : 'Scoring failed',
        deckCardScores: null,
        deckCardScoresContext: null,
      })
    }
  },

  clearDeckCardScores: () => set({ deckCardScores: null, deckCardScoresContext: null }),

  applyAssistDeck: (deck, landCounts) => {
    const { deckBuildingState, assistUndo } = get()
    if (!deckBuildingState) return
    const before: DeckSnapshot = { deck: deckBuildingState.deck, landCounts: deckBuildingState.landCounts }
    // Switching between Auto-build's candidates without touching the deck in between keeps the
    // original deck as the undo point, so Undo always means "my deck".
    const previous = assistUndo && sameDeck(before, assistUndo.applied) ? assistUndo.previous : before
    get().setDeck(deck, landCounts)
    const after = get().deckBuildingState
    if (!after) return
    set({ assistUndo: { previous, applied: { deck: after.deck, landCounts: after.landCounts } } })
  },

  undoAssistDeck: () => {
    const { assistUndo } = get()
    if (!assistUndo) return
    get().setDeck(assistUndo.previous.deck, { ...assistUndo.previous.landCounts })
    set({ assistUndo: null, autoBuildResult: null })
  },

  clearAutoBuildResult: () => set({ autoBuildResult: null, assistUndo: null }),

  clearAiAssistError: () => set({ aiAssistError: null }),
})
