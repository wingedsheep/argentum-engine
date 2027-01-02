/**
 * Everything drawn only once a game is under way. App loads this after the first paint, because it
 * is about a third of the client and the home screen needs none of it; don't import it statically.
 */
import { memo } from 'react'
import { DecisionUI } from '@/components/decisions/DecisionUI'
import { RevealedCardsUI } from '@/components/decisions/RevealedCardsUI'
import { AfterVote } from '@/components/votes/VoteBoardUI'
import { ClashUI } from '@/components/clash/ClashUI'
import { XCostSelector } from '@/components/ui/XCostSelector'
import { ModalModeSelector } from '@/components/ui/ModalModeSelector'
import { BlightVariableSelector } from '@/components/ui/BlightVariableSelector'
import { PayXLifeSelector } from '@/components/ui/PayXLifeSelector'
import { ConvokeSelector } from '@/components/ui/ConvokeSelector'
import { TapForGenericSelector } from '@/components/ui/TapForGenericSelector'
import { HarmonizeSelector } from '@/components/ui/HarmonizeSelector'
import { TapForPowerSelector } from '@/components/ui/TapForPowerSelector'
import { DelveSelector } from '@/components/ui/DelveSelector'
import { DamageDistributionModal } from '@/components/decisions/DamageDistributionModal'

export { GameBoard } from './GameBoard'
export { StandaloneConcedeButton } from './overlay'
export { MulliganUI } from '@/components/mulligan/MulliganUI'

/**
 * The in-game interaction overlays. None takes props beyond the epoch key — each reads its own
 * store slice — so memoizing the group keeps App's own re-render on every server message (it
 * watches gameState and legalActions to drive combat mode) from re-rendering all of them.
 * Each key is `<overlay>:<epoch>`: the epoch remounts the overlay when the interaction changes, and
 * the prefix keeps the siblings' keys distinct, which React requires within one fragment.
 */
export const InGameOverlays = memo(function InGameOverlays({ interactionEpoch }: { interactionEpoch: string | null }) {
  return (
    <>
      {/* X cost selection overlay (when casting spells with X in cost) */}
      <XCostSelector key={`XCostSelector:${interactionEpoch}`} />

      {/* Blight X variable additional cost overlay (e.g., Soul Immolation) */}
      <BlightVariableSelector key={`BlightVariableSelector:${interactionEpoch}`} />
      <PayXLifeSelector key={`PayXLifeSelector:${interactionEpoch}`} />

      {/* Choose-N modal (Spree / "choose one or more") mode-selection panel */}
      <ModalModeSelector key={`ModalModeSelector:${interactionEpoch}`} />

      {/* Convoke selection overlay (when casting spells with Convoke) */}
      <ConvokeSelector key={`ConvokeSelector:${interactionEpoch}`} />

      {/* Tap-for-generic selection overlay (improvise CR 702.126 / waterbend costs) */}
      <TapForGenericSelector key={`TapForGenericSelector:${interactionEpoch}`} />

      {/* Harmonize creature-tap overlay (when casting from graveyard via Harmonize) */}
      <HarmonizeSelector key={`HarmonizeSelector:${interactionEpoch}`} />

      {/* Tap-for-power selection overlay (crewing Vehicles / saddling Mounts) */}
      <TapForPowerSelector key={`TapForPowerSelector:${interactionEpoch}`} />

      {/* Delve selection overlay (when casting spells with Delve) */}
      <DelveSelector key={`DelveSelector:${interactionEpoch}`} />

      {/* Damage distribution overlay (for DividedDamageEffect spells like Forked Lightning) */}
      <DamageDistributionModal key={`DamageDistributionModal:${interactionEpoch}`} />

      {/* Decision overlay (for pending decisions like discard to hand size) */}
      <AfterVote>
        <DecisionUI />

        {/* Revealed cards overlay (hand reveals and library reveals) */}
        <RevealedCardsUI />
      </AfterVote>

      {/* Clash: both cards, the winner, and the top-or-bottom choice */}
      <ClashUI />
    </>
  )
})
