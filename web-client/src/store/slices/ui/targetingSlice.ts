/**
 * Targeting sub-slice — handles target selection for spells/abilities,
 * including sacrifice/discard/exile cost phases and multi-target flows.
 *
 * All routing logic lives in the pipeline coordinator. This slice only
 * manages the targeting UI state and reports results via advancePipeline.
 */
import type {
  SliceCreator,
  EntityId,
  TargetingState,
} from '../types'
import { compatibleSelectionPool } from '@/utils/selectionGroups'
import { costInfoForPhase } from './pipelinePhases'
import { announcedX, describeWithX, reachableUnderX } from './xTargetCount'

export interface TargetingSliceState {
  targetingState: TargetingState | null
}

export interface TargetingSliceActions {
  startTargeting: (state: TargetingState) => void
  addTarget: (targetId: EntityId) => void
  removeTarget: (targetId: EntityId) => void
  cancelTargeting: (interactionEpoch: string | null) => void
  confirmTargeting: (interactionEpoch: string | null) => void
  goBackTargeting: () => void
}

export type TargetingSlice = TargetingSliceState & TargetingSliceActions

/** A server-supplied requirement shared across target groups. Keep the final pick available
 * when earlier groups haven't met it. An X choice may have removed all its candidates. */
function requiredHere(state: TargetingState): readonly EntityId[] | undefined {
  const groups = state.targetRequirements
  const index = state.currentRequirementIndex ?? 0
  const required = groups?.[index]?.requiredTargets
  if (!groups || !required?.length || groups.slice(index + 1).some((g) => g.requiredTargets?.length)) return
  if (state.allSelectedTargets?.some((picks, i) => picks.some((id) => groups[i]?.requiredTargets?.includes(id)))) return
  return required.filter((id) => (state.selectionPool ?? state.validTargets).includes(id))
}

function targetPool(state: TargetingState, selected: readonly EntityId[]): readonly EntityId[] {
  const pool = compatibleSelectionPool(state.selectionPool ?? state.validTargets, state.selectionGroups,
    selected, state.exclusiveGroups, state.distinctCategories)
  const required = requiredHere(state)
  if (!required?.length || selected.length + 1 < state.maxTargets || (state.maxTargets > 1 && selected.some((id) => required.includes(id)))) return pool
  return pool.filter((id) => selected.includes(id) || required.includes(id))
}

export const createTargetingSlice: SliceCreator<TargetingSlice> = (set, get) => ({
  targetingState: null,

  startTargeting: (targetingState) => {
    set({ targetingState: { ...targetingState, selectionPool: targetingState.selectionPool ?? targetingState.validTargets,
      validTargets: targetPool(targetingState, targetingState.selectedTargets) } })
  },

  addTarget: (targetId) => {
    set((state) => {
      if (!state.targetingState) return state
      const { selectedTargets, maxTargets } = state.targetingState
      if (selectedTargets.includes(targetId) || !state.targetingState.validTargets.includes(targetId)) return state
      if (selectedTargets.length < maxTargets) {
        return {
          targetingState: {
            ...state.targetingState,
            selectedTargets: [...selectedTargets, targetId],
            validTargets: targetPool(state.targetingState, [...selectedTargets, targetId]),
            warning: null,
          },
        }
      }
      if (maxTargets === 1) {
        // Single-target step: clicking a new target replaces the previous pick.
        return {
          targetingState: {
            ...state.targetingState,
            selectedTargets: [targetId],
            warning: null,
          },
        }
      }
      // Multi-target at cap: keep existing picks and flag a warning banner.
      return {
        targetingState: {
          ...state.targetingState,
          warning: `You can select at most ${maxTargets} target${maxTargets === 1 ? '' : 's'} here — deselect one first to pick a different target.`,
        },
      }
    })
  },

  removeTarget: (targetId) => {
    set((state) => {
      if (!state.targetingState) return state
      const newTargets = state.targetingState.selectedTargets.filter((id) => id !== targetId)
      return {
        targetingState: {
          ...state.targetingState,
          selectedTargets: newTargets,
          validTargets: targetPool(state.targetingState, newTargets),
          warning: null,
        },
      }
    })
  },

  cancelTargeting: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { pipelineState, cancelPipeline } = get()
    if (pipelineState) { cancelPipeline(); return }
    set({ targetingState: null })
  },

  goBackTargeting: () => {
    // Step back to the previous requirement of a multi-target spell, restoring it
    // exactly as it was presented (pool, bounds, zone) with its confirmed picks
    // still selected. The current requirement's in-progress picks are discarded;
    // re-confirming recomputes later pools against the revised selection.
    set((state) => {
      const prev = state.targetingState?.previousRequirementStates?.at(-1)
      if (!prev) return state
      return { targetingState: { ...prev, warning: null } }
    })
  },

  confirmTargeting: (interactionEpoch) => {
    if (!interactionEpoch || interactionEpoch !== get().interactionEpoch) return
    const { targetingState, pipelineState, gameState, startTargeting } = get()
    if (!targetingState || !gameState || !pipelineState) return

    const currentPhase = pipelineState.remainingPhases[0]

    // Cost payment phase (sacrifice/discard/tap/bounce/exile/blight selection). Escalate pays a
    // different cost from the same pickers, so it reads its costType off the modal enumeration.
    if (currentPhase?.type === 'costPayment' || currentPhase?.type === 'escalateCost') {
      const costInfo =
        currentPhase.type === 'escalateCost'
          ? pipelineState.actionInfo.modalEnumeration?.additionalCostPerExtraMode
          : costInfoForPhase(pipelineState.actionInfo, currentPhase)
      const costType = costInfo?.costType ?? 'SacrificePermanent'
      set({ targetingState: null })
      get().advancePipeline({
        type: 'costPayment',
        costType,
        selectedTargets: [...targetingState.selectedTargets],
      })
      return
    }

    // Targeting phase
    if (currentPhase?.type === 'targeting') {
      const required = requiredHere(targetingState)
      const alreadyCommitted = targetingState.allSelectedTargets?.some((picks, i) =>
        picks.length > 0 && targetingState.targetRequirements?.[i]?.requiredTargets?.length)
      if (required?.length && (targetingState.selectedTargets.length || alreadyCommitted) &&
        !targetingState.selectedTargets.some((id) => required.includes(id))) {
        set({ targetingState: { ...targetingState, warning: 'Include a required target or revise your earlier picks.' } })
        return
      }
      // Multi-target advancement within the targeting phase
      if (targetingState.targetRequirements && targetingState.targetRequirements.length > 1) {
        const currentIndex = targetingState.currentRequirementIndex ?? 0
        const nextIndex = currentIndex + 1
        const allSelected = targetingState.allSelectedTargets
          ? [...targetingState.allSelectedTargets, targetingState.selectedTargets]
          : [targetingState.selectedTargets]

        const nextReq = targetingState.targetRequirements[nextIndex]
        if (nextReq) {
          // More requirements — stay within targeting phase. Each "target" word is its own
          // instance, so an earlier pick stays legal here (Seeds of Strength) unless the
          // requirement says "another target".
          const alreadySelected = allSelected.flat()
          const choices = nextReq.validTargetsByPrefix
            ? nextReq.validTargetsByPrefix[alreadySelected.join(',')] ?? []
            : nextReq.validTargets
          const filteredValidTargets = nextReq.mustDifferFromEarlier
            ? choices.filter((t) => !alreadySelected.includes(t))
            : [...choices]
          // "Exile X target cards from target player's graveyard": a later slot's count is the
          // announced X too, not the server's static placeholder.
          const chosenX = announcedX(pipelineState.accumulatedAction)
          const xMax = nextReq.xConstrainsCount && chosenX != null ? chosenX : null
          startTargeting({
            action: pipelineState.accumulatedAction,
            validTargets: reachableUnderX(
              filteredValidTargets, targetingState.targetRequirements, nextIndex, alreadySelected, chosenX,
            ),
            selectedTargets: [],
            minTargets: xMax == null
              ? nextReq.minTargets
              : nextReq.xConstrainsCountExactly ? xMax : Math.min(nextReq.minTargets, xMax),
            maxTargets: xMax ?? nextReq.maxTargets,
            selectionGroups: nextReq.selectionGroups ?? null,
            exclusiveGroups: nextReq.exclusiveGroups ?? null,
            distinctCategories: nextReq.distinctCategories ?? null,
            currentRequirementIndex: nextIndex,
            allSelectedTargets: allSelected,
            targetRequirements: targetingState.targetRequirements,
            ...(nextReq.targetZone ? { targetZone: nextReq.targetZone } : {}),
            targetDescription: describeWithX(nextReq.description, nextReq.xConstrainsCount, chosenX),
            ...(targetingState.totalRequirements != null
              ? { totalRequirements: targetingState.totalRequirements }
              : {}),
            ...(targetingState.requiresDamageDistribution
              ? { requiresDamageDistribution: true }
              : {}),
            ...(targetingState.sourceCardName ? { sourceCardName: targetingState.sourceCardName } : {}),
            // Snapshot the outgoing requirement so goBackTargeting can restore it.
            previousRequirementStates: [
              ...(targetingState.previousRequirementStates ?? []),
              targetingState,
            ],
          })
          return
        }

        // All requirements filled
        const allTargets = [...allSelected.flat()]
        set({ targetingState: null })
        // How many targets each requirement got: the flat list alone can't tell a partly filled
        // "up to N" group from the next requirement's targets.
        get().advancePipeline({
          type: 'targeting',
          selectedTargets: allTargets,
          targetGroupCounts: allSelected.map((group) => group.length),
        })
        return
      }

      // Single-target flow
      set({ targetingState: null })
      get().advancePipeline({
        type: 'targeting',
        selectedTargets: [...targetingState.selectedTargets],
      })
    }
  },
})
