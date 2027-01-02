import { useGameStore } from '@/store/gameStore.ts'
import { AmountDialog } from './AmountDialog'
import prompt from './Prompt.module.css'

/**
 * Selector overlay for the Blight X variable additional cost.
 * Player picks X (0..maxX, capped at the greatest toughness among their
 * creatures). When X > 0 the pipeline drops into battlefield-targeting
 * afterward so the player can click the creature that receives the
 * X -1/-1 counters directly on the board.
 */
export function BlightVariableSelector() {
  const state = useGameStore((s) => s.blightVariableSelectionState)
  const updateX = useGameStore((s) => s.updateBlightVariableX)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancel = useGameStore((s) => s.cancelBlightVariableSelection)
  const confirm = useGameStore((s) => s.confirmBlightVariableSelection)

  if (!state) return null

  const { cardName, maxX, selectedX } = state

  return (
    <AmountDialog
      title="Blight X"
      source={cardName}
      label="X ="
      value={selectedX}
      min={0}
      max={maxX}
      onChange={updateX}
      onCancel={() => cancel(interactionEpoch)}
      onConfirm={() => confirm(interactionEpoch)}
      confirmLabel={selectedX > 0 ? 'Continue' : 'Cast'}
    >
      <p className={prompt.dialogNote}>
        {selectedX > 0
          ? `Next, click the creature that gets the ${selectedX} -1/-1 counter${selectedX === 1 ? '' : 's'}.`
          : 'No counters will be placed.'}
      </p>
      <p className={prompt.dialogNote}>
        {maxX === 0
          ? 'You control no creatures — X must be 0.'
          : `At most ${maxX}, the greatest toughness among your creatures`}
      </p>
    </AmountDialog>
  )
}
