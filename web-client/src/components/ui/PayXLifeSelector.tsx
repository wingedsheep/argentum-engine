import { useGameStore } from '@/store/gameStore.ts'
import { AmountDialog } from './AmountDialog'
import prompt from './Prompt.module.css'

/**
 * Selector overlay for the "pay X life" variable additional cost
 * (AdditionalCost.PayXLife, e.g. Vicious Rivalry). The player picks X
 * (0..maxX, capped at their current life total) and that single X both
 * pays the life and drives the spell's effect. Unlike Blight X, there is
 * no follow-up target step — confirming submits the cast directly.
 */
export function PayXLifeSelector() {
  const state = useGameStore((s) => s.payXLifeSelectionState)
  const updateX = useGameStore((s) => s.updatePayXLifeX)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancel = useGameStore((s) => s.cancelPayXLifeSelection)
  const confirm = useGameStore((s) => s.confirmPayXLifeSelection)

  if (!state) return null

  const { cardName, maxX, selectedX } = state

  return (
    <AmountDialog
      title="Pay X Life"
      source={cardName}
      label="X ="
      value={selectedX}
      min={0}
      max={maxX}
      onChange={updateX}
      onCancel={() => cancel(interactionEpoch)}
      onConfirm={() => confirm(interactionEpoch)}
      confirmLabel="Cast"
    >
      <p className={prompt.dialogNote}>
        {selectedX > 0
          ? `You'll pay ${selectedX} life as an additional cost.`
          : 'No life will be paid.'}
      </p>
      <p className={prompt.dialogNote}>
        {maxX === 0
          ? 'You have no life to pay — X must be 0.'
          : `At most ${maxX}, your current life total`}
      </p>
    </AmountDialog>
  )
}
