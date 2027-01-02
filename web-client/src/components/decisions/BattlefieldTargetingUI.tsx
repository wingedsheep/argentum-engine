import { useState, useEffect } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import type { DecisionSelectionState } from '@/store/slices'
import type { EntityId, ChooseTargetsDecision } from '@/types'
import { useResponsive } from '@/hooks/useResponsive.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { totalCapSum, totalCapsFor, wouldExceedTotalCaps } from '@/utils/targeting.ts'
import { DecisionCardPreview } from './DecisionComponents'
import { DraggableBanner } from './DraggableBanner'
import { handleImageError } from '@/components/game/board/shared.ts'
import styles from './DecisionUI.module.css'
import { PromptProgress } from '../ui/PromptProgress'
import { choiceHeading, progressLabel } from '../ui/promptText'

/**
 * Board targeting UI for **one** requirement of a ChooseTargetsDecision (battlefield permanents,
 * players, stack objects — anything clickable on the board). Shows a side banner with
 * Confirm/Decline buttons and uses decisionSelectionState for toggle-to-select.
 *
 * Requirement walking (which slot we're on, accumulating picks, submitting) lives in the parent
 * [ChooseTargetsUI]: a decision can mix a board slot with a graveyard slot (The Spot, Living
 * Portal), and only the parent can hand each slot to the UI that can collect it.
 */
export function BattlefieldTargetingUI({
  decision,
  requirementIndex,
  totalRequirements,
  legalTargets,
  initialSelection,
  onComplete,
  onBack,
  pileButton,
}: {
  decision: ChooseTargetsDecision
  requirementIndex: number
  totalRequirements: number
  /** Legal targets for this requirement, already stripped of picks made for earlier requirements. */
  legalTargets: readonly EntityId[]
  /**
   * Picks to pre-select — non-empty when the player stepped Back into this requirement, or came
   * here from the pile picker on a mixed requirement carrying the cards they picked there.
   */
  initialSelection: readonly EntityId[]
  onComplete: (targets: readonly EntityId[]) => void
  /** Present when an earlier requirement can be revised. */
  onBack?: () => void
  /**
   * Present when this requirement's legal targets *also* include graveyard/exile cards, which are
   * not clickable on the board (Taskmaster, Mercenary Mimic: "target creature on the battlefield or
   * creature card in a graveyard"). Opening hands the picks made here to the pile picker so both
   * halves accumulate into the same slot; the banner otherwise stays exactly as it is, because the
   * board half still has to be clickable.
   */
  pileButton?: {
    /** "Graveyard" / "Exile" / "Graveyard / Exile" — the piles holding the other half. */
    zoneLabel: string
    /** How many valid targets are in those piles. */
    count: number
    onOpen: (carried: readonly EntityId[]) => void
  }
}) {
  const startDecisionSelection = useGameStore((s) => s.startDecisionSelection)
  const decisionSelectionState = useGameStore((s) => s.decisionSelectionState)
  const cancelDecisionSelection = useGameStore((s) => s.cancelDecisionSelection)
  const submitCancelDecision = useGameStore((s) => s.submitCancelDecision)
  const gameState = useGameStore((s) => s.gameState)
  const [isHoveringSource, setIsHoveringSource] = useState(false)
  const responsive = useResponsive()

  const targetReq = decision.targetRequirements[requirementIndex]
  const minTargets = targetReq?.minTargets ?? 1

  // "... with total mana value / power N or less" (Kairi, the Swirling Sky; Nethroi, Apex of
  // Death): a permanent whose own value is over the cap can never be picked, and each click is held
  // to the running total.
  const totalCaps = totalCapsFor(targetReq)
  const selectableTargets = legalTargets.filter((id) => !wouldExceedTotalCaps(totalCaps, [], id))
  const maxTargets = totalCaps.length === 0
    ? targetReq?.maxTargets ?? 1
    : Math.min(targetReq?.maxTargets ?? 1, selectableTargets.length)

  // The source may be a card this player can't see: a spell still in the caster's hand while its
  // targets are chosen (Evangelize asks an opponent). The prompt names it, so show it by name.
  const sourceId = decision.context.sourceId
  const sourceCard = sourceId ? gameState?.cards[sourceId] : undefined
  const sourceName = sourceCard?.name ?? decision.context.sourceName
  const sourceImageUrl = sourceName ? getCardImageUrl(sourceName, sourceCard?.imageUri) : undefined

  // Start decision selection state when this component mounts or requirement changes
  useEffect(() => {
    const selectionState: DecisionSelectionState = {
      decisionId: decision.id,
      validOptions: [...selectableTargets],
      selectedOptions: [...initialSelection],
      selectionGroups: targetReq?.selectionGroups ?? null,
      exclusiveGroups: targetReq?.exclusiveGroups ?? null,
      distinctCategories: targetReq?.distinctCategories ?? null,
      minSelections: minTargets,
      maxSelections: maxTargets,
      prompt: targetReq?.description ?? decision.prompt,
      totalCaps,
    }
    startDecisionSelection(selectionState)

    return () => {
      cancelDecisionSelection(decision.id)
    }
  }, [decision.id, requirementIndex])

  const selectedCount = decisionSelectionState?.selectedOptions.length ?? 0
  const canConfirm = selectedCount >= minTargets && selectedCount <= maxTargets
  const canDecline = minTargets === 0

  const handleConfirm = () => {
    if (canConfirm && decisionSelectionState) {
      const selected = decisionSelectionState.selectedOptions
      cancelDecisionSelection(decision.id)
      onComplete(selected)
    }
  }

  const handleDecline = () => {
    cancelDecisionSelection(decision.id)
    onComplete([])
  }

  const handleCancel = () => {
    cancelDecisionSelection(decision.id)
    submitCancelDecision(decision.id)
  }

  const handleBack = () => {
    cancelDecisionSelection(decision.id)
    onBack?.()
  }

  const handleOpenPile = () => {
    // Carry the board picks over so the pile picker counts them toward this requirement's
    // minimum/maximum and submits them together with whatever is chosen there.
    const carried = [...(decisionSelectionState?.selectedOptions ?? [])]
    cancelDecisionSelection(decision.id)
    pileButton?.onOpen(carried)
  }

  const promptText = targetReq ? choiceHeading(targetReq.description) : decision.prompt
  // The card's picture names it, except on a phone, where the banner has no room for the picture.
  const namesSource = !sourceCard || responsive.isMobile
  const stepLabel = totalRequirements > 1 ? `Step ${requirementIndex + 1} of ${totalRequirements}` : null

  return (
    <DraggableBanner className={`${styles.sideBannerSelection} ${styles.boardSelection}`}>
      {sourceImageUrl && (
        <img
          src={sourceImageUrl}
          alt={`Source: ${decision.context.sourceName ?? 'card'}`}
          className={styles.bannerCardImage}
          onError={(e) => {
            const triedByName = e.currentTarget.src.includes('api.scryfall.com')
            if (sourceName && !triedByName) handleImageError(e, sourceName)
            else e.currentTarget.style.display = 'none'
          }}
          onMouseEnter={() => setIsHoveringSource(true)}
          onMouseLeave={() => setIsHoveringSource(false)}
        />
      )}
      {isHoveringSource && sourceName && !responsive.isMobile && (
        <DecisionCardPreview cardName={sourceName} imageUri={sourceCard?.imageUri} />
      )}
      {(stepLabel || (namesSource && sourceName)) && (
        <div className={styles.bannerStep}>
          {[namesSource ? sourceName : null, stepLabel].filter(Boolean).join(' · ')}
        </div>
      )}
      <div className={styles.bannerTitleSelection}>
        {promptText}
      </div>
      {decision.context.effectHint && (
        <div className={styles.effectHint}>
          {decision.context.effectHint}
        </div>
      )}
      {!(minTargets === 1 && maxTargets === 1) && (
        <PromptProgress ready={canConfirm && selectedCount > 0}>
          {progressLabel(selectedCount, minTargets, maxTargets)}
        </PromptProgress>
      )}
      {!pileButton && selectedCount < maxTargets && (
        <div className={styles.hint}>Click a highlighted target</div>
      )}
      {totalCaps.map((c) => (
        <div key={c.label} className={styles.hint}>
          {`Total ${c.label}: ${totalCapSum(c, decisionSelectionState?.selectedOptions ?? [])} / ${c.cap}`}
        </div>
      ))}
      {decisionSelectionState?.warning && (
        <div className={styles.hint}>
          {decisionSelectionState.warning}
        </div>
      )}
      {pileButton && (
        <div className={styles.hint}>
          {`Click a highlighted permanent, or open the ${pileButton.zoneLabel.toLowerCase()}`}
        </div>
      )}

      <div className={styles.buttonContainerSmall}>
        {pileButton && (
          <button onClick={handleOpenPile} className={`${styles.noButton} ${styles.confirmButtonSmall}`}>
            {`${pileButton.zoneLabel} (${pileButton.count})`}
          </button>
        )}
        {onBack && (
          <button onClick={handleBack} className={`${styles.noButton} ${styles.confirmButtonSmall}`}>
            ← Back
          </button>
        )}
        {canDecline && selectedCount === 0 && (
          <button onClick={handleDecline} className={`${styles.noButton} ${styles.confirmButtonSmall}`}>
            {targetReq?.emptyChoiceLabel ?? 'Decline'}
          </button>
        )}
        {selectedCount > 0 && (
          <button
            onClick={handleConfirm}
            disabled={!canConfirm}
            className={`${styles.confirmButton} ${styles.confirmButtonSmall}`}
          >
            Confirm ({selectedCount})
          </button>
        )}
        {decision.canCancel && (
          <button onClick={handleCancel} className={`${styles.noButton} ${styles.confirmButtonSmall}`}>
            Cancel
          </button>
        )}
      </div>
    </DraggableBanner>
  )
}
