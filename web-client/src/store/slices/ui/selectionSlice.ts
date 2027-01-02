/**
 * Selection sub-slice — handles X cost, convoke, crew, delve, mana color,
 * decision selection, and mana source selection flows.
 */
import { compatibleSelectionPool } from '@/utils/selectionGroups'
import { wouldExceedTotalCaps } from '@/utils/targeting'
import { decisionInteractionEpoch } from '@/network/liveAction'
import { targetEntityId } from './pipelinePhases'
import type {
  SliceCreator,
  EntityId,
  ModalModeSelectionState,
  XSelectionState,
  BlightVariableSelectionState,
  PayXLifeSelectionState,
  ConvokeSelectionState,
  TapForGenericSelectionState,
  HarmonizeSelectionState,
  TapForPowerSelectionState,
  DelveSelectionState,
  ManaColorSelectionState,
  DecisionSelectionState,
  ManaSelectionState,
  ConvokeCreatureSelection,
} from '../types'
import type { ChosenTarget, LegalActionInfo } from '@/types'
import {
  parseManaCost as parseManaCostUtil,
  getRemainingCostSymbols,
  computeAutoTapPreview,
  reduceCostByHarmonizeTap,
  trimAutoTapPreview,
  manaCostAfterPhyrexianLife,
  defaultPhyrexianLifePips,
  estimatedShortfall,
  materializeX,
  restrictedXOwed,
  withRestrictedX,
  phyrexianLifePaymentColors,
} from '@/utils/manaCost'

/** Mirrors `CostCalculator.TARGET_PRICE_MATCHED_STRIDE`: how a per-target price key packs matched targets. */
const TARGET_PRICE_MATCHED_STRIDE = 1000


/** Every colour (WUBRG pip letter) the player's sources or floating mana could pay a pip with. */
function availableManaColors(
  sources: readonly { producesColors?: readonly string[] }[],
  pool: { white: number; blue: number; black: number; red: number; green: number } | undefined,
): Set<string> {
  const colors = new Set(sources.flatMap((s) => s.producesColors ?? []))
  if (pool) {
    if (pool.white > 0) colors.add('W')
    if (pool.blue > 0) colors.add('U')
    if (pool.black > 0) colors.add('B')
    if (pool.red > 0) colors.add('R')
    if (pool.green > 0) colors.add('G')
  }
  return colors
}

export interface SelectionSliceState {
  modalModeSelectionState: ModalModeSelectionState | null
  xSelectionState: XSelectionState | null
  blightVariableSelectionState: BlightVariableSelectionState | null
  payXLifeSelectionState: PayXLifeSelectionState | null
  convokeSelectionState: ConvokeSelectionState | null
  tapForGenericSelectionState: TapForGenericSelectionState | null
  harmonizeSelectionState: HarmonizeSelectionState | null
  tapForPowerSelectionState: TapForPowerSelectionState | null
  delveSelectionState: DelveSelectionState | null
  manaColorSelectionState: ManaColorSelectionState | null
  decisionSelectionState: DecisionSelectionState | null
  manaSelectionState: ManaSelectionState | null
}

export interface SelectionSliceActions {
  startModalModeSelection: (state: ModalModeSelectionState) => void
  confirmModalModeSelection: (interactionEpoch: string | null, chosenModes: number[]) => void
  cancelModalModeSelection: (interactionEpoch: string | null) => void
  startXSelection: (state: XSelectionState) => void
  updateXValue: (x: number) => void
  cancelXSelection: (interactionEpoch: string | null) => void
  confirmXSelection: (interactionEpoch: string | null) => void
  startBlightVariableSelection: (state: BlightVariableSelectionState) => void
  updateBlightVariableX: (x: number) => void
  cancelBlightVariableSelection: (interactionEpoch: string | null) => void
  confirmBlightVariableSelection: (interactionEpoch: string | null) => void
  startPayXLifeSelection: (state: PayXLifeSelectionState) => void
  updatePayXLifeX: (x: number) => void
  cancelPayXLifeSelection: (interactionEpoch: string | null) => void
  confirmPayXLifeSelection: (interactionEpoch: string | null) => void
  startConvokeSelection: (state: ConvokeSelectionState) => void
  toggleConvokeCreature: (entityId: EntityId, name: string, payingColor: string | null) => void
  cancelConvokeSelection: (interactionEpoch: string | null) => void
  confirmConvokeSelection: (interactionEpoch: string | null) => void
  startTapForGenericSelection: (state: TapForGenericSelectionState) => void
  toggleTapForGenericPermanent: (entityId: EntityId) => void
  cancelTapForGenericSelection: (interactionEpoch: string | null) => void
  confirmTapForGenericSelection: (interactionEpoch: string | null) => void
  startHarmonizeSelection: (state: HarmonizeSelectionState) => void
  toggleHarmonizeCreature: (entityId: EntityId) => void
  cancelHarmonizeSelection: (interactionEpoch: string | null) => void
  confirmHarmonizeSelection: (interactionEpoch: string | null) => void
  startTapForPowerSelection: (state: TapForPowerSelectionState) => void
  toggleTapForPowerCreature: (entityId: EntityId) => void
  setTapForPowerCreatures: (entityIds: readonly EntityId[]) => void
  cancelTapForPowerSelection: (interactionEpoch: string | null) => void
  confirmTapForPowerSelection: (interactionEpoch: string | null) => void
  startDelveSelection: (state: DelveSelectionState) => void
  toggleDelveCard: (entityId: EntityId) => void
  cancelDelveSelection: (interactionEpoch: string | null) => void
  confirmDelveSelection: (interactionEpoch: string | null) => void
  startManaColorSelection: (state: ManaColorSelectionState) => void
  confirmManaColorSelection: (interactionEpoch: string | null, color: string) => void
  cancelManaColorSelection: (interactionEpoch: string | null) => void
  startDecisionSelection: (state: DecisionSelectionState) => void
  toggleDecisionSelection: (cardId: EntityId) => void
  decrementDecisionSelection: (cardId: EntityId) => void
  /** Replace the whole pick at once (quick-select "All" / "Recommended" / "Clear"). Ids outside the pool are dropped. */
  setDecisionSelection: (cardIds: readonly EntityId[]) => void
  cancelDecisionSelection: (decisionId: string) => void
  confirmDecisionSelection: (decisionId: string) => void
  startManaSelection: (actionInfo: LegalActionInfo) => void
  toggleManaSource: (entityId: EntityId) => void
  togglePhyrexianLifePayment: (pipIndex: number) => void
  cancelManaSelection: (interactionEpoch: string | null) => void
  confirmManaSelection: (
    interactionEpoch: string | null,
    selection: ManaSelectionState,
    executeAction: (actionInfo: LegalActionInfo) => void,
  ) => void
}

export type SelectionSlice = SelectionSliceState & SelectionSliceActions

export const createSelectionSlice: SliceCreator<SelectionSlice> = (set, get) => ({
  modalModeSelectionState: null,
  xSelectionState: null,
  blightVariableSelectionState: null,
  payXLifeSelectionState: null,
  convokeSelectionState: null,
  tapForGenericSelectionState: null,
  harmonizeSelectionState: null,
  tapForPowerSelectionState: null,
  delveSelectionState: null,
  manaColorSelectionState: null,
  decisionSelectionState: null,
  manaSelectionState: null,

  // Choose-N modal (Spree) mode selection — confirm advances the cast pipeline with the
  // chosen mode subset; the panel component owns its own draft selection state.
  startModalModeSelection: (modalModeSelectionState) => {
    set({ modalModeSelectionState })
  },

  confirmModalModeSelection: (interactionEpoch, chosenModes) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { modalModeSelectionState, pipelineState, advancePipeline } = get()
    if (!modalModeSelectionState || !pipelineState) return
    set({ modalModeSelectionState: null })
    advancePipeline({ type: 'modalModes', chosenModes })
  },

  cancelModalModeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ modalModeSelectionState: null })
  },

  // X cost selection actions
  startXSelection: (xSelectionState) => {
    set({ xSelectionState })
  },

  updateXValue: (x) => {
    set((state) => {
      if (!state.xSelectionState) return state
      return {
        xSelectionState: {
          ...state.xSelectionState,
          selectedX: x,
        },
      }
    })
  },

  cancelXSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ xSelectionState: null })
  },

  confirmXSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { xSelectionState, pipelineState } = get()
    if (!xSelectionState || !pipelineState) return

    set({ xSelectionState: null })
    if (xSelectionState.isAdditionalManaForCounters) {
      get().advancePipeline({ type: 'additionalManaForCounters', amount: xSelectionState.selectedX })
      return
    }
    get().advancePipeline({
      type: 'xSelection',
      xValue: xSelectionState.selectedX,
      ...(xSelectionState.isRepeatCount ? { isRepeatCount: true } : {}),
    })
  },

  // BlightVariable selection actions
  startBlightVariableSelection: (blightVariableSelectionState) => {
    set({ blightVariableSelectionState })
  },

  updateBlightVariableX: (x) => {
    set((state) => {
      if (!state.blightVariableSelectionState) return state
      const clamped = Math.max(0, Math.min(state.blightVariableSelectionState.maxX, x))
      return {
        blightVariableSelectionState: {
          ...state.blightVariableSelectionState,
          selectedX: clamped,
        },
      }
    })
  },

  cancelBlightVariableSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ blightVariableSelectionState: null })
  },

  confirmBlightVariableSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { blightVariableSelectionState, pipelineState } = get()
    if (!blightVariableSelectionState || !pipelineState) return
    const { selectedX } = blightVariableSelectionState
    set({ blightVariableSelectionState: null })
    get().advancePipeline({
      type: 'blightVariable',
      blightAmount: selectedX,
    })
  },

  // PayXLife selection actions
  startPayXLifeSelection: (payXLifeSelectionState) => {
    set({ payXLifeSelectionState })
  },

  updatePayXLifeX: (x) => {
    set((state) => {
      if (!state.payXLifeSelectionState) return state
      const clamped = Math.max(0, Math.min(state.payXLifeSelectionState.maxX, x))
      return {
        payXLifeSelectionState: {
          ...state.payXLifeSelectionState,
          selectedX: clamped,
        },
      }
    })
  },

  cancelPayXLifeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ payXLifeSelectionState: null })
  },

  confirmPayXLifeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { payXLifeSelectionState, pipelineState } = get()
    if (!payXLifeSelectionState || !pipelineState) return
    const { selectedX } = payXLifeSelectionState
    set({ payXLifeSelectionState: null })
    get().advancePipeline({
      type: 'payXLife',
      payXLifeAmount: selectedX,
    })
  },

  // Convoke selection actions
  startConvokeSelection: (convokeSelectionState) => {
    set({ convokeSelectionState })
  },

  toggleConvokeCreature: (creatureEntityId, name, payingColor) => {
    set((state) => {
      if (!state.convokeSelectionState) return state
      const { selectedCreatures } = state.convokeSelectionState
      const existingIndex = selectedCreatures.findIndex((c) => c.entityId === creatureEntityId)

      let newSelectedCreatures: ConvokeCreatureSelection[]
      if (existingIndex >= 0) {
        newSelectedCreatures = selectedCreatures.filter((c) => c.entityId !== creatureEntityId)
      } else {
        newSelectedCreatures = [...selectedCreatures, { entityId: creatureEntityId, name, payingColor }]
      }

      return {
        convokeSelectionState: {
          ...state.convokeSelectionState,
          selectedCreatures: newSelectedCreatures,
        },
      }
    })
  },

  cancelConvokeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ convokeSelectionState: null })
  },

  confirmConvokeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { convokeSelectionState, pipelineState } = get()
    if (!convokeSelectionState || !pipelineState) return

    const convokedCreatures: Record<string, { color: string | null }> = {}
    for (const creature of convokeSelectionState.selectedCreatures) {
      convokedCreatures[creature.entityId] = { color: creature.payingColor }
    }

    set({ convokeSelectionState: null })
    get().advancePipeline({ type: 'convoke', convokedCreatures })
  },

  // Tap-for-generic selection actions (improvise CR 702.126 / waterbend). Generic-only —
  // clicking an eligible permanent toggles whether it is tapped to pay {1} of the cost.
  startTapForGenericSelection: (tapForGenericSelectionState) => {
    set({ tapForGenericSelectionState })
  },

  toggleTapForGenericPermanent: (entityId) => {
    set((state) => {
      if (!state.tapForGenericSelectionState) return state
      const { selectedPermanents, maxTaps } = state.tapForGenericSelectionState
      const alreadySelected = selectedPermanents.includes(entityId)
      // Can't tap more permanents than the generic mana being paid this way (CR 702.126a for
      // improvise). Ignore an attempt to select beyond the cap; deselecting is always allowed.
      if (!alreadySelected && selectedPermanents.length >= maxTaps) return state
      const newSelected = alreadySelected
        ? selectedPermanents.filter((id) => id !== entityId)
        : [...selectedPermanents, entityId]
      return {
        tapForGenericSelectionState: {
          ...state.tapForGenericSelectionState,
          selectedPermanents: newSelected,
        },
      }
    })
  },

  cancelTapForGenericSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ tapForGenericSelectionState: null })
  },

  confirmTapForGenericSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { tapForGenericSelectionState, pipelineState } = get()
    if (!tapForGenericSelectionState || !pipelineState) return
    const tapForGenericPermanents = [...tapForGenericSelectionState.selectedPermanents]
    set({ tapForGenericSelectionState: null })
    get().advancePipeline({ type: 'tapForGeneric', tapForGenericPermanents })
  },

  // Harmonize creature-tap selection actions (cast from graveyard via Harmonize). At most
  // one creature may be tapped; clicking the selected creature again clears it. Confirming
  // with none selected pays the full harmonize cost.
  startHarmonizeSelection: (harmonizeSelectionState) => {
    set({ harmonizeSelectionState })
  },

  toggleHarmonizeCreature: (creatureEntityId) => {
    set((state) => {
      if (!state.harmonizeSelectionState) return state
      const current = state.harmonizeSelectionState.selectedCreature
      return {
        harmonizeSelectionState: {
          ...state.harmonizeSelectionState,
          selectedCreature: current === creatureEntityId ? null : creatureEntityId,
        },
      }
    })
  },

  cancelHarmonizeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ harmonizeSelectionState: null })
  },

  confirmHarmonizeSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { harmonizeSelectionState, pipelineState } = get()
    if (!harmonizeSelectionState || !pipelineState) return
    const selected = harmonizeSelectionState.selectedCreature
    const reduction = selected
      ? harmonizeSelectionState.validCreatures.find((c) => c.entityId === selected)?.power ?? 0
      : 0
    set({ harmonizeSelectionState: null })
    get().advancePipeline({ type: 'harmonize', harmonizeCreature: selected, reduction })
  },

  // Tap-creatures-for-power selection actions (Crew N / Saddle N)
  startTapForPowerSelection: (tapForPowerSelectionState) => {
    const origin = tapForPowerSelectionState.actionInfo.interactionEpoch
    if (!origin || origin !== get().interactionEpoch) return
    set({ tapForPowerSelectionState })
  },

  toggleTapForPowerCreature: (entityId) => {
    set((state) => {
      if (!state.tapForPowerSelectionState) return state
      const { selectedCreatures } = state.tapForPowerSelectionState
      const exists = selectedCreatures.includes(entityId)

      const newSelectedCreatures = exists
        ? selectedCreatures.filter((id) => id !== entityId)
        : [...selectedCreatures, entityId]

      return {
        tapForPowerSelectionState: {
          ...state.tapForPowerSelectionState,
          selectedCreatures: newSelectedCreatures,
        },
      }
    })
  },

  setTapForPowerCreatures: (entityIds) => {
    set((state) =>
      state.tapForPowerSelectionState
        ? {
            tapForPowerSelectionState: {
              ...state.tapForPowerSelectionState,
              selectedCreatures: [...entityIds],
            },
          }
        : state
    )
  },

  cancelTapForPowerSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    set({ tapForPowerSelectionState: null })
  },

  confirmTapForPowerSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { tapForPowerSelectionState, playerId } = get()
    if (!tapForPowerSelectionState || !playerId) return

    const { actionInfo, selectedCreatures } = tapForPowerSelectionState
    const action = actionInfo.action

    // The tapped-creature list goes into the action's mechanic-specific field.
    if (action.type === 'CrewVehicle') {
      get().submitAction({ ...action, crewCreatures: selectedCreatures }, actionInfo.interactionEpoch)
    } else if (action.type === 'SaddleMount') {
      get().submitAction({ ...action, saddleCreatures: selectedCreatures }, actionInfo.interactionEpoch)
    }

    set({ tapForPowerSelectionState: null })
  },

  // Delve selection actions
  startDelveSelection: (delveSelectionState) => {
    set({ delveSelectionState })
  },

  toggleDelveCard: (entityId) => {
    set((state) => {
      if (!state.delveSelectionState) return state
      const { selectedCards, maxDelve } = state.delveSelectionState
      const isSelected = selectedCards.includes(entityId)

      let newSelectedCards: EntityId[]
      if (isSelected) {
        newSelectedCards = selectedCards.filter((id) => id !== entityId)
      } else {
        // Don't exceed the max generic mana we can pay via Delve
        if (selectedCards.length >= maxDelve) return state
        newSelectedCards = [...selectedCards, entityId]
      }

      return {
        delveSelectionState: {
          ...state.delveSelectionState,
          selectedCards: newSelectedCards,
        },
      }
    })
  },

  cancelDelveSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ delveSelectionState: null })
  },

  confirmDelveSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { delveSelectionState, pipelineState } = get()
    if (!delveSelectionState || !pipelineState) return

    const originalSymbols = parseManaCostUtil(delveSelectionState.manaCost)
    const remainingSymbols = getRemainingCostSymbols(originalSymbols, delveSelectionState.selectedCards.length)
    const modifiedManaCost = remainingSymbols.map(s => `{${s}}`).join('')

    set({ delveSelectionState: null })
    get().advancePipeline({
      type: 'delve',
      delvedCards: [...delveSelectionState.selectedCards],
      modifiedManaCost,
    })
  },

  // Mana color selection actions
  startManaColorSelection: (manaColorSelectionState) => {
    set({ manaColorSelectionState })
  },

  confirmManaColorSelection: (interactionEpoch, color) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { manaColorSelectionState, pipelineState } = get()
    if (!manaColorSelectionState || !pipelineState) return

    set({ manaColorSelectionState: null })
    get().advancePipeline({ type: 'manaColorChoice', color })
  },

  cancelManaColorSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ manaColorSelectionState: null })
  },

  // Decision selection actions
  startDecisionSelection: (state) => {
    set({ decisionSelectionState: { ...state, selectionPool: state.validOptions,
      validOptions: compatibleSelectionPool(state.validOptions, state.selectionGroups, state.selectedOptions, state.exclusiveGroups, state.distinctCategories) } })
  },

  setDecisionSelection: (cardIds) => {
    set((state) => {
      const current = state.decisionSelectionState
      if (!current || current.selectionLimits != null) return state
      const pool = current.selectionPool ?? current.validOptions
      const selectedOptions = [...new Set(cardIds)].filter((id) => pool.includes(id)).slice(0, current.maxSelections)
      return {
        decisionSelectionState: {
          ...current,
          selectedOptions,
          validOptions: compatibleSelectionPool(pool, current.selectionGroups, selectedOptions, current.exclusiveGroups, current.distinctCategories),
          warning: null,
        },
      }
    })
  },

  toggleDecisionSelection: (cardId) => {
    set((state) => {
      if (!state.decisionSelectionState) return state
      const { selectedOptions, maxSelections } = state.decisionSelectionState
      const limits = state.decisionSelectionState.selectionLimits
      if (limits != null) {
        const allocated = selectedOptions.filter((id) => id === cardId).length
        if (!state.decisionSelectionState.validOptions.includes(cardId) ||
            allocated >= (limits[cardId] ?? 0) || selectedOptions.length >= maxSelections) return state
        return { decisionSelectionState: { ...state.decisionSelectionState,
          selectedOptions: [...selectedOptions, cardId], warning: null } }
      }
      const isSelected = selectedOptions.includes(cardId)
      if (isSelected) {
        return {
          decisionSelectionState: {
            ...state.decisionSelectionState,
            selectedOptions: selectedOptions.filter((id) => id !== cardId),
            validOptions: compatibleSelectionPool(state.decisionSelectionState.selectionPool ?? state.decisionSelectionState.validOptions,
              state.decisionSelectionState.selectionGroups, selectedOptions.filter((id) => id !== cardId), state.decisionSelectionState.exclusiveGroups, state.decisionSelectionState.distinctCategories),
            warning: null,
          },
        }
      }
      if (!state.decisionSelectionState.validOptions.includes(cardId)) return state
      const overCap = wouldExceedTotalCaps(state.decisionSelectionState.totalCaps ?? [], maxSelections === 1 ? [] : selectedOptions, cardId)
      if (overCap) {
        return {
          decisionSelectionState: {
            ...state.decisionSelectionState,
            warning: `The targets' total ${overCap.label} can't exceed ${overCap.cap} — deselect one first to pick this one.`,
          },
        }
      }
      if (selectedOptions.length < maxSelections) {
        return {
          decisionSelectionState: {
            ...state.decisionSelectionState,
            selectedOptions: [...selectedOptions, cardId],
            validOptions: compatibleSelectionPool(state.decisionSelectionState.selectionPool ?? state.decisionSelectionState.validOptions,
              state.decisionSelectionState.selectionGroups, [...selectedOptions, cardId], state.decisionSelectionState.exclusiveGroups, state.decisionSelectionState.distinctCategories),
            warning: null,
          },
        }
      }
      if (maxSelections === 1) {
        // Single-select step: clicking a different card replaces the previous pick so the
        // user doesn't have to deselect first. Without this, flows like Wear Down's gift
        // silently reject the new click and the player is stuck on the wrong target.
        return {
          decisionSelectionState: {
            ...state.decisionSelectionState,
            selectedOptions: [cardId],
            warning: null,
          },
        }
      }
      // Multi-select at cap: keep existing picks but flag a warning so the user knows
      // the click was ignored on purpose (and their spell won't fizzle from picking too
      // many). Cleared the moment the user makes a legal toggle.
      return {
        decisionSelectionState: {
          ...state.decisionSelectionState,
          warning: `You can select at most ${maxSelections} target${maxSelections === 1 ? '' : 's'} here — deselect one first to pick a different target.`,
        },
      }
    })
  },

  decrementDecisionSelection: (cardId) => {
    set((state) => {
      const selection = state.decisionSelectionState
      if (!selection?.selectionLimits) return state
      const index = selection.selectedOptions.lastIndexOf(cardId)
      if (index < 0) return state
      return { decisionSelectionState: { ...selection,
        selectedOptions: selection.selectedOptions.filter((_, i) => i !== index), warning: null } }
    })
  },

  cancelDecisionSelection: (decisionId) => {
    if (get().decisionSelectionState?.decisionId !== decisionId) return
    set({ decisionSelectionState: null })
  },

  confirmDecisionSelection: (decisionId) => {
    const { decisionSelectionState, pendingDecision, playerId } = get()
    if (!decisionSelectionState || !pendingDecision || !playerId) return
    if (decisionSelectionState.decisionId !== decisionId || pendingDecision.id !== decisionId) return
    if (decisionSelectionState.selectionLimits != null &&
        decisionSelectionState.selectedOptions.length > 0 &&
        decisionSelectionState.selectedOptions.length !== decisionSelectionState.maxSelections) return

    const action = {
      type: 'SubmitDecision' as const,
      // Decision owner, not the connection's own seat — see gameplaySlice for hotseat rationale.
      playerId: pendingDecision.playerId,
      response: {
        type: 'CardsSelectedResponse' as const,
        decisionId: pendingDecision.id,
        selectedCards: [...decisionSelectionState.selectedOptions],
      },
    }
    get().submitAction(action, decisionInteractionEpoch(action.response.decisionId))

    // Keep the selection until the server advances the decision, so rejected choices can be corrected.
  },

  // Mana source selection actions (pre-cast)
  startManaSelection: (actionInfo) => {
    if (!actionInfo.interactionEpoch || actionInfo.interactionEpoch !== get().interactionEpoch) return
    const sources = actionInfo.availableManaSources ?? []
    if (sources.length === 0 && !(actionInfo.manaCostString ?? '').includes('/P}')) return
    const sourceColors: Record<string, readonly string[]> = {}
    const sourceManaAmounts: Record<string, number> = {}
    for (const source of sources) {
      const colors: string[] = [...(source.producesColors ?? [])]
      if (source.producesColorless && colors.length === 0) colors.push('C')
      sourceColors[source.entityId] = colors
      sourceManaAmounts[source.entityId] = source.manaAmount ?? 1
    }
    // The accumulated action carries xValue from the prior xSelection phase.
    // The server's autoTapPreview only covers the fixed cost (X is unknown
    // server-side), so we extend the pre-selection with enough additional
    // sources to also cover xValue * (number of {X} symbols).
    const action = actionInfo.action as {
      xValue?: number
      targets?: readonly ChosenTarget[]
      alternativePayment?: { harmonizeCreature?: EntityId | null }
      additionalCostPayment?: { sacrificedPermanents?: readonly EntityId[] }
    }
    // Emerge (CR 702.119): the creature chosen in the prior costPayment phase reduces the emerge
    // cost by its mana value, so the printed `manaCostString` overstates what's owed. The server
    // sent the resulting cost for every candidate, so price this step off the chosen entry rather
    // than re-deriving the (generic-only) reduction here — that clamp is a rule, not client math.
    const emergeSacrifice = action.additionalCostPayment?.sacrificedPermanents?.[0]
    const emergeCost = emergeSacrifice
      ? actionInfo.additionalCostInfo?.costAfterSacrifice?.[emergeSacrifice]
      : undefined
    // A spell priced per target — Officious Interrogation's "{W}{U} more for each target beyond
    // the first", Hinata's "{1} less for each target": the server advertises the cheapest target
    // count, because it prices the cost before any target exists, and sends the price of every
    // count beside it. `computePhases` puts targeting ahead of this step precisely so the count is
    // knowable here — look up the price for the different targets chosen. Same shape as the
    // emerge/harmonize adjustments around it: the server owns the rule, the client only applies
    // the choice the player has since made.
    // Under a filtered per-target modifier ("for each creature it targets") the key also packs
    // how many of them are among `targetPriceCountedIds` — see that field.
    const chosenIds = [...new Set((action.targets ?? []).map(targetEntityId))]
    const countedIds = actionInfo.targetPriceCountedIds ? new Set(actionInfo.targetPriceCountedIds) : null
    const priceKey = chosenIds.length +
      (countedIds ? TARGET_PRICE_MATCHED_STRIDE * chosenIds.filter((id) => countedIds.has(id)).length : 0)
    const targetPricedCost = actionInfo.manaCostByTargetCount?.[priceKey]
    const pricedCost = emergeCost ?? targetPricedCost ?? actionInfo.manaCostString ?? ''
    // Harmonize creature-tap (chosen in the prior `harmonize` phase) reduces the
    // generic mana to pay by the tapped creature's power. The server can't know
    // which creature the player picked, so neither autoTapPreview nor the X
    // extension below account for it — apply it here.
    const harmonizeCreatureId = action.alternativePayment?.harmonizeCreature
    const harmonizeReduction = harmonizeCreatureId
      ? actionInfo.validHarmonizeCreatures?.find((c) => c.entityId === harmonizeCreatureId)?.power ?? 0
      : 0

    // "Spend only black mana on X": the X is owed in that colour, not as generic, so it is written
    // into the cost as such. Lands are then picked and counted for it like for any coloured pip.
    const restrictedX = (actionInfo.xManaColors?.length ?? 0) > 0 && (action.xValue ?? 0) > 0 && pricedCost.includes('{X}')
    const manaCost = restrictedX
      ? withRestrictedX(
          pricedCost,
          restrictedXOwed(pricedCost, actionInfo.xManaOwed ?? action.xValue ?? 0, harmonizeReduction),
          actionInfo.xManaColors ?? [],
        )
      : pricedCost
    // A preceding delve or convoke phase materializes {X} as generic in the cost it hands on, so
    // its exiles/taps can pay the X down (CR 601.2f). Once that has happened the X is already in
    // [manaCost] (as is a restricted X) and must not be added on top of it again.
    const xMaterialized = actionInfo.hasXCost === true && !/\{X\}/.test(manaCost)
    const xValue = xMaterialized ? 0 : action.xValue ?? 0
    const xSymbolCount = Math.max(1, (manaCost.match(/\{X\}/g)?.length ?? 0))

    // Phyrexian pips (CR 107.4f): when the server found no mana-only payment, start each pip no
    // source or floating mana can make on "2 life", so the lands pre-selected below are the ones
    // that pay the rest — four Plains for Tarkir Duneshaper's {4}{G/P}, not nothing. The server's
    // preview doesn't know the chosen X, so an X that takes every land puts the pip on life too.
    const actingPlayerId = (actionInfo.action as { playerId?: EntityId }).playerId ?? get().playerId
    const actingPlayer = get().gameState?.players.find((p) => p.playerId === actingPlayerId)
    const previewPaysCost = (actionInfo.autoTapPreview?.length ?? 0) > 0 &&
      xValue === 0 && !xMaterialized && !emergeCost && !targetPricedCost
    const manaShortfall = Math.max(0, estimatedShortfall(
      materializeX(parseManaCostUtil(manaCostAfterPhyrexianLife(manaCost, [])), xValue),
      actingPlayer?.manaPool,
      actionInfo.eligibleRestrictedMana,
      sources.map((s) => ({ entityId: s.entityId, manaAmount: (s.manaAmount ?? 1) + (s.bonusMana ?? 0) })),
    ) - harmonizeReduction)
    const phyrexianLifePipIndices = manaCost.includes('/P}') && !previewPaysCost &&
      (!(actionInfo.autoTapPreview?.length) || manaShortfall > 0)
      ? defaultPhyrexianLifePips(manaCost, availableManaColors(sources, actingPlayer?.manaPool), actingPlayer?.life ?? 0, manaShortfall)
      : []
    const manaOwed = manaCostAfterPhyrexianLife(manaCost, phyrexianLifePipIndices)

    // When a creature was tapped, recompute the whole pre-selection from the
    // reduced cost (colored pips + generic remaining after the tap) so we don't
    // over-tap lands for generic the tap already covered.
    if (harmonizeReduction > 0) {
      const reduced = reduceCostByHarmonizeTap(manaOwed, xValue, harmonizeReduction)
      set({
        selectedCardId: null,
        manaSelectionState: {
          action: actionInfo.action,
          actionInfo,
          validSources: sources.map((s) => s.entityId),
          selectedSources: computeAutoTapPreview(sources, reduced),
          manaCost,
          xValue,
          harmonizeReduction,
          sourceColors,
          sourceManaAmounts,
          phyrexianLifePipIndices,
        },
      })
      return
    }

    const xManaNeeded = xValue * xSymbolCount

    // The server only computes [autoTapPreview] when the spell is affordable
    // from lands alone — for spells that require convoke/delve to be castable
    // (e.g. Sun-Dappled Celebrant when lands provide too few colored pips),
    // [autoTapPreview] is null. Once convoke/delve has trimmed the cost we can
    // compute a fresh preview from [availableManaSources] so the player isn't
    // left to hand-pick lands.
    // An emerge cast's server preview was solved for the *first* candidate; the player may have
    // picked a different creature, so recompute from the cost that choice actually left.
    const reducedSymbols = parseManaCostUtil(manaOwed)
    const preSelectedIds: EntityId[] = (!emergeCost && !restrictedX && phyrexianLifePipIndices.length === 0 && actionInfo.autoTapPreview && actionInfo.autoTapPreview.length > 0)
      ? [...actionInfo.autoTapPreview]
      : (reducedSymbols.length > 0 ? computeAutoTapPreview(sources, reducedSymbols) : [])
    if (xManaNeeded > 0) {
      const alreadySelected = new Set(preSelectedIds)
      const manaProvided = (id: string) => sourceManaAmounts[id] ?? 1
      // Extend with sources not yet picked, preferring least-flexible
      // (colorless / fewest colors) first since X is generic mana and we
      // want to keep multi-color sources available for future plays. Server
      // re-solves on submit (CastPaymentProcessor.explicitPay), so the exact
      // ordering only affects the default — over-selection is safe.
      const candidates = sources
        .filter(s => !alreadySelected.has(s.entityId))
        .map(s => ({ id: s.entityId, flexibility: (sourceColors[s.entityId]?.length ?? 0) }))
        .sort((a, b) => a.flexibility - b.flexibility)
      let remaining = xManaNeeded
      for (const c of candidates) {
        if (remaining <= 0) break
        preSelectedIds.push(c.id)
        remaining -= manaProvided(c.id)
      }
    }
    set({
      selectedCardId: null,
      manaSelectionState: {
        action: actionInfo.action,
        actionInfo,
        validSources: sources.map(s => s.entityId),
        selectedSources: preSelectedIds,
        manaCost,
        xValue,
        harmonizeReduction: 0,
        sourceColors,
        sourceManaAmounts,
        phyrexianLifePipIndices,
      },
    })
  },

  toggleManaSource: (entityId) => {
    set((state) => {
      if (!state.manaSelectionState) return state
      const { selectedSources } = state.manaSelectionState
      const isSelected = selectedSources.includes(entityId)
      return {
        manaSelectionState: {
          ...state.manaSelectionState,
          selectedSources: isSelected
            ? selectedSources.filter(id => id !== entityId)
            : [...selectedSources, entityId],
        },
      }
    })
  },

  togglePhyrexianLifePayment: (pipIndex) => {
    set((state) => {
      const selection = state.manaSelectionState
      if (!selection) return state
      const selected = selection.phyrexianLifePipIndices
      const phyrexianLifePipIndices = selected.includes(pipIndex)
        ? selected.filter((index) => index !== pipIndex)
        : [...selected, pipIndex]
      // Re-fit the tapped lands to what mana now owes: paying a pip with life frees the source
      // that was making it, paying it with mana again picks one up. The player's own picks go
      // first so the re-fit keeps them wherever they still pay something.
      const owed = reduceCostByHarmonizeTap(
        manaCostAfterPhyrexianLife(selection.manaCost, phyrexianLifePipIndices),
        selection.xValue,
        selection.harmonizeReduction,
      )
      const order = [
        ...selection.selectedSources,
        ...selection.validSources.filter((id) => !selection.selectedSources.includes(id)),
      ]
      const sources = selection.validSources.map((entityId) => ({
        entityId,
        producesColors: selection.sourceColors[entityId] ?? [],
        manaAmount: selection.sourceManaAmounts[entityId] ?? 1,
      }))
      return {
        manaSelectionState: {
          ...selection,
          phyrexianLifePipIndices,
          selectedSources: trimAutoTapPreview(order, sources, owed),
        },
      }
    })
  },

  cancelManaSelection: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ manaSelectionState: null })
  },

  confirmManaSelection: (interactionEpoch, manaSelectionState, executeAction) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    if (get().manaSelectionState !== manaSelectionState) return
    if (manaSelectionState.actionInfo.interactionEpoch !== interactionEpoch) return
    const { pipelineState, advancePipeline } = get()
    if (pipelineState) {
      // Pipeline path: clear mana UI state directly (not via cancelManaSelection
      // which would cancel the entire pipeline) and advance
      set({ manaSelectionState: null })
      advancePipeline({
        type: 'manaSource',
        selectedSources: [...manaSelectionState.selectedSources],
        phyrexianLifePayments: phyrexianLifePaymentColors(manaSelectionState.manaCost, manaSelectionState.phyrexianLifePipIndices),
      })
      return
    }

    // Direct mana-button path: build Explicit payment and enter pipeline for remaining phases
    const paymentStrategy = {
      type: 'Explicit' as const,
      manaAbilitiesToActivate: [...manaSelectionState.selectedSources],
      phyrexianLifePayments: phyrexianLifePaymentColors(manaSelectionState.manaCost, manaSelectionState.phyrexianLifePipIndices),
    }
    // Cast to add paymentStrategy - only actions with mana costs reach here
    const modifiedAction = { ...manaSelectionState.action, paymentStrategy } as import('@/types').GameAction
    // Strip mana-source fields so executeAction doesn't loop back here
    const { availableManaSources: _, autoTapPreview: _2, ...restActionInfo } = manaSelectionState.actionInfo
    const modifiedActionInfo: LegalActionInfo = {
      ...restActionInfo,
      action: modifiedAction,
    }
    get().cancelManaSelection(interactionEpoch)
    executeAction(modifiedActionInfo)
  },
})
