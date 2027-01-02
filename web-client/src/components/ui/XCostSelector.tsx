import { useGameStore } from '@/store/gameStore.ts'
import { AbilityText } from './ManaSymbols'
import { AmountDialog } from './AmountDialog'
import { XManaNote } from './XManaNote'
import prompt from './Prompt.module.css'
import type { GameAction } from '@/types/actions'

/** What confirming does: only a spell is cast; cycling, suspending and turning face up aren't. */
function confirmLabel(actionType: GameAction['type']): string {
  switch (actionType) {
    case 'ActivateAbility':
      return 'Activate'
    case 'CycleCard':
      return 'Cycle'
    case 'SuspendCardFromHand':
      return 'Suspend'
    case 'TurnFaceUp':
      return 'Turn Face Up'
    default:
      return 'Cast'
  }
}

/**
 * Picks X before a cast or activation goes on.
 * Shown when casting spells with {X} in their mana cost.
 */
export function XCostSelector() {
  const xSelectionState = useGameStore((state) => state.xSelectionState)
  const updateXValue = useGameStore((state) => state.updateXValue)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancelXSelection = useGameStore((state) => state.cancelXSelection)
  const confirmXSelection = useGameStore((state) => state.confirmXSelection)

  const oracleText = useGameStore((state) => {
    const action = xSelectionState?.actionInfo.action
    return action?.type === 'CastSpell' ? state.gameState?.cards[action.cardId]?.oracleText : undefined
  })

  if (!xSelectionState) return null

  const { cardName, minX, maxX, selectedX, isRepeatCount, isAdditionalManaForCounters } = xSelectionState
  const actionType = xSelectionState.actionInfo.action.type
  const title = isAdditionalManaForCounters
    ? 'Pay Extra Mana for +1/+1 Counters?'
    : isRepeatCount
      ? 'Activate How Many Times?'
      : 'Choose X Value'
  const valueLabel = isAdditionalManaForCounters ? 'Extra mana =' : isRepeatCount ? 'Times =' : 'X ='
  const maxLabel = isAdditionalManaForCounters
    ? 'Each extra mana adds a +1/+1 counter. Maximum'
    : isRepeatCount
      ? 'Maximum activations'
      : 'Maximum X'

  // "As an additional cost to cast this spell, discard X cards at random.": what X costs beyond mana,
  // shown before confirming because nothing asks again when the engine picks the cards.
  const additionalCostText = oracleText?.split('\n').find((line) => /^As an additional cost\b.*\bX\b/.test(line))

  return (
    <AmountDialog
      title={title}
      source={<AbilityText text={cardName} />}
      label={valueLabel}
      value={selectedX}
      min={minX}
      max={maxX}
      onChange={updateXValue}
      onCancel={() => cancelXSelection(interactionEpoch)}
      onConfirm={() => confirmXSelection(interactionEpoch)}
      confirmLabel={confirmLabel(actionType)}
      blockBoard
    >
      {additionalCostText && <p className={prompt.dialogNote}>{additionalCostText}</p>}
      {actionType === 'SuspendCardFromHand' && (
        <p className={prompt.dialogNote}>
          Exiled with {selectedX} time counter{selectedX === 1 ? '' : 's'}
        </p>
      )}
      {xSelectionState.actionInfo.xAlsoPaidInLife && (
        <p className={prompt.dialogNote}>You pay {selectedX} life</p>
      )}
      {!isRepeatCount && !isAdditionalManaForCounters && (
        <XManaNote colors={xSelectionState.actionInfo.xManaColors} style={{ marginTop: 12 }} />
      )}
      <p className={prompt.dialogNote}>{maxLabel}: {maxX}</p>
    </AmountDialog>
  )
}
