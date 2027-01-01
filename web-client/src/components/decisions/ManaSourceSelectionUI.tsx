import { useEffect, useMemo, useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { usePlayer } from '@/store/selectors'
import type { DecisionSelectionState } from '@/store/slices'
import type {
  ManaSourceOption,
  SelectManaSourcesDecision,
} from '@/types'
import {
  manaCostAfterPhyrexianLife,
  parseManaCost,
  phyrexianLifePaymentColors,
  trimAutoTapPreview,
} from '@/utils/manaCost'
import { computeCoverage, isCovered, toPip } from './manaCoverage'
import { AbilityText, ManaSymbol } from '../ui/ManaSymbols'
import { PhyrexianLifeToggles } from '../ui/PhyrexianLifeToggles'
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
/**
 * The indices of [costSymbols]' Phyrexian pips that [colors] (server enum names) pay with life —
 * the server's suggestion, mapped onto the pips the prompt shows.
 */
function lifePipIndicesFor(costSymbols: readonly string[], colors: readonly string[]): number[] {
  const used = new Set<number>()
  for (const color of colors) {
    const pip = toPip(color)
    const index = costSymbols.findIndex(
      (symbol, i) => !used.has(i) && symbol.endsWith('/P') && symbol.split('/')[0] === pip,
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
  const setDecisionSelection = useGameStore((s) => s.setDecisionSelection)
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
  // once per decision: a mid-payment refresh (a mana ability activated) re-seeds the sources but
  // keeps the player's life choices, which don't depend on what is tapped.
  const [lifePips, setLifePips] = useState<number[]>([])
  useEffect(() => {
    setLifePips(lifePipIndicesFor(costSymbols, decision.suggestedPhyrexianLifePayments ?? []))
  }, [decision.id, decision.requiredCost])
  const life = player?.life ?? 0
  const manaSymbols = useMemo(
    () => costSymbols.filter((_, i) => !lifePips.includes(i)),
    [costSymbols, lifePips],
  )
  // Flipping a pip re-fits the selected sources to the mana still owed — paying a pip with life
  // frees the land that was making it, paying it with mana again picks one up — keeping the
  // player's own picks first, as the cast-time picker does.
  const toggleLifePip = (index: number) => {
    const next = lifePips.includes(index)
      ? lifePips.filter((i) => i !== index)
      : [...lifePips, index].sort((a, b) => a - b)
    setLifePips(next)
    const available = decision.availableSources.map((s) => s.entityId)
    const order = [...selectedManaSources, ...available.filter((id) => !selectedManaSources.includes(id))]
    const owed = parseManaCost(manaCostAfterPhyrexianLife(decision.requiredCost, next))
    setDecisionSelection([...trimAutoTapPreview(order, decision.availableSources, owed), ...selectedWaterbend])
  }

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
  const lifePayments = phyrexianLifePaymentColors(decision.requiredCost, lifePips)
  // Nothing can pay the cost: declining is the only answer (the server refuses a payment).
  const payAvailable = decision.payAvailable !== false
  const isCostCovered = payAvailable && coverage.every(isCovered)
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

      {decision.phyrexianLifePayable && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4, margin: '2px 0 6px' }}>
          <PhyrexianLifeToggles
            symbols={costSymbols}
            lifePipIndices={lifePips}
            life={life}
            onToggle={toggleLifePip}
            fontSize={12}
            pipSize={18}
          />
        </div>
      )}

      {payAvailable ? (
        <>
          <div className={styles.hint}>
            {isCostCovered ? 'Cost covered — press Pay.' : 'Click a highlighted source to tap it.'}
          </div>
          {/* The escape hatch for costs the highlighted menu can't cover. */}
          <div className={styles.hint} style={{ opacity: 0.7, fontSize: 11 }}>
            You can also click any permanent to use its mana ability.
          </div>
        </>
      ) : (
        <div className={styles.hint}>You have no way to pay this. Decline to continue.</div>
      )}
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
          title={payAvailable ? undefined : 'Not possible right now'}
          className={`${styles.confirmButton} ${styles.confirmButtonSmall}`}
        >
          {payLabel}
        </button>
        {decision.canDecline && (
          <button
            onClick={handleDecline}
            className={`${styles.noButton} ${styles.confirmButtonSmall}`}
          >
            Decline
          </button>
        )}
      </div>
    </DraggableBanner>
  )
}
