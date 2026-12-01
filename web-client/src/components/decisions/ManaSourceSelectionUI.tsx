import { type CSSProperties, useEffect, useMemo, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { usePlayer } from '@/store/selectors'
import type { DecisionSelectionState } from '@/store/slices'
import type {
  ManaSourceOption,
  SelectManaSourcesDecision,
} from '@/types'
import { parseManaCost } from '@/utils/manaCost'
import { computeCoverage, isCovered, toPip } from './manaCoverage'
import { AbilityText, ManaSymbol } from '../ui/ManaSymbols'
import { DraggableBanner } from './DraggableBanner'
import styles from './DecisionUI.module.css'


/**
 * Payment UI for a [SelectManaSourcesDecision] — the engine asking one player for mana outside of
 * casting a spell (ward, "you may pay {B}", an attack tax, a draw replacement).
 *
 * There are two ways to produce the mana, and the banner has to make both discoverable:
 *  1. **Click a highlighted source.** The engine pre-computed a menu of `{T}`-shaped sources; they
 *     light up on the battlefield and are tapped when the player confirms.
 *  2. **Activate a mana ability from a permanent's menu.** CR 605.3a allows this whenever a rule or
 *     effect asks for a mana payment, and it is the only route for anything the solver can't model
 *     — Ashnod's Altar, a Forage sub-cost, an ability with no `{T}` in its activation cost. That
 *     mana lands in the pool immediately, so the readout below counts it as already paid.
 */
const PIP_TO_COLOR_NAME: Record<string, string> = {
  W: 'WHITE', U: 'BLUE', B: 'BLACK', R: 'RED', G: 'GREEN',
}

/** A Phyrexian pip (`W/P`, `W/U/P`) may be paid with 2 life (CR 107.4f); its life colour is its first half. */
const isPhyrexianPip = (symbol: string) => symbol.endsWith('/P')
const phyrexianPipColor = (symbol: string) => symbol.split('/')[0]!

/**
 * The indices of [costSymbols]' Phyrexian pips that [colors] (server enum names) pay with life —
 * the server's suggestion, mapped onto the pips the prompt shows.
 */
function lifePipIndicesFor(costSymbols: readonly string[], colors: readonly string[]): number[] {
  const used = new Set<number>()
  for (const color of colors) {
    const pip = toPip(color)
    const index = costSymbols.findIndex(
      (symbol, i) => !used.has(i) && isPhyrexianPip(symbol) && phyrexianPipColor(symbol) === pip,
    )
    if (index >= 0) used.add(index)
  }
  return [...used].sort((a, b) => a - b)
}

export function ManaSourceSelectionUI({
  decision,
}: {
  decision: SelectManaSourcesDecision
}) {
  const startDecisionSelection = useGameStore((s) => s.startDecisionSelection)
  const decisionSelectionState = useGameStore((s) => s.decisionSelectionState)
  const cancelDecisionSelection = useGameStore((s) => s.cancelDecisionSelection)
  const submitManaSourcesDecision = useGameStore((s) => s.submitManaSourcesDecision)
  const player = usePlayer(decision.playerId)
  const manaPool = player?.manaPool ?? null
  const acceptedColors = player?.manaPaymentColors

  const waterbendPermanents = decision.waterbendPermanents ?? []
  const waterbendIds = useMemo(
    () => new Set(waterbendPermanents.map((p) => p.entityId)),
    [waterbendPermanents],
  )

  // Start decision selection state when this component mounts. Both mana sources and
  // Waterbend-eligible permanents are clickable on the battlefield; they're partitioned on submit.
  //
  // Re-runs on `autoPaySuggestion` as well as on a new decision id. Activating a mana ability
  // mid-payment re-raises the *same* decision, refreshed: the source just tapped is gone from
  // `availableSources` and the suggestion now covers only what the new floating mana doesn't. That
  // is the signal that the board moved under the player, so the selection is re-seeded from it —
  // otherwise a pre-selected land stays ticked and Pay taps it on top of mana already in the pool.
  const suggestionKey = decision.autoPaySuggestion.join(',')
  useEffect(() => {
    const validOptions = [
      ...decision.availableSources.map((s) => s.entityId),
      ...waterbendPermanents.map((p) => p.entityId),
    ]
    const selectionState: DecisionSelectionState = {
      decisionId: decision.id,
      validOptions,
      selectedOptions: decision.autoPaySuggestion.filter((id) => validOptions.includes(id)),
      minSelections: 1,
      maxSelections: validOptions.length,
      prompt: decision.prompt,
    }
    startDecisionSelection(selectionState)

    return () => {
      cancelDecisionSelection(decision.id)
    }
  }, [decision.id, suggestionKey])

  const selectedOptions = decisionSelectionState?.selectedOptions

  // Partition the clicked permanents: mana sources vs Waterbend taps (each pays {1} generic).
  const selectedWaterbend = useMemo(
    () => (selectedOptions ?? []).filter((id) => waterbendIds.has(id)),
    [selectedOptions, waterbendIds],
  )
  const selectedManaSources = useMemo(
    () => (selectedOptions ?? []).filter((id) => !waterbendIds.has(id)),
    [selectedOptions, waterbendIds],
  )

  const sacrificedSources = useMemo(() => {
    if (!selectedOptions) return []
    const byId = new Map(decision.availableSources.map((s) => [s.entityId, s]))
    return selectedOptions
      .map((id) => byId.get(id))
      .filter((s): s is ManaSourceOption => !!s && !!s.requiresSacrifice)
  }, [selectedOptions, decision.availableSources])

  const costSymbols = useMemo(
    () => parseManaCost(decision.requiredCost),
    [decision.requiredCost],
  )
  // Phyrexian pips the player pays with 2 life instead of mana, seeded from the server's suggestion
  // and re-seeded whenever the decision is refreshed (same trigger as the source selection above).
  const suggestedLifeKey = (decision.suggestedPhyrexianLifePayments ?? []).join(',')
  const [lifePips, setLifePips] = useState<number[]>([])
  useEffect(() => {
    setLifePips(lifePipIndicesFor(costSymbols, decision.suggestedPhyrexianLifePayments ?? []))
  }, [decision.id, suggestionKey, suggestedLifeKey, costSymbols])
  const life = player?.life ?? 0
  const hasPhyrexianPips = costSymbols.some(isPhyrexianPip)
  const manaSymbols = useMemo(
    () => costSymbols.filter((_, i) => !lifePips.includes(i)),
    [costSymbols, lifePips],
  )
  const toggleLifePip = (index: number) =>
    setLifePips((current) =>
      current.includes(index) ? current.filter((i) => i !== index) : [...current, index].sort((a, b) => a - b),
    )

  const coverage = useMemo(
    () =>
      computeCoverage(
        manaSymbols,
        manaPool,
        selectedManaSources,
        decision.availableSources,
        selectedWaterbend.length,
        acceptedColors,
      ),
    [manaSymbols, manaPool, selectedManaSources, selectedWaterbend, decision.availableSources, acceptedColors],
  )
  const lifePayments = lifePips.map((i) => PIP_TO_COLOR_NAME[phyrexianPipColor(costSymbols[i]!)] ?? phyrexianPipColor(costSymbols[i]!))
  const isCostCovered = coverage.every(isCovered)
  const floatingCoversAll = coverage.every((pip) => pip.floating || pip.symbol === 'X')

  const handleAutoPay = () => {
    submitManaSourcesDecision(decision.id, [], true)
    cancelDecisionSelection(decision.id)
  }

  const handleConfirm = () => {
    if (!isCostCovered) return
    // A payment made entirely from mana the player floated themselves submits no sources; the
    // server distinguishes it from a refusal by the absence of the `declined` flag.
    // Every pip paid with life leaves nothing for the selected sources to pay; don't tap them.
    const sources = manaSymbols.length === 0 ? [] : selectedManaSources
    const waterbend = manaSymbols.length === 0 ? [] : selectedWaterbend
    submitManaSourcesDecision(decision.id, sources, false, waterbend, false, lifePayments)
    cancelDecisionSelection(decision.id)
  }

  const handleDecline = () => {
    submitManaSourcesDecision(decision.id, [], false, [], true)
    cancelDecisionSelection(decision.id)
  }

  const payLabel = manaSymbols.length === 0
    ? 'Pay'
    : floatingCoversAll && selectedManaSources.length === 0 ? 'Pay' : `Pay (${selectedManaSources.length})`

  return (
    <DraggableBanner className={styles.sideBannerSelection}>
      <div className={styles.bannerTitleSelection}>
        {decision.canDecline ? 'Pay cost?' : 'Pay cost'}
      </div>
      {decision.context.sourceName && (
        <div className={styles.hint}>
          <AbilityText text={decision.prompt} size={13} />
        </div>
      )}

      {/* Live readout: solid = already floating, outlined = will be tapped on Pay, dim = missing. */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 6, margin: '6px 0' }}>
        {lifePips.map((i) => (
          <span
            key={`life-${i}`}
            title="Paid with 2 life"
            style={{ display: 'inline-flex', borderRadius: '50%', boxShadow: '0 0 0 2px rgba(239, 68, 68, 0.9)' }}
          >
            <ManaSymbol symbol={costSymbols[i]!} size={20} />
          </span>
        ))}
        {coverage.map((pip, i) => (
          <span
            key={i}
            title={pip.floating ? 'Paid from your mana pool' : pip.pending ? 'Covered by a selected source' : 'Not yet covered'}
            style={{
              display: 'inline-flex',
              borderRadius: '50%',
              opacity: pip.floating ? 1 : pip.pending ? 0.85 : 0.3,
              filter: isCovered(pip) ? 'none' : 'grayscale(70%)',
              boxShadow: pip.pending ? '0 0 0 2px rgba(120, 220, 140, 0.9)' : 'none',
              transition: 'opacity 0.15s, filter 0.15s, box-shadow 0.15s',
            }}
          >
            <ManaSymbol symbol={pip.symbol} size={20} />
          </span>
        ))}
      </div>

      {hasPhyrexianPips && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4, margin: '2px 0 6px' }}>
          {costSymbols.map((symbol, index) => {
            if (!isPhyrexianPip(symbol)) return null
            const paidWithLife = lifePips.includes(index)
            const canPayLife = paidWithLife || (lifePips.length + 1) * 2 <= life
            const segment = (active: boolean, enabled: boolean, accent: string): CSSProperties => ({
              padding: '2px 8px',
              border: 'none',
              background: active ? accent : 'transparent',
              color: active ? '#fff' : enabled ? '#bbb' : '#555',
              fontWeight: active ? 700 : 500,
              fontSize: 12,
              cursor: enabled && !active ? 'pointer' : 'default',
              display: 'flex',
              alignItems: 'center',
              gap: 4,
            })
            return (
              <div key={index} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <ManaSymbol symbol={symbol} size={18} />
                <div
                  role="radiogroup"
                  aria-label={`Pay {${symbol}} with`}
                  style={{ display: 'flex', borderRadius: 6, border: '1px solid #555', overflow: 'hidden' }}
                >
                  <button
                    type="button"
                    role="radio"
                    aria-checked={!paidWithLife}
                    onClick={paidWithLife ? () => toggleLifePip(index) : undefined}
                    style={segment(!paidWithLife, true, 'rgba(37, 99, 235, 0.85)')}
                  >
                    <ManaSymbol symbol={phyrexianPipColor(symbol)} size={12} /> Mana
                  </button>
                  <button
                    type="button"
                    role="radio"
                    aria-checked={paidWithLife}
                    disabled={!canPayLife}
                    title={canPayLife ? undefined : 'Not enough life'}
                    onClick={paidWithLife ? undefined : () => toggleLifePip(index)}
                    style={segment(paidWithLife, canPayLife, 'rgba(185, 28, 28, 0.9)')}
                  >
                    ♥ 2 Life
                  </button>
                </div>
              </div>
            )
          })}
          {lifePips.length > 0 && (
            <span style={{ color: '#fca5a5', fontSize: 12 }}>
              Life {life} → {life - lifePips.length * 2}
            </span>
          )}
        </div>
      )}

      <div className={styles.hint}>
        {isCostCovered ? 'Cost covered — press Pay.' : 'Click a highlighted source to tap it.'}
      </div>
      {/* Always visible: the escape hatch for costs the highlighted menu can't cover. */}
      <div className={styles.hint} style={{ opacity: 0.7, fontSize: 11 }}>
        You can also click any permanent to use its mana ability.
      </div>
      {waterbendPermanents.length > 0 && (
        <div className={styles.hint}>
          <AbilityText
            text="Waterbend: tap artifacts/creatures you control to pay {1} each."
            size={12}
          />
          {selectedWaterbend.length > 0 && (
            <div>{selectedWaterbend.length} tapped for Waterbend</div>
          )}
        </div>
      )}
      {sacrificedSources.length > 0 && (
        <div className={styles.effectHint}>
          Will sacrifice: {sacrificedSources.map((s) => s.name).join(', ')}
        </div>
      )}

      <div className={styles.buttonContainerSmall}>
        {!decision.canDecline && (
          <button
            onClick={handleAutoPay}
            className={`${styles.confirmButton} ${styles.confirmButtonSmall}`}
          >
            Auto Pay
          </button>
        )}
        <button
          onClick={handleConfirm}
          disabled={!isCostCovered}
          className={`${styles.confirmButton} ${styles.confirmButtonSmall}`}
        >
          {payLabel}
        </button>
        {decision.canDecline && (
          <button
            onClick={handleDecline}
            className={`${styles.confirmButton} ${styles.confirmButtonSmall}`}
          >
            Decline
          </button>
        )}
      </div>
    </DraggableBanner>
  )
}
