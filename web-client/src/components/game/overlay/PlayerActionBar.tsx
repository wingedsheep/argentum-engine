import { useGameStore } from '@/store/gameStore.ts'
import type { GameAction } from '@/types'
import { AbilityText } from '../../ui/ManaSymbols'
import './PlayerActionBar.css'

function offerKey(action: GameAction): string | null {
  switch (action.type) {
    case 'TakePlayerAction':
      return `permission:${action.permissionId}`
    case 'StopDelayedTrigger':
      return `delayed:${action.delayedTriggerId}`
    default:
      return null
  }
}

/**
 * Player-level special actions with no permanent to click: actions a resolved spell granted, and
 * paying to stop a waiting delayed trigger (CR 116.2c, Quenchable Fire's {U}). They belong to the
 * player, so remain usable after the spell leaves the stack.
 */
export function PlayerActionBar() {
  const legalActions = useGameStore((state) => state.legalActions)
  const pipelineState = useGameStore((state) => state.pipelineState)
  const setAutoTapPreview = useGameStore((state) => state.setAutoTapPreview)
  const actions = legalActions.filter((offer) => offerKey(offer.action) != null)
  if (actions.length === 0 || pipelineState != null) return null
  return (
    <div className="player-action-bar" aria-label="Player actions">
      {actions.map((offer) => (
        <button key={offerKey(offer.action) ?? offer.description}
          disabled={!offer.isAffordable}
          onMouseEnter={() => { if (offer.autoTapPreview) setAutoTapPreview(offer.autoTapPreview) }}
          onMouseLeave={() => setAutoTapPreview(null)}
          onClick={() => {
            setAutoTapPreview(null)
            const live = useGameStore.getState()
            const key = offerKey(offer.action)
            const current = live.legalActions.find((candidate) =>
              offerKey(candidate.action) === key && candidate.isAffordable)
            if (current && live.pipelineState == null && offer.interactionEpoch === live.interactionEpoch) {
              live.submitAction(offer.action, offer.interactionEpoch)
            }
          }}>
          <AbilityText text={offer.description} size={14} />
        </button>
      ))}
    </div>
  )
}
