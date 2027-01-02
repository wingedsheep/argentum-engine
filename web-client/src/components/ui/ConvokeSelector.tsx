import { useMemo } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { useViewingPlayer } from '@/store/selectors'
import {
  estimatedShortfall,
  getRemainingCostAfterConvoke,
  parseManaCost,
} from '@/utils/manaCost'
import { ManaSymbol } from './ManaSymbols'
import { XManaNote } from './XManaNote'
import prompt from './Prompt.module.css'

/**
 * Compact floating HUD bar for convoke selection.
 * Shows mana cost progress and confirm/cancel buttons while
 * creatures are selected directly on the battlefield.
 *
 * The cost arithmetic here is a *readout*, not a rule: the remaining-cost and shortfall numbers
 * come from the shared `utils/manaCost` estimate, and the Cast button is never disabled on them.
 * The server decides whether the selection is payable and rejects one that isn't with a message
 * naming the creature (see `AlternativePaymentHandler.validateForSpell`).
 */
export function ConvokeSelector() {
  const convokeSelectionState = useGameStore((state) => state.convokeSelectionState)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancelConvokeSelection = useGameStore((state) => state.cancelConvokeSelection)
  const confirmConvokeSelection = useGameStore((state) => state.confirmConvokeSelection)
  const viewingPlayer = useViewingPlayer()
  const manaPool = viewingPlayer?.manaPool

  const originalSymbols = useMemo(() => {
    if (!convokeSelectionState) return []
    return parseManaCost(convokeSelectionState.manaCost)
  }, [convokeSelectionState?.manaCost])

  const remainingSymbols = useMemo(() => {
    if (!convokeSelectionState) return []
    const convoked: Record<string, { color: string | null }> = {}
    for (const c of convokeSelectionState.selectedCreatures) convoked[c.entityId] = { color: c.payingColor }
    return getRemainingCostAfterConvoke(originalSymbols, convoked)
  }, [originalSymbols, convokeSelectionState?.selectedCreatures])

  // Conditional mana ("spend this mana only to …") counts only when the server flagged it
  // eligible for this exact cast — e.g. Ashling, Rimebound's mana on an MV4+ spell.
  const eligibleRestricted = convokeSelectionState?.actionInfo.eligibleRestrictedMana

  const convokedIds = useMemo(
    () => new Set(convokeSelectionState?.selectedCreatures.map(c => c.entityId) ?? []),
    [convokeSelectionState?.selectedCreatures]
  )

  if (!convokeSelectionState) return null

  const { cardName, selectedCreatures, actionInfo } = convokeSelectionState
  const isAbility = actionInfo.action.type === 'ActivateAbility'

  const shortfall = estimatedShortfall(
    remainingSymbols, manaPool, eligibleRestricted, actionInfo.availableManaSources, convokedIds
  )

  return (
    <div className={prompt.bar}>
      <span style={styles.label}>
        {isAbility ? 'Tap creatures for' : 'Convoke'} <strong>{cardName}</strong>
      </span>
      <span className={prompt.barDivider} />
      <span style={styles.costLabel}>Cost:</span>
      <div style={styles.manaSymbols}>
        {originalSymbols.map((symbol, i) => (
          <ManaSymbol key={i} symbol={symbol} size={18} />
        ))}
      </div>
      <span style={styles.arrow}>→</span>
      <div style={styles.manaSymbols}>
        {remainingSymbols.length > 0 ? (
          remainingSymbols.map((symbol, i) => (
            <ManaSymbol key={i} symbol={symbol} size={18} />
          ))
        ) : (
          <span style={styles.freeCast}>Free!</span>
        )}
      </div>
      <span style={styles.count}>
        ({selectedCreatures.length} tapped)
      </span>
      {shortfall > 0 && (
        <span style={styles.shortfall} title="An estimate — the server has the final say">
          may be {shortfall} short
        </span>
      )}
      <XManaNote colors={actionInfo.xManaColors} style={{ fontSize: 12 }} />
      <span className={prompt.barDivider} />
      <button onClick={() => cancelConvokeSelection(interactionEpoch)} className={`${prompt.secondary} ${prompt.small}`}>
        Cancel
      </button>
      <button onClick={() => confirmConvokeSelection(interactionEpoch)} className={`${prompt.primary} ${prompt.small}`}>
        {isAbility ? 'Activate' : 'Cast'}
      </button>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  label: {
    color: '#ccc',
    fontSize: 14,
  },
  costLabel: {
    color: '#aab2c3',
    fontSize: 13,
  },
  manaSymbols: {
    display: 'flex',
    alignItems: 'center',
    gap: 3,
  },
  arrow: {
    color: '#8f98ac',
    fontSize: 14,
  },
  freeCast: {
    color: '#7fd68a',
    fontWeight: 'bold',
    fontSize: 13,
  },
  count: {
    color: '#8f98ac',
    fontSize: 12,
  },
  shortfall: {
    color: '#e0a83a',
    fontSize: 12,
  },
}
