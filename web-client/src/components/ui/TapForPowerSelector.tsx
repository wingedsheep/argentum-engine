import { useCallback, useEffect, useMemo } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { autoSelectForPower, totalPowerOf } from '@/utils/tapForPower'
import prompt from './Prompt.module.css'

/**
 * Compact floating HUD bar for the "tap creatures with total power N" cost, shared by Crew N
 * (Vehicles, CR 702.122a) and Saddle N (Mounts, CR 702.171a).
 *
 * Creatures are picked on the battlefield, not in a list — the board is where their counters,
 * auras and combat state are readable. The bar carries only what the board can't show: distance
 * to N, which picks were going to attack (paying taps them out of combat, marked ⚔), and a
 * one-click pick that spends the creatures that couldn't attack anyway first.
 */
export function TapForPowerSelector() {
  const selection = useGameStore((state) => state.tapForPowerSelectionState)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancelSelection = useGameStore((state) => state.cancelTapForPowerSelection)
  const confirmSelection = useGameStore((state) => state.confirmTapForPowerSelection)
  const toggleCreature = useGameStore((state) => state.toggleTapForPowerCreature)
  const setCreatures = useGameStore((state) => state.setTapForPowerCreatures)

  const selectedPower = useMemo(
    () => (selection ? totalPowerOf(selection.validCreatures, selection.selectedCreatures) : 0),
    [selection]
  )

  const selectedCards = useMemo(() => {
    if (!selection) return []
    return selection.selectedCreatures
      .map((id) => selection.validCreatures.find((c) => c.entityId === id))
      .filter((c): c is NonNullable<typeof c> => c !== undefined)
  }, [selection])

  const requiredPower = selection?.requiredPower ?? 0
  const canConfirm = selection !== null && selectedPower >= requiredPower

  const autoPick = useCallback(() => {
    if (!selection) return
    setCreatures(autoSelectForPower(selection.validCreatures, selection.requiredPower))
  }, [selection, setCreatures])

  // Enter confirms, Escape cancels — this bar owns the whole interaction while it is open.
  useEffect(() => {
    if (!selection) return
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault()
        cancelSelection(interactionEpoch)
      } else if (e.key === 'Enter' && canConfirm) {
        e.preventDefault()
        confirmSelection(interactionEpoch)
      }
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [selection, canConfirm, cancelSelection, confirmSelection, interactionEpoch])

  if (!selection) return null

  const { verb, sourceName, alreadySaddled } = selection
  const fillPercent = requiredPower > 0
    ? Math.min(100, (selectedPower / requiredPower) * 100)
    : 100

  return (
    <div className={prompt.bar} role="group" aria-label={`${verb} ${sourceName}`}>
      <span style={styles.label}>
        {verb} <strong style={styles.sourceName}>{sourceName}</strong>
        {alreadySaddled && (
          <span
            style={styles.alreadyTag}
            title='Already saddled until end of turn — this activation only adds saddlers for "creatures that saddled it this turn" payoffs.'
          >
            already saddled
          </span>
        )}
      </span>

      <span style={styles.progressTrack} aria-hidden="true">
        <span
          style={{
            ...styles.progressFill,
            width: `${fillPercent}%`,
            backgroundColor: canConfirm ? '#4caf50' : '#ff9800',
          }}
        />
      </span>
      <span style={styles.powerInfo}>
        <strong style={{ color: canConfirm ? '#4caf50' : '#ff9800' }}>{selectedPower}</strong>
        <span style={styles.slash}>/</span>
        {requiredPower}
      </span>

      <span className={prompt.barDivider} />

      {selectedCards.length === 0 ? (
        <span style={styles.emptyHint}>Click creatures to tap them</span>
      ) : (
        selectedCards.map((creature) => (
          <button
            key={creature.entityId}
            onClick={() => toggleCreature(creature.entityId)}
            style={{
              ...styles.chip,
              ...(creature.canAttack !== false ? styles.chipAttacker : styles.chipSpare),
            }}
            title={
              creature.canAttack !== false
                ? `${creature.name} can attack this turn — tapping it takes it out of combat. Click to unselect.`
                : `${creature.name} can't attack this turn, so tapping it costs you nothing. Click to unselect.`
            }
          >
            {creature.canAttack !== false && <span aria-hidden="true">⚔</span>}
            {creature.name}
            <span style={styles.chipPower}>{creature.power}</span>
            <span style={styles.chipRemove} aria-hidden="true">×</span>
          </button>
        ))
      )}

      <span className={prompt.barDivider} />
      <button
        onClick={autoPick}
        className={`${prompt.secondary} ${prompt.small}`}
        title="Pick creatures that reach the requirement, spending the ones that can't attack first"
      >
        Auto
      </button>
      <button onClick={() => cancelSelection(interactionEpoch)} className={`${prompt.secondary} ${prompt.small}`}>
        Cancel
      </button>
      <button
        onClick={() => confirmSelection(interactionEpoch)}
        disabled={!canConfirm}
        className={`${prompt.primary} ${prompt.small}`}
      >
        {verb}
      </button>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  label: {
    color: '#ccc',
    fontSize: 14,
    whiteSpace: 'nowrap',
  },
  sourceName: {
    color: '#fff',
  },
  alreadyTag: {
    marginLeft: 6,
    color: '#d99a4e',
    fontSize: 11,
  },
  progressTrack: {
    display: 'inline-block',
    width: 70,
    height: 6,
    borderRadius: 3,
    backgroundColor: 'rgba(255, 255, 255, 0.12)',
    overflow: 'hidden',
  },
  progressFill: {
    display: 'block',
    height: '100%',
    borderRadius: 3,
    transition: 'width 120ms ease-out, background-color 120ms ease-out',
  },
  powerInfo: {
    color: '#aaa',
    fontSize: 14,
    whiteSpace: 'nowrap',
  },
  slash: {
    color: '#8f98ac',
    margin: '0 2px',
  },
  emptyHint: {
    color: '#aab2c3',
    fontSize: 12,
    whiteSpace: 'nowrap',
  },
  chip: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: 5,
    padding: '3px 8px',
    fontSize: 12,
    color: '#eee',
    border: '1px solid',
    borderRadius: 12,
    cursor: 'pointer',
    fontFamily: 'inherit',
    whiteSpace: 'nowrap',
  },
  chipAttacker: {
    backgroundColor: 'rgba(255, 152, 0, 0.14)',
    borderColor: 'rgba(255, 152, 0, 0.55)',
  },
  chipSpare: {
    backgroundColor: 'rgba(76, 175, 80, 0.12)',
    borderColor: 'rgba(76, 175, 80, 0.45)',
  },
  chipPower: {
    color: '#bbb',
    fontVariantNumeric: 'tabular-nums',
  },
  chipRemove: {
    color: '#aab2c3',
    fontSize: 13,
    lineHeight: 1,
  },
}
