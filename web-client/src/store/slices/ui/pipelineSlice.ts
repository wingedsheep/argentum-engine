/**
 * Pipeline coordinator slice — manages the multi-phase action submission flow.
 *
 * Computes the full phase sequence up front, then advances through it as each
 * phase's confirm handler reports its result. Existing per-phase UI state
 * (xSelectionState, targetingState, etc.) is preserved — components keep their
 * current subscriptions.
 */
import type { SliceCreator, ActionPipelineState, PhaseResult } from '../types'
import type { ActivateAbilityAction, CastSpellAction, EntityId, GameAction, LegalActionInfo } from '@/types'
import { computePhases, mergeResult, enterPhase, dropXCountPickerAtZero } from './pipelinePhases'
import { announcedX } from './xTargetCount'
import type { PipelineStoreMethods } from './pipelinePhases'
import {
  parseManaCost as parseManaCostUtil,
  getRemainingCostSymbols,
  getRemainingCostAfterConvoke,
  materializeX,
  restrictedXOwed,
  trimAutoTapPreview,
} from '@/utils/manaCost'

export interface PipelineSliceState {
  pipelineState: ActionPipelineState | null
}

export interface PipelineSliceActions {
  startPipeline: (
    actionInfo: LegalActionInfo,
    options?: { forceManualTap?: boolean },
  ) => void
  advancePipeline: (result: PhaseResult) => void
  cancelPipeline: () => void
}

export type PipelineSlice = PipelineSliceState & PipelineSliceActions

/** Every piece of UI state a pipeline phase can own, emptied together when the pipeline ends. */
export const CLEARED_PIPELINE_SELECTIONS = {
  pipelineState: null,
  targetingState: null,
  xSelectionState: null,
  modalModeSelectionState: null,
  blightVariableSelectionState: null,
  payXLifeSelectionState: null,
  convokeSelectionState: null,
  tapForGenericSelectionState: null,
  harmonizeSelectionState: null,
  delveSelectionState: null,
  manaSelectionState: null,
  manaColorSelectionState: null,
  counterDistributionState: null,
  damageDistributionState: null,
} as const

/**
 * Whether the object an in-progress action is being built for is still offered by the server.
 * Compared by source identity (the card, permanent, or ability), not by the whole action: the
 * pipeline has been folding the player's choices into its copy, and the server re-derives costs
 * and targets on submit anyway.
 */
export function isActionStillOffered(
  action: GameAction,
  legalActions: readonly LegalActionInfo[],
): boolean {
  const key = actionSourceKey(action)
  return legalActions.some((info) => actionSourceKey(info.action) === key)
}

function actionSourceKey(action: GameAction): string {
  const source =
    'cardId' in action ? action.cardId
      : 'sourceId' in action ? action.sourceId
        : 'vehicleId' in action ? action.vehicleId
          : 'mountId' in action ? action.mountId
            : ''
  const abilityId = 'abilityId' in action ? action.abilityId : ''
  return `${action.type}|${source}|${abilityId}`
}

export const createPipelineSlice: SliceCreator<PipelineSlice> = (set, get) => ({
  pipelineState: null,

  startPipeline: (actionInfo, options) => {
    // Refuse to start a new cast/activation while one is already in progress — you must finish or
    // cancel the current pipeline (e.g. the improvise/waterbend tap step) first. Guards against casting a
    // second spell from hand mid-cast even if some interaction path slips past the UI gating.
    if (get().pipelineState != null) return
    const interactionEpoch = actionInfo.interactionEpoch
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const autoTapEnabled = options?.forceManualTap ? false : get().autoTapEnabled
    const phases = computePhases(actionInfo, { autoTapEnabled })

    if (phases.length === 0) {
      // No interaction needed — submit directly
      get().submitAction(actionInfo.action, interactionEpoch)
      get().selectCard(null)
      return
    }

    let accumulatedAction = actionInfo.action

    // Pre-merge auto-selectable SacrificeSelf cost (no UI needed)
    const costInfo = actionInfo.additionalCostInfo
    if (costInfo?.costType === 'SacrificeSelf') {
      const validSacTargets = costInfo.validSacrificeTargets ?? []
      const sacrificeCount = costInfo.sacrificeCount ?? 1
      if (validSacTargets.length === sacrificeCount) {
        if (accumulatedAction.type === 'CastSpell') {
          accumulatedAction = {
            ...accumulatedAction,
            additionalCostPayment: {
              ...accumulatedAction.additionalCostPayment,
              sacrificedPermanents: [...validSacTargets],
            },
          }
        } else if (accumulatedAction.type === 'ActivateAbility') {
          accumulatedAction = {
            ...accumulatedAction,
            costPayment: { sacrificedPermanents: [...validSacTargets] },
          }
        }
      }
    }

    set({
      pipelineState: {
        interactionEpoch,
        actionInfo,
        accumulatedAction,
        remainingPhases: phases,
      },
    })

    const firstPhase = phases[0]!
    const gameStateForPhase = get().gameState
    enterPhase(
      firstPhase,
      actionInfo,
      accumulatedAction,
      getStoreMethods(get),
      gameStateForPhase ?? undefined,
    )
    get().selectCard(null)
  },

  advancePipeline: (result) => {
    const { pipelineState, gameState, submitAction } = get()
    if (!pipelineState || !gameState) return

    let { actionInfo } = pipelineState
    const { accumulatedAction, remainingPhases, interactionEpoch } = pipelineState
    if (interactionEpoch !== get().interactionEpoch) return

    // Merge result into accumulated action
    const mergedAction = mergeResult(accumulatedAction, actionInfo, result, gameState)

    // An X only some colours may pay keeps its {X} through the payments below, with what mana still
    // owes of it beside it ([LegalActionInfo.xManaOwed]). Folding it into the generic mana like any
    // other X would lose which lands can pay it.
    const payXWithout = (genericPaid: number): { xManaOwed?: number } => {
      if (!actionInfo.xManaColors?.length || mergedAction.type !== 'CastSpell' || mergedAction.xValue == null) return {}
      return {
        xManaOwed: restrictedXOwed(actionInfo.manaCostString ?? '', actionInfo.xManaOwed ?? mergedAction.xValue, genericPaid),
      }
    }
    const xFoldedIntoGeneric = mergedAction.type === 'CastSpell' && !actionInfo.xManaColors?.length
      ? mergedAction.xValue
      : undefined

    // If delve modified the mana cost, update actionInfo for subsequent phases.
    // Also trim the server's full-cost autoTapPreview down to the subset needed for
    // the reduced cost — the engine will re-solve on submit, but this keeps the UI
    // pre-selection honest about what will actually tap.
    if (result.type === 'delve') {
      // Delve pays generic mana of the total cost, X included (CR 601.2f / 702.66a), so fold the
      // chosen X in first — same handoff as convoke below.
      const resolvedSymbols = materializeX(
        parseManaCostUtil(actionInfo.manaCostString ?? ''),
        xFoldedIntoGeneric,
      )
      const remainingSymbols = getRemainingCostSymbols(resolvedSymbols, result.delvedCards.length)
      const modifiedManaCost = remainingSymbols.map((s) => `{${s}}`).join('')
      const trimmedPreview: readonly EntityId[] | undefined =
        actionInfo.autoTapPreview && actionInfo.availableManaSources
          ? trimAutoTapPreview(actionInfo.autoTapPreview, actionInfo.availableManaSources, remainingSymbols)
          : actionInfo.autoTapPreview
      const {
        hasDelve: _,
        validDelveCards: _2,
        minDelveNeeded: _3,
        autoTapPreview: _4,
        ...restActionInfo
      } = actionInfo
      actionInfo = {
        ...restActionInfo,
        ...payXWithout(result.delvedCards.length),
        manaCostString: modifiedManaCost,
        ...(trimmedPreview !== undefined ? { autoTapPreview: trimmedPreview } : {}),
        action: mergedAction,
      }
    }

    // If convoke modified the mana cost, update actionInfo for subsequent phases.
    // Trim the preview similarly so the manaSource phase pre-selection reflects the
    // reduced cost rather than over-selecting based on the original full cost.
    if (result.type === 'convoke') {
      // Convoke pays generic mana of the total cost, which includes the announced X (CR 601.2f /
      // 702.51a), so fold X in first — the server credits the leftover taps against the X mana.
      const originalSymbols = materializeX(
        parseManaCostUtil(actionInfo.manaCostString ?? ''),
        xFoldedIntoGeneric,
      )
      const remainingSymbols = getRemainingCostAfterConvoke(originalSymbols, result.convokedCreatures)
      const modifiedManaCost = remainingSymbols.map((s) => `{${s}}`).join('')
      const trimmedPreview: readonly EntityId[] | undefined =
        actionInfo.autoTapPreview && actionInfo.availableManaSources
          ? trimAutoTapPreview(actionInfo.autoTapPreview, actionInfo.availableManaSources, remainingSymbols)
          : actionInfo.autoTapPreview
      const {
        hasConvoke: _,
        validConvokeCreatures: _2,
        autoTapPreview: _3,
        ...restActionInfo
      } = actionInfo
      actionInfo = {
        ...restActionInfo,
        ...payXWithout(Object.values(result.convokedCreatures).filter((c) => !c.color).length),
        manaCostString: modifiedManaCost,
        ...(trimmedPreview !== undefined ? { autoTapPreview: trimmedPreview } : {}),
        action: mergedAction,
      }
    }

    // If a tap-for-generic payment (improvise / waterbend) tapped permanents, reduce the generic
    // cost shown to subsequent phases (each tapped permanent pays {1} generic). Mirrors convoke.
    if (result.type === 'tapForGeneric') {
      const originalSymbols = parseManaCostUtil(actionInfo.manaCostString ?? '')
      const remainingSymbols = getRemainingCostSymbols(originalSymbols, result.tapForGenericPermanents.length)
      const modifiedManaCost = remainingSymbols.map((s) => `{${s}}`).join('')
      const trimmedPreview: readonly EntityId[] | undefined =
        actionInfo.autoTapPreview && actionInfo.availableManaSources
          ? trimAutoTapPreview(actionInfo.autoTapPreview, actionInfo.availableManaSources, remainingSymbols)
          : actionInfo.autoTapPreview
      // A permanent tapped for improvise/waterbend is spent — it can't also be tapped for mana
      // (the Whir of Invention rulings say so explicitly, and the server rejects it). Drop the
      // tapped ids from the source list the manaSource phase offers, or a mana rock the player
      // just improvised with still shows up in the land picker and clicking it bounces.
      const tappedIds = new Set<EntityId>(result.tapForGenericPermanents)
      const remainingSources = actionInfo.availableManaSources?.filter(
        (source) => !tappedIds.has(source.entityId),
      )
      const {
        hasTapForGeneric: _,
        validTapForGenericPermanents: _2,
        autoTapPreview: _3,
        ...restActionInfo
      } = actionInfo
      actionInfo = {
        ...restActionInfo,
        ...payXWithout(result.tapForGenericPermanents.length),
        manaCostString: modifiedManaCost,
        ...(trimmedPreview !== undefined ? { autoTapPreview: trimmedPreview } : {}),
        ...(remainingSources !== undefined ? { availableManaSources: remainingSources } : {}),
        action: mergedAction,
      }
    }

    // Note: a harmonize creature-tap reduces the generic the player owes, but we don't
    // rewrite manaCostString here. With auto-tap (default) the manaSource phase is skipped
    // and the server auto-pays the reduced cost (CastSpellHandler applies the tap + the
    // X-mana reduction). In manual-tap mode the manaSource pre-selection may over-pick by
    // the tap's power, which is harmless — the server re-solves on submit and taps only
    // what's needed. The HarmonizeSelector HUD shows the player the reduced cost.

    // Pop current phase
    let nextPhases = remainingPhases.slice(1)

    // Dynamic phase injection: when BlightVariable is paid with X > 0, we need
    // a follow-up battlefield-target step so the player picks which of their
    // creatures receives the X -1/-1 counters. Inject a costPayment phase that
    // reuses the existing `Blight`/`BlightVariable` targeting flow.
    if (result.type === 'blightVariable' && result.blightAmount > 0) {
      nextPhases = [{ type: 'costPayment' }, ...nextPhases]
    }

    if (result.type === 'xSelection') {
      nextPhases = dropXCountPickerAtZero(nextPhases, actionInfo, result.xValue)
    }

    // Dynamic phase injection: a non-mana escalate cost (CR 702.120a) is owed once per mode
    // chosen beyond the first, so how much there is to pay — and whether anything is owed at
    // all — is only known once the modal panel has confirmed its picks.
    if (
      result.type === 'modalModes' &&
      actionInfo.modalEnumeration?.additionalCostPerExtraMode &&
      result.chosenModes.length > 1
    ) {
      nextPhases = [{ type: 'escalateCost' }, ...nextPhases]
    }

    // Dynamic phase injection: damage distribution after targeting with >1 targets. A division
    // scoped to one target requirement (Magma Opus) is among that requirement's targets only.
    const dividedTargets =
      result.type === 'targeting'
        ? targetsOfGroup(result.selectedTargets, result.targetGroupCounts, actionInfo.distributionTargetGroup)
        : []
    // A total that reads the announced X — a spell's mana-paid {X} (Shatterskull Smashing) or an
    // activation's X cost (Huatli, Warrior Poet's −X) — is priced by the server per X; look up the
    // X the xSelection phase already put on the action.
    const chosenX = announcedX(mergedAction)
    const totalToDivide = actionInfo.totalDamageByX
      ? actionInfo.totalDamageByX[chosenX ?? 0]
      : actionInfo.totalDamageToDistribute
    if (
      result.type === 'targeting' &&
      actionInfo.requiresDamageDistribution &&
      totalToDivide &&
      dividedTargets.length > 1
    ) {
      // The modal header names the source. An activated ability's description is its rules text
      // (Huatli, Warrior Poet's −X), so name the permanent it is activated from; a spell reads
      // "Cast <name>", so strip the verb (Chandra, Flameshaper's −4 divides damage the same way
      // Arc Lightning does).
      const sourceName =
        mergedAction.type === 'ActivateAbility' ? gameState.cards[mergedAction.sourceId]?.name : undefined
      const cardName = sourceName ?? actionInfo.description.replace(/^(Cast|Activate) /, '')
      const minPerTarget = actionInfo.minDamagePerTarget ?? 1
      const initialDistribution: Record<string, number> = {}
      for (const targetId of dividedTargets) {
        initialDistribution[targetId] = minPerTarget
      }

      set({
        pipelineState: {
          interactionEpoch,
          actionInfo,
          accumulatedAction: mergedAction,
          remainingPhases: [{ type: 'damageDistribution' }, ...nextPhases],
        },
      })

      get().startDamageDistribution({
        actionInfo,
        action: mergedAction as CastSpellAction | ActivateAbilityAction,
        cardName,
        targetIds: [...dividedTargets],
        totalDamage: totalToDivide,
        minPerTarget,
        ...(actionInfo.distributionUnit ? { unit: actionInfo.distributionUnit } : {}),
        distribution: initialDistribution,
      })
      return
    }

    if (nextPhases.length === 0) {
      // All phases complete — submit
      set({ pipelineState: null })
      submitAction(mergedAction, interactionEpoch)
      return
    }

    // Update pipeline state and enter next phase
    set({
      pipelineState: {
        interactionEpoch,
        actionInfo,
        accumulatedAction: mergedAction,
        remainingPhases: nextPhases,
      },
    })

    const nextPhase = nextPhases[0]!
    enterPhase(nextPhase, actionInfo, mergedAction, getStoreMethods(get), gameState)
  },

  cancelPipeline: () => {
    set(CLEARED_PIPELINE_SELECTIONS)
  },
})

function getStoreMethods(get: () => import('../types').GameStore): PipelineStoreMethods {
  const state = get()
  return {
    startModalModeSelection: state.startModalModeSelection,
    startXSelection: state.startXSelection,
    startBlightVariableSelection: state.startBlightVariableSelection,
    startPayXLifeSelection: state.startPayXLifeSelection,
    startConvokeSelection: state.startConvokeSelection,
    startTapForGenericSelection: state.startTapForGenericSelection,
    startHarmonizeSelection: state.startHarmonizeSelection,
    startDelveSelection: state.startDelveSelection,
    startCounterDistribution: state.startCounterDistribution,
    startManaSelection: state.startManaSelection,
    startManaColorSelection: state.startManaColorSelection,
    startTargeting: state.startTargeting,
    startDamageDistribution: state.startDamageDistribution,
  }
}

/**
 * The targets a division is among: the slice of requirement [group]'s targets when the server
 * scoped it to one ([LegalActionInfo.distributionTargetGroup]), else every chosen target.
 */
function targetsOfGroup(
  selected: readonly EntityId[],
  groupCounts: readonly number[] | undefined,
  group: number | null | undefined,
): EntityId[] {
  // The server encodes an unscoped division as an explicit null.
  if (group == null || groupCounts == null) return [...selected]
  const start = groupCounts.slice(0, group).reduce((sum, n) => sum + n, 0)
  return selected.slice(start, start + (groupCounts[group] ?? 0))
}
