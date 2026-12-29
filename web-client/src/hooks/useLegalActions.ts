import { useMemo } from 'react'
import { useGameStore } from '../store/gameStore'
import type { EntityId, LegalActionInfo, GameAction } from '@/types'

/**
 * Categorized legal actions for the current player.
 */
export interface CategorizedActions {
  /** Land plays available */
  landPlays: LegalActionInfo[]
  /** Spells that can be cast */
  spellCasts: LegalActionInfo[]
  /** Activated abilities (including mana abilities) */
  activatedAbilities: LegalActionInfo[]
  /** Pass priority action */
  passPriority: LegalActionInfo | null
  /** Declare attackers action (available during declare attackers step) */
  declareAttackers: LegalActionInfo | null
  /** Declare blockers action (available during declare blockers step) */
  declareBlockers: LegalActionInfo | null
  /** All other actions */
  other: LegalActionInfo[]
}

/**
 * Hook to get categorized legal actions.
 */
export function useCategorizedActions(): CategorizedActions {
  const legalActions = useGameStore((state) => state.legalActions)

  return useMemo(() => {
    const result: CategorizedActions = {
      landPlays: [],
      spellCasts: [],
      activatedAbilities: [],
      passPriority: null,
      declareAttackers: null,
      declareBlockers: null,
      other: [],
    }

    for (const action of legalActions) {
      switch (action.action.type) {
        case 'PlayLand':
          result.landPlays.push(action)
          break
        case 'CastSpell':
          result.spellCasts.push(action)
          break
        case 'ActivateAbility':
          result.activatedAbilities.push(action)
          break
        case 'PassPriority':
          result.passPriority = action
          break
        case 'DeclareAttackers':
          result.declareAttackers = action
          break
        case 'DeclareBlockers':
          result.declareBlockers = action
          break
        default:
          result.other.push(action)
      }
    }

    return result
  }, [legalActions])
}

/**
 * Whether [action] is one the player takes by clicking the card [cardId] — cast it, play it,
 * cycle, plot, foretell or suspend it from hand, activate its abilities, crew or saddle it, unlock
 * its door. The one card-to-action mapping behind both the card's action menu and a click on it.
 */
export function isActionOnCard(action: LegalActionInfo, cardId: EntityId): boolean {
  const a = action.action
  switch (a.type) {
    case 'PlayLand':
      return a.cardId === cardId
    case 'CastSpell':
      return a.cardId === cardId
    case 'CycleCard':
      return a.cardId === cardId
    case 'TypecycleCard':
      return a.cardId === cardId
    case 'PlotCard':
      return a.cardId === cardId
    case 'ForetellCard':
      return a.cardId === cardId
    case 'PutCompanionIntoHand':
      return a.cardId === cardId
    case 'SuspendCardFromHand':
      return a.cardId === cardId
    case 'ActivateAbility':
      return a.sourceId === cardId
    case 'TurnFaceUp':
      return a.sourceId === cardId
    case 'CrewVehicle':
      return a.vehicleId === cardId
    case 'SaddleMount':
      return a.mountId === cardId
    case 'UnlockRoomDoor':
      return a.roomId === cardId
    case 'IgnoreStaticEffect':
      return a.sourceId === cardId
    default:
      return false
  }
}

/**
 * Hook to get legal actions for a specific card.
 */
export function useCardActions(cardId: EntityId | null): LegalActionInfo[] {
  const legalActions = useGameStore((state) => state.legalActions)

  return useMemo(() => {
    if (!cardId) return []

    // Debug: log cycling actions and their cardIds
    if (import.meta.env.DEV) {
      const cyclingActions = legalActions.filter(a => a.action.type === 'CycleCard')
      if (cyclingActions.length > 0) {
        console.log('useCardActions - looking for cardId:', cardId)
        console.log('useCardActions - cycling actions:', cyclingActions.map(a => ({
          actionCardId: (a.action as { cardId?: string }).cardId,
          matches: (a.action as { cardId?: string }).cardId === cardId
        })))
      }
    }

    return legalActions.filter((action) => isActionOnCard(action, cardId))
  }, [legalActions, cardId])
}

/**
 * Hook to check if the player can play any land.
 */
export function useCanPlayLand(): boolean {
  const actions = useCategorizedActions()
  return actions.landPlays.some((offer) => offer.isAffordable !== false)
}

/**
 * Hook to check if the player can cast any spell.
 */
export function useCanCastSpell(): boolean {
  const actions = useCategorizedActions()
  return actions.spellCasts.some((offer) => offer.isAffordable !== false)
}

/**
 * Group actions by the card they affect.
 */
export function useActionsGroupedByCard(): Map<EntityId, LegalActionInfo[]> {
  const legalActions = useGameStore((state) => state.legalActions)

  return useMemo(() => {
    const grouped = new Map<EntityId, LegalActionInfo[]>()

    for (const action of legalActions) {
      const cardId = getActionCardId(action.action)
      if (cardId) {
        const existing = grouped.get(cardId) ?? []
        existing.push(action)
        grouped.set(cardId, existing)
      }
    }

    return grouped
  }, [legalActions])
}

/**
 * Get the primary card ID associated with an action.
 */
function getActionCardId(action: GameAction): EntityId | null {
  switch (action.type) {
    case 'PlayLand':
      return action.cardId
    case 'CastSpell':
      return action.cardId
    case 'CycleCard':
      return action.cardId
    case 'TypecycleCard':
      return action.cardId
    case 'PlotCard':
      return action.cardId
    case 'ForetellCard':
      return action.cardId
    case 'PutCompanionIntoHand':
      return action.cardId
    case 'SuspendCardFromHand':
      return action.cardId
    case 'ActivateAbility':
      return action.sourceId
    case 'TurnFaceUp':
      return action.sourceId
    case 'CrewVehicle':
      return action.vehicleId
    case 'SaddleMount':
      return action.mountId
    case 'UnlockRoomDoor':
      return action.roomId
    case 'IgnoreStaticEffect':
      return action.sourceId
    default:
      return null
  }
}
