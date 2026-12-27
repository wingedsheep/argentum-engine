/**
 * Pure functions for the action pipeline coordinator.
 *
 * - computePhases: determines the ordered phase list from action info flags
 * - mergeResult: applies a phase result to the accumulated action
 * - enterPhase: calls the appropriate start* method for a phase
 */
import type {
  ChosenTarget,
  EntityId,
  LegalActionInfo,
  GameAction,
  ClientGameState,
} from '@/types'
import type { AdditionalCostInfo } from '@/types/messages'
import { TAP_FOR_GENERIC_LABEL_IMPROVISE, TAP_FOR_GENERIC_LABEL_WATERBEND } from '@/types'
import { materializeX, parseManaCost } from '@/utils/manaCost'
import { castOfferFace } from '@/utils/castFace'
import { announcedX, describeWithX, reachableUnderX } from './xTargetCount'
import type {
  PipelinePhase,
  PhaseResult,
  TargetingState,
  ModalModeSelectionState,
  XSelectionState,
  BlightVariableSelectionState,
  PayXLifeSelectionState,
  ConvokeSelectionState,
  TapForGenericSelectionState,
  HarmonizeSelectionState,
  DelveSelectionState,
  CounterDistributionState,
  ManaColorSelectionState,
  DamageDistributionState,
} from '../types'

/**
 * Non-battlefield, non-stack zones a targeted card can live in. A target whose card is in one of
 * these is sent to the server as a `Card` target tagged with its zone, so a cross-zone union
 * requirement (Sorceress's Schemes: graveyard ∪ exile) matches it to the correct clause.
 */
const CARD_TARGET_ZONES = new Set(['Graveyard', 'Exile', 'Hand', 'Library', 'Command', 'Ante'])

/** The entity a chosen target points at, whichever arm of the union it is. */
export function targetEntityId(target: ChosenTarget): EntityId {
  switch (target.type) {
    case 'Player':
      return target.playerId
    case 'Permanent':
      return target.entityId
    case 'Spell':
      return target.spellEntityId
    case 'Card':
      return target.cardId
  }
}

/**
 * The additional cost a `costPayment` phase pays: the action's own `additionalCostInfo`, or — for a
 * spell with several selection costs ("discard a card and sacrifice a creature") — the
 * `costIndex`-th entry of its `alsoRequired` chain.
 */
export function costInfoForPhase(
  actionInfo: LegalActionInfo,
  phase: PipelinePhase | undefined,
): AdditionalCostInfo | undefined {
  const costInfo = actionInfo.additionalCostInfo
  const index = phase?.type === 'costPayment' ? (phase.costIndex ?? 0) : 0
  return index === 0 ? costInfo : costInfo?.alsoRequired?.[index - 1]
}

// ---------------------------------------------------------------------------
// Store method interface (decouples pure logic from Zustand)
// ---------------------------------------------------------------------------

export interface PipelineStoreMethods {
  startModalModeSelection: (state: ModalModeSelectionState) => void
  startXSelection: (state: XSelectionState) => void
  startBlightVariableSelection: (state: BlightVariableSelectionState) => void
  startPayXLifeSelection: (state: PayXLifeSelectionState) => void
  startConvokeSelection: (state: ConvokeSelectionState) => void
  startTapForGenericSelection: (state: TapForGenericSelectionState) => void
  startHarmonizeSelection: (state: HarmonizeSelectionState) => void
  startDelveSelection: (state: DelveSelectionState) => void
  startCounterDistribution: (state: CounterDistributionState) => void
  startManaSelection: (actionInfo: LegalActionInfo) => void
  startManaColorSelection: (state: ManaColorSelectionState) => void
  startTargeting: (state: TargetingState) => void
  startDamageDistribution: (state: DamageDistributionState) => void
}

// ---------------------------------------------------------------------------
// computePhases — determines the ordered phase list
// ---------------------------------------------------------------------------

export interface ComputePhasesOptions {
  /** When true, skip the manaSource phase (server will auto-tap). */
  autoTapEnabled?: boolean
}

/** Additional costs the player pays by picking objects (sacrifice, discard, tap, exile …). */
const SELECTION_COST_TYPES: readonly string[] = [
  'SacrificePermanent',
  'SacrificeSelf',
  'SacrificeForCostReduction',
  'SacrificeVariable',
  'TapPermanents',
  'TapForCostReduction',
  'TapVariable',
  'BouncePermanent',
  'DiscardCard',
  'ExileFromGraveyard',
  'ExileFromHand',
  'ExileFromStack',
  'CollectEvidence',
  'ExileForTotal',
  'ExileFromZone',
  'RevealCard',
  'Behold',
  'ChooseEntity',
  'Blight',
  'PutCounters',
  'Conspire',
  'Casualty',
  'Craft',
  'TapForTotalPower',
]

export function computePhases(actionInfo: LegalActionInfo, options?: ComputePhasesOptions): PipelinePhase[] {
  const phases: PipelinePhase[] = []

  // 0. Choose-N modal (Spree / "choose one or more"): the player picks the mode subset in a
  //    single panel. Usually this is the ONLY client phase — the additional cost depends on
  //    which modes are chosen, and per-mode targeting happens on the battlefield afterward, so
  //    the server drives targeting and mana payment once `chosenModes` is submitted. Return
  //    early so no manaSource/targeting phase runs against the (incomplete) base cost.
  //
  //    Exception: a "choose both if you blight" modal (Pyrrhic Strike) surfaces its blight path
  //    as a distinct cast variant whose `modalEnumeration` forces every mode. The engine only
  //    unlocks those extra modes once the submitted action carries `blightTargets` (and it reads
  //    the same field to apply the −1/−1 counters) — so we must collect the blight target via a
  //    `costPayment` phase here rather than dropping it. Without this, the action submits with
  //    no blight and the engine rejects it ("Too many modes chosen"). Per-mode targeting + mana
  //    still run server-side after submit.
  //
  //    Teamwork N (CR 702.194) takes the same exception for the same reason: "Choose one. If this
  //    spell was cast using teamwork, choose both instead" surfaces the teamwork cast as its own
  //    modal variant, and the second mode only unlocks once the submitted action carries the
  //    tapped creatures in `variableCostPermanents`.
  if (
    actionInfo.action.type === 'CastSpell' &&
    actionInfo.modalEnumeration &&
    actionInfo.modalEnumeration.chooseCount > 1
  ) {
    const modalPhases: PipelinePhase[] = [{ type: 'modalModes' }]
    //    Entwine paid by sacrifice (Betrayal of Flesh's "Entwine—Sacrifice three lands") and any
    //    other selection cost on the cast variant take the same exception: the engine rejects the
    //    action unless it carries the paid permanents.
    const modalCostType = actionInfo.additionalCostInfo?.costType
    if (modalCostType && SELECTION_COST_TYPES.includes(modalCostType)) {
      modalPhases.push({ type: 'costPayment' })
      actionInfo.additionalCostInfo?.alsoRequired?.forEach((_, i) => {
        modalPhases.push({ type: 'costPayment', costIndex: i + 1 })
      })
    }
    //    An {X} in the cost still has to be announced, and the early return above would drop the
    //    prompt entirely — Profane Command ({X}{B}{B}, "choose two") then cast at X = 0 with every
    //    chosen mode reading that 0, so the card silently did nothing. X comes *after* the modes,
    //    per CR 601.2b's announcement order (mode choice, then the value of each variable), and
    //    before the server-driven per-mode targeting that prices its "up to X targets" against it.
    if (actionInfo.hasXCost) {
      modalPhases.push({ type: 'xSelection' })
    }
    return modalPhases
  }

  // 1. Counter distribution
  //    - X cost with counter removal creatures (Remove X +1/+1 counters), OR
  //    - Fixed distributed cost (RemoveCountersFromYourCreatures, e.g. Dawnhand Dissident)
  const hasCounterCreatures =
    (actionInfo.additionalCostInfo?.counterRemovalCreatures?.length ?? 0) > 0
  const hasFixedCounterCost =
    (actionInfo.additionalCostInfo?.distributedCounterRemovalTotal ?? 0) > 0
  if (actionInfo.hasXCost && hasCounterCreatures) {
    phases.push({ type: 'counterDistribution' })
  } else if (hasFixedCounterCost && hasCounterCreatures) {
    phases.push({ type: 'counterDistribution' })
  } else if (actionInfo.hasXCost) {
    phases.push({ type: 'xSelection' })
  } else if (
    actionInfo.action.type === 'ActivateAbility' &&
    actionInfo.maxRepeatableActivations != null &&
    actionInfo.maxRepeatableActivations > 1
  ) {
    phases.push({ type: 'xSelection' })
  }

  // 1b. "You may pay any amount of mana" as an additional cost (Chorus of the Conclave). Announced
  //     with the other cast-time values (CR 601.2b) and before any mana is picked, since it raises
  //     the total cost. Skipped when there is nothing left over to pay with.
  if (
    actionInfo.action.type === 'CastSpell' &&
    (actionInfo.maxAdditionalManaForCounters ?? 0) > 0
  ) {
    phases.push({ type: 'additionalManaForCounters' })
  }

  // 2. Delve
  //    Push when there's any generic mana that delve could pay for — either
  //    printed generic (Murderous Cut's {4}{B}) or generic that appears once an X
  //    cost has been resolved by xSelection (Empty the Pits' {X}{X}{B}{B}{B}{B}
  //    becomes {6}{B}{B}{B}{B} for X=3). `maxDelve` is recomputed against the
  //    merged action's xValue in enterPhase('delve').
  if (
    actionInfo.action.type === 'CastSpell' &&
    actionInfo.hasDelve &&
    actionInfo.validDelveCards &&
    actionInfo.validDelveCards.length > 0
  ) {
    const manaCostStr = actionInfo.manaCostString ?? ''
    const genericMatch = manaCostStr.match(/\{(\d+)\}/)
    const printedGeneric = genericMatch ? parseInt(genericMatch[1]!, 10) : 0
    const hasXGeneric = !!actionInfo.hasXCost && (actionInfo.maxAffordableX ?? 0) > 0
    if (printedGeneric > 0 || hasXGeneric) {
      phases.push({ type: 'delve' })
    }
  }

  // 3. Convoke (spells with Convoke keyword, or activated abilities with hasConvoke like Heirloom Epic)
  if (
    (actionInfo.action.type === 'CastSpell' || actionInfo.action.type === 'ActivateAbility') &&
    actionInfo.hasConvoke &&
    actionInfo.validConvokeCreatures &&
    actionInfo.validConvokeCreatures.length > 0
  ) {
    phases.push({ type: 'convoke' })
  }

  // 3a. Tap-for-generic: improvise (CR 702.126) on a spell, or a waterbend cost on a spell or
  //     activated ability. Optional either way — the player may tap eligible permanents to help
  //     pay the generic cost, or confirm with none selected and pay it all with mana.
  if (
    (actionInfo.action.type === 'CastSpell' || actionInfo.action.type === 'ActivateAbility') &&
    actionInfo.hasTapForGeneric &&
    actionInfo.validTapForGenericPermanents &&
    actionInfo.validTapForGenericPermanents.length > 0
  ) {
    phases.push({ type: 'tapForGeneric' })
  }

  // 3b. Harmonize creature-tap (cast from graveyard via Harmonize). Optional: the player
  //     may tap one creature to reduce the generic cost by its power. Runs after xSelection
  //     so the displayed cost reflects the chosen X (which {X} the tap can reduce).
  if (
    actionInfo.action.type === 'CastSpell' &&
    actionInfo.hasHarmonize &&
    actionInfo.validHarmonizeCreatures &&
    actionInfo.validHarmonizeCreatures.length > 0
  ) {
    phases.push({ type: 'harmonize' })
  }

  // 3c. Emerge sacrifice (CR 702.119). The sacrificed creature's mana value reduces the emerge
  //     cost, so — like the harmonize creature-tap above — the pick has to happen before any
  //     manual mana-source selection, which prices what's left to pay. Pushed here instead of in
  //     the generic cost-payment step below, which runs after mana selection.
  const isEmergeCast =
    actionInfo.action.type === 'CastSpell' &&
    actionInfo.action.alternativeCostType === 'EMERGE' &&
    (actionInfo.additionalCostInfo?.validSacrificeTargets?.length ?? 0) > 0
  if (isEmergeCast) {
    phases.push({ type: 'costPayment' })
  }

  // 4. Mana source selection (skipped when auto-tap is enabled, except for delve/convoke
  //    spells where the player should always confirm land selection after alternative payment)
  //
  //    A `tapForGeneric` phase deliberately does NOT force it. Improvise is *grantable over a
  //    whole card type* — Ironheart, Clever Champion gives every noncreature spell you cast
  //    improvise — so treating it like delve/convoke would silently turn auto-tap off for the
  //    rest of the game, two confirmation clicks per spell, on a board the player didn't opt into
  //    per-card. The server applies the taps and then auto-solves the remainder (exactly what the
  //    harmonize note below describes), so the manaSource step buys nothing under auto-tap.
  const hasAlternativePaymentPhase = phases.some(
    (p) => p.type === 'delve' || p.type === 'convoke',
  )
  const hasPhyrexianMana = (actionInfo.manaCostString ?? '').includes('/P}')
  //    A spell priced per target ("costs {W}{U} more for each target beyond the first"; Hinata's
  //    "{1} less for each target") advertises only its cheapest target count, so picking sources
  //    before targeting would mis-tap and the server would reject the cast. Defer the manaSource
  //    step past targeting, exactly as an X cost puts `xSelection` before it. Under auto-tap
  //    neither phase runs and the server prices the submitted targets itself, so this only bites
  //    manual tappers.
  const manaAfterTargeting = actionInfo.manaCostByTargetCount != null
  const needsManaSource =
    ((actionInfo.availableManaSources?.length ?? 0) > 0 || hasPhyrexianMana) &&
    (hasAlternativePaymentPhase || hasPhyrexianMana || !options?.autoTapEnabled)
  if (needsManaSource && !manaAfterTargeting) {
    phases.push({ type: 'manaSource' })
  }

  // A cost priced off the spell's targets can't be paid before they're chosen — the engine
  // determines it at CR 601.2f, after targets are announced at 601.2c. `exileWeightPerTarget`
  // carries the per-target prices *and* is the signal to defer, exactly as `manaCostByTargetCount`
  // defers the manaSource step above. Urgent Necropsy: "collect evidence X, where X is the total
  // mana value of the permanents this spell targets."
  const costAfterTargeting =
    Object.keys(actionInfo.additionalCostInfo?.exileWeightPerTarget ?? {}).length > 0

  // 5. Cost payment (sacrifice/discard/tap/bounce/exile) — emerge already pushed its own above.
  if (actionInfo.additionalCostInfo?.costType && !isEmergeCast && !costAfterTargeting) {
    const costType = actionInfo.additionalCostInfo.costType

    if (SELECTION_COST_TYPES.includes(costType)) {
      // SacrificeSelf with exact count is auto-selected (no UI needed)
      const isAutoSelectable =
        costType === 'SacrificeSelf' &&
        (actionInfo.additionalCostInfo.validSacrificeTargets?.length ?? 0) ===
          (actionInfo.additionalCostInfo.sacrificeCount ?? 1)

      if (!isAutoSelectable) {
        phases.push({ type: 'costPayment' })
      }
      // Every further selection cost the cast demands gets its own picker, in order (CR 601.2h).
      actionInfo.additionalCostInfo.alsoRequired?.forEach((_, i) => {
        phases.push({ type: 'costPayment', costIndex: i + 1 })
      })
    } else if (costType === 'BlightVariable') {
      phases.push({ type: 'blightVariable' })
    } else if (costType === 'PayXLife') {
      phases.push({ type: 'payXLife' })
    }
  }

  // 6. Targeting
  if (actionInfo.requiresTargets && actionInfo.validTargets && actionInfo.validTargets.length > 0) {
    phases.push({ type: 'targeting' })
  }

  // 6a. The deferred cost-payment step for a target-priced cost (see phase 5): the targets are
  //     chosen now, so the threshold the picker gates on is the real one.
  if (costAfterTargeting) {
    phases.push({ type: 'costPayment' })
  }

  // 6b. The deferred manaSource step for a per-target-taxed spell (see phase 4): now that the
  //     targets are chosen, the price the player taps for is the real one.
  if (needsManaSource && manaAfterTargeting) {
    phases.push({ type: 'manaSource' })
  }

  // 7. Mana color choice (abilities only, after cost)
  if (actionInfo.requiresManaColorChoice) {
    phases.push({ type: 'manaColorChoice' })
  }

  // Note: damageDistribution is added dynamically by advancePipeline
  // when targeting completes with >1 targets and requiresDamageDistribution

  return phases
}

// ---------------------------------------------------------------------------
// mergeResult — applies a phase result to the accumulated action
// ---------------------------------------------------------------------------

/**
 * The count a `countIsX` cost picker owes — the X the xSelection phase put on the cast — or null
 * when the cost's count isn't X or no X was announced.
 */
function announcedCostX(costInfo: { readonly countIsX?: boolean }, action: GameAction): number | null {
  return costInfo.countIsX && action.type === 'CastSpell' && typeof action.xValue === 'number'
    ? action.xValue
    : null
}

/** "Sacrifice X creatures" → "Sacrifice 2 creatures" / "Sacrifice 1 creature". */
function describeCostX(description: string, x: number): string {
  return x === 1 ? description.replace(/\bX (\w+?)s\b/, '1 $1') : description.replace(/\bX\b/, String(x))
}

/**
 * "Sacrifice X creatures" / "discard X cards" announced at X = 0 owes nothing, so its picker would
 * only ask the player to confirm an empty selection: drop it from the phases left after the X pick.
 */
export function dropXCountPickerAtZero(
  phases: PipelinePhase[],
  actionInfo: LegalActionInfo,
  xValue: number,
): PipelinePhase[] {
  if (xValue !== 0 || !actionInfo.additionalCostInfo?.countIsX) return phases
  return phases.filter((p) => !(p.type === 'costPayment' && (p.costIndex ?? 0) === 0))
}

/**
 * The `additionalCostPayment` list a cast's cost picker of [costType] fills. Every picker of the cast
 * that fills the same list appends to it (see `mergeResult`), and a later one doesn't offer what an
 * earlier one took.
 */
type CastCostListField =
  | 'tappedPermanents'
  | 'discardedCards'
  | 'bouncedPermanents'
  | 'exiledCards'
  | 'revealedCards'
  | 'beheldCards'
  | 'blightTargets'
  | 'counterPlacementTargets'
  | 'sacrificedPermanents'

export function castCostPaymentField(costType: string): CastCostListField {
  switch (costType) {
    case 'TapPermanents':
    case 'TapForCostReduction':
      return 'tappedPermanents'
    case 'DiscardCard':
      return 'discardedCards'
    case 'BouncePermanent':
      return 'bouncedPermanents'
    case 'ExileFromGraveyard':
    case 'ExileFromHand':
    case 'ExileFromStack':
    case 'CollectEvidence':
    case 'ExileForTotal':
      return 'exiledCards'
    case 'RevealCard':
      return 'revealedCards'
    case 'Behold':
    case 'ChooseEntity':
      return 'beheldCards'
    case 'Blight':
    case 'BlightVariable':
      return 'blightTargets'
    case 'PutCounters':
      return 'counterPlacementTargets'
    default:
      return 'sacrificedPermanents'
  }
}

export function mergeResult(
  action: GameAction,
  actionInfo: LegalActionInfo,
  result: PhaseResult,
  gameState: ClientGameState,
): GameAction {
  switch (result.type) {
    case 'modalModes': {
      if (action.type === 'CastSpell') {
        // Targets are deferred to the engine's per-mode target pause, so submit modes only.
        return { ...action, chosenModes: [...result.chosenModes] }
      }
      return action
    }

    case 'counterDistribution': {
      if (action.type === 'ActivateAbility') {
        // Typed entries, so the engine knows which counter type came off each permanent —
        // "Remove three counters from among creatures you control" (Lieutenant Commander Data)
        // takes any mix. Only a "remove X counters" cost announces X by the total removed.
        return {
          ...action,
          ...(actionInfo.hasXCost && !actionInfo.additionalCostInfo?.distributedCounterRemovalTotal
            ? { xValue: result.xValue }
            : {}),
          costPayment: {
            ...action.costPayment,
            distributedCounterRemovals: [...result.distributedCounterRemovals],
          },
        }
      }
      if (action.type === 'CastSpell') {
        // Fixed distributed counter cost (Dawnhand Dissident's linked-exile cost) —
        // send the typed payload so the engine knows exactly which counter type
        // came off each creature. A "remove X counters" cost (Light Up the Night's
        // flashback) has no fixed total: the counters removed announce X.
        return {
          ...action,
          ...(actionInfo.hasXCost && !actionInfo.additionalCostInfo?.distributedCounterRemovalTotal
            ? { xValue: result.xValue }
            : {}),
          additionalCostPayment: {
            ...action.additionalCostPayment,
            distributedCounterRemovals: [...result.distributedCounterRemovals],
          },
        }
      }
      return action
    }

    case 'additionalManaForCounters': {
      if (action.type === 'CastSpell' && result.amount > 0) {
        return { ...action, additionalManaForCounters: result.amount }
      }
      return action
    }

    case 'xSelection': {
      if (result.isRepeatCount && action.type === 'ActivateAbility') {
        return { ...action, repeatCount: result.xValue }
      }
      if (
        action.type === 'CastSpell' ||
        action.type === 'ActivateAbility' ||
        action.type === 'TurnFaceUp' ||
        action.type === 'CycleCard' ||
        action.type === 'SuspendCardFromHand'
      ) {
        return { ...action, xValue: result.xValue }
      }
      return action
    }

    case 'delve': {
      if (action.type === 'CastSpell') {
        return {
          ...action,
          alternativePayment: {
            delvedCards: result.delvedCards,
            convokedCreatures: action.alternativePayment?.convokedCreatures ?? {},
          },
        }
      }
      return action
    }

    case 'convoke': {
      if (action.type === 'CastSpell' || action.type === 'ActivateAbility') {
        return {
          ...action,
          alternativePayment: {
            delvedCards: action.alternativePayment?.delvedCards ?? [],
            convokedCreatures: result.convokedCreatures,
          },
        }
      }
      return action
    }

    case 'tapForGeneric': {
      if (action.type === 'CastSpell' || action.type === 'ActivateAbility') {
        return {
          ...action,
          alternativePayment: {
            delvedCards: action.alternativePayment?.delvedCards ?? [],
            convokedCreatures: action.alternativePayment?.convokedCreatures ?? {},
            tapForGenericPermanents: result.tapForGenericPermanents,
          },
        }
      }
      return action
    }

    case 'harmonize': {
      if (action.type === 'CastSpell') {
        return {
          ...action,
          alternativePayment: {
            delvedCards: action.alternativePayment?.delvedCards ?? [],
            convokedCreatures: action.alternativePayment?.convokedCreatures ?? {},
            harmonizeCreature: result.harmonizeCreature,
          },
        }
      }
      return action
    }

    case 'manaSource': {
      if (
        action.type === 'CastSpell' ||
        action.type === 'ActivateAbility' ||
        action.type === 'CycleCard' ||
        action.type === 'TypecycleCard' ||
        action.type === 'SuspendCardFromHand' ||
        action.type === 'TurnFaceUp'
      ) {
        return {
          ...action,
          paymentStrategy: {
            type: 'Explicit' as const,
            manaAbilitiesToActivate: result.selectedSources,
            phyrexianLifePayments: result.phyrexianLifePayments ?? [],
          },
        }
      }
      return action
    }

    case 'blightVariable': {
      if (action.type === 'CastSpell') {
        return {
          ...action,
          additionalCostPayment: {
            ...action.additionalCostPayment,
            blightAmount: result.blightAmount,
          },
        }
      }
      return action
    }

    case 'payXLife': {
      if (action.type === 'CastSpell') {
        return {
          ...action,
          additionalCostPayment: {
            ...action.additionalCostPayment,
            payXLifeAmount: result.payXLifeAmount,
          },
        }
      }
      return action
    }

    case 'costPayment': {
      const { costType, selectedTargets } = result
      if (action.type === 'CastSpell') {
        // Conspire populates a dedicated field on CastSpell, not additionalCostPayment.
        if (costType === 'Conspire') {
          return { ...action, conspiredCreatures: selectedTargets }
        }
        // Teamwork (CR 702.194a), "sacrifice any number of Spirits" (Devouring Greed) and "tap any
        // number of untapped creatures you control" (Burn at the Stake) pay through the shared
        // variable-count permanent channel.
        if (
          costType === 'TapForTotalPower' ||
          costType === 'SacrificeVariable' ||
          costType === 'TapVariable'
        ) {
          return {
            ...action,
            additionalCostPayment: {
              ...action.additionalCostPayment,
              variableCostPermanents: selectedTargets,
            },
          }
        }
        // Casualty sacrifices a single chosen creature into its own dedicated field.
        if (costType === 'Casualty') {
          const casualtyCreature = selectedTargets[0]
          return casualtyCreature ? { ...action, casualtyCreature } : action
        }
        // Two pickers of one cast can fill the same list — escape's "exile three other cards"
        // beside a printed "exile two cards from your graveyard" — so each appends its picks; the
        // engine splits the list among the costs. Spread the existing additionalCostPayment so
        // prior phases' fields (e.g. `blightAmount` from a preceding BlightVariable phase) survive.
        const field = castCostPaymentField(costType)
        const additionalCostPayment = {
          ...action.additionalCostPayment,
          [field]: [...(action.additionalCostPayment?.[field] ?? []), ...selectedTargets],
        }
        return { ...action, additionalCostPayment }
      }
      if (action.type === 'ActivateAbility') {
        // Station-style multi-select shortcut: when the tap cost is batch-activatable, the number
        // of creatures chosen becomes repeatCount — one activation per creature goes on the stack,
        // each tapping its own creature (the engine slices `tappedPermanents` per activation).
        if (
          costType === 'TapPermanents' &&
          (actionInfo.additionalCostInfo?.tapBatchMaxActivations ?? 1) > 1
        ) {
          return {
            ...action,
            costPayment: { tappedPermanents: selectedTargets },
            repeatCount: selectedTargets.length,
          }
        }
        const costPayment =
          costType === 'TapPermanents'
            ? { tappedPermanents: selectedTargets }
            : costType === 'DiscardCard'
              ? { discardedCards: selectedTargets }
              : costType === 'BouncePermanent'
                ? { bouncedPermanents: selectedTargets }
                : costType === 'ExileFromGraveyard' || costType === 'ExileFromHand' ||
                    costType === 'ExileFromStack' ||
                    costType === 'Craft' ||
                    costType === 'CollectEvidence' || costType === 'ExileForTotal'
                  ? { exiledCards: selectedTargets }
                  : costType === 'Blight'
                    ? { blightTargets: selectedTargets }
                    : { sacrificedPermanents: selectedTargets }
        return { ...action, costPayment }
      }
      if (action.type === 'CycleCard') {
        return { ...action, costPayment: { sacrificedPermanents: selectedTargets } }
      }
      if (action.type === 'TurnFaceUp') {
        return { ...action, costTargetIds: selectedTargets }
      }
      if (action.type === 'IgnoreStaticEffect') {
        return costType === 'ExileFromGraveyard'
          ? { ...action, exiledCards: selectedTargets }
          : { ...action, sacrificeId: selectedTargets[0] ?? null }
      }
      return action
    }

    case 'targeting': {
      const targets = result.selectedTargets.map((targetId) => {
        const isPlayer = gameState.players.some((p) => p.playerId === targetId)
        if (isPlayer) {
          return { type: 'Player' as const, playerId: targetId }
        }
        const card = gameState.cards[targetId]
        const zoneType = card?.zone?.zoneType
        if (card && zoneType === 'Stack') {
          return { type: 'Spell' as const, spellEntityId: targetId }
        }
        // Card target in a non-battlefield zone — carry its actual zone so the server matches it
        // to the right clause (a cross-zone union like Sorceress's Schemes spans graveyard ∪ exile).
        if (card && zoneType && CARD_TARGET_ZONES.has(zoneType)) {
          return {
            type: 'Card' as const,
            cardId: targetId,
            ownerId: card.zone!.ownerId,
            zone: zoneType,
          }
        }
        return { type: 'Permanent' as const, entityId: targetId }
      })
      if (action.type === 'CastSpell' || action.type === 'ActivateAbility') {
        return result.targetGroupCounts
          ? { ...action, targets, targetGroupCounts: result.targetGroupCounts }
          : { ...action, targets }
      }
      return action
    }

    case 'manaColorChoice': {
      if (action.type === 'ActivateAbility') {
        return { ...action, manaColorChoice: result.color }
      }
      return action
    }

    case 'damageDistribution': {
      if (action.type === 'CastSpell' || action.type === 'ActivateAbility') {
        return { ...action, damageDistribution: result.distribution }
      }
      return action
    }
  }
}

// ---------------------------------------------------------------------------
// enterPhase — calls the appropriate start* method with computed parameters
// ---------------------------------------------------------------------------

export function enterPhase(
  phase: PipelinePhase,
  actionInfo: LegalActionInfo,
  action: GameAction,
  store: PipelineStoreMethods,
  gameState?: ClientGameState,
): void {
  switch (phase.type) {
    case 'modalModes': {
      store.startModalModeSelection({
        actionInfo,
        cardName: actionInfo.description.replace('Cast ', ''),
        baseManaCost: actionInfo.manaCostString ?? '',
        enumeration: actionInfo.modalEnumeration!,
      })
      break
    }

    case 'counterDistribution': {
      const counterCreatures = actionInfo.additionalCostInfo!.counterRemovalCreatures!
      // Seed a zero allocation per (creature, counterType). When a creature
      // exposes multiple types via `availableCountersByType`, each type gets its
      // own slot; older payloads (pre-engine-fix) without the map fall back to
      // a single-type `+1/+1` slot keyed by total.
      const distribution: Record<string, Record<string, number>> = {}
      for (const creature of counterCreatures) {
        const byType = creature.availableCountersByType
        if (byType && Object.keys(byType).length > 0) {
          const inner: Record<string, number> = {}
          for (const counterType of Object.keys(byType)) inner[counterType] = 0
          distribution[creature.entityId] = inner
        } else {
          distribution[creature.entityId] = { '+1/+1': 0 }
        }
      }
      const fixedTotal = actionInfo.additionalCostInfo?.distributedCounterRemovalTotal
      // A counter-removal cost names itself ("Remove X loyalty counters from among planeswalkers
      // you control"). Other payloads only carry counterRemovalCreatures alongside a different
      // cost (an ability's "Sacrifice …"), so they keep the panel's default label.
      const costDescription = actionInfo.additionalCostInfo?.costType === 'RemoveCounters'
        ? actionInfo.additionalCostInfo.description
        : undefined
      store.startCounterDistribution({
        actionInfo,
        cardName: actionInfo.description,
        xValue: 0,
        creatures: counterCreatures,
        distribution,
        ...(costDescription ? { description: costDescription } : {}),
        ...(fixedTotal && fixedTotal > 0 ? { requiredTotal: fixedTotal } : {}),
      })
      break
    }

    case 'additionalManaForCounters': {
      store.startXSelection({
        actionInfo,
        cardName: actionInfo.description.replace(/^Cast /, ''),
        minX: 0,
        maxX: actionInfo.maxAdditionalManaForCounters ?? 0,
        selectedX: 0,
        isAdditionalManaForCounters: true,
      })
      break
    }

    case 'xSelection': {
      const isRepeatCount =
        actionInfo.action.type === 'ActivateAbility' &&
        !!actionInfo.maxRepeatableActivations &&
        actionInfo.maxRepeatableActivations > 1

      if (isRepeatCount) {
        store.startXSelection({
          actionInfo,
          cardName: actionInfo.description,
          minX: 1,
          maxX: actionInfo.maxRepeatableActivations!,
          selectedX: 1,
          isRepeatCount: true,
        })
      } else {
        store.startXSelection({
          actionInfo,
          cardName:
            action.type === 'CastSpell'
              ? actionInfo.description.replace('Cast ', '')
              : actionInfo.description,
          minX: actionInfo.minX ?? 0,
          maxX: actionInfo.maxAffordableX ?? 0,
          // Never propose a life payment the player didn't ask for: the maximum may be all they have.
          selectedX: actionInfo.xAlsoPaidInLife ? (actionInfo.minX ?? 0) : (actionInfo.maxAffordableX ?? 0),
        })
      }
      break
    }

    case 'delve': {
      const manaCostStr = actionInfo.manaCostString ?? ''
      const genericMatch = manaCostStr.match(/\{(\d+)\}/)
      const printedGeneric = genericMatch ? parseInt(genericMatch[1]!, 10) : 0
      // X mana resolves to xValue per {X} of generic, which delve can pay for like
      // any other generic. xValue is set by the preceding xSelection phase.
      const xCount = (manaCostStr.match(/\{X\}/g) ?? []).length
      const xValue = action.type === 'CastSpell' ? action.xValue ?? 0 : 0
      const genericAmount = printedGeneric + xCount * xValue
      const maxDelve = Math.min(genericAmount, actionInfo.validDelveCards!.length)
      store.startDelveSelection({
        actionInfo,
        cardName: actionInfo.description.replace('Cast ', ''),
        manaCost: manaCostStr,
        selectedCards: [],
        validCards: actionInfo.validDelveCards!,
        maxDelve,
        minDelveNeeded: actionInfo.minDelveNeeded ?? 0,
      })
      break
    }

    case 'convoke': {
      // xSelection runs first, so the chosen X is materialized as generic here: each creature
      // tapped for {1} pays down X as well as the printed generic (CR 601.2f / 702.51a).
      const manaCost = materializeX(
        parseManaCost(actionInfo.manaCostString ?? ''),
        action.type === 'CastSpell' ? action.xValue : undefined,
      ).map((s) => `{${s}}`).join('')
      store.startConvokeSelection({
        actionInfo,
        cardName: actionInfo.description.replace('Cast ', ''),
        manaCost,
        selectedCreatures: [],
        validCreatures: actionInfo.validConvokeCreatures!,
      })
      break
    }

    case 'tapForGeneric': {
      // Fold {X} -> the chosen X so the HUD shows the real generic the taps reduce. xValue is
      // set by the preceding xSelection phase (0 if none). "waterbend {X}" spells carry an {X}.
      const xValue = action.type === 'CastSpell' ? action.xValue ?? 0 : 0
      const manaCost = (actionInfo.manaCostString ?? '').replace(/\{X\}/g, `{${xValue}}`)
      const genericIn = (cost: string): number => {
        let total = 0
        const genericRe = /\{(\d+)\}/g
        let gm: RegExpExecArray | null
        while ((gm = genericRe.exec(cost)) !== null) total += parseInt(gm[1]!, 10)
        return total
      }
      // Tap cap: an explicit spell-level waterbend {N}; else the chosen X for "waterbend {X}";
      // else the generic mana in the cost. Improvise bounds the taps at the generic in the
      // spell's TOTAL cost (CR 702.126a), which includes the chosen X — the server credits taps
      // past the printed generic against the X mana.
      const isImprovise = actionInfo.tapForGenericLabel === TAP_FOR_GENERIC_LABEL_IMPROVISE
      const maxTaps = actionInfo.tapForGenericAmount ??
        (isImprovise
          ? genericIn(manaCost)
          : actionInfo.hasXCost
            ? xValue
            : genericIn(manaCost))
      store.startTapForGenericSelection({
        actionInfo,
        // Strip the leading verb and the trailing " (waterbend {N})" disambiguator the enumerator
        // appends to the optional paid action's description — the HUD already says the verb and
        // shows the cost as mana pips, so the suffix would double the text and render {N} as
        // literal characters.
        cardName: actionInfo.description
          .replace('Cast ', '')
          .replace('Activate ', '')
          .replace(/\s*\(waterbend \{[^}]*\}\)\s*$/i, ''),
        manaCost,
        selectedPermanents: [],
        validPermanents: actionInfo.validTapForGenericPermanents!,
        maxTaps,
        label: actionInfo.tapForGenericLabel ?? TAP_FOR_GENERIC_LABEL_WATERBEND,
      })
      break
    }

    case 'harmonize': {
      // Expand {X} in the harmonize cost to the chosen X so the HUD shows the real generic
      // the tap will reduce. xValue is set by the preceding xSelection phase (0 if none).
      const xValue = action.type === 'CastSpell' ? action.xValue ?? 0 : 0
      const manaCost = (actionInfo.manaCostString ?? '').replace(/\{X\}/g, `{${xValue}}`)
      store.startHarmonizeSelection({
        actionInfo,
        cardName: actionInfo.description.replace('Cast ', '').replace(' (Harmonize)', ''),
        manaCost,
        selectedCreature: null,
        validCreatures: actionInfo.validHarmonizeCreatures!,
      })
      break
    }

    case 'manaSource': {
      // Pass the accumulated action (may include xValue, delve, etc.)
      const modifiedActionInfo = { ...actionInfo, action }
      store.startManaSelection(modifiedActionInfo)
      break
    }

    // Escalate (CR 702.120a) with a non-mana cost: pay it once per mode chosen beyond the first.
    // The enumeration advertises one extra mode's cost, so the counts scale by the modes picked in
    // the preceding modalModes phase; the server capped chooseCount at what the caster can pay, so
    // the candidate pool always covers them.
    case 'escalateCost': {
      const costInfo = actionInfo.modalEnumeration?.additionalCostPerExtraMode
      const extraModes =
        action.type === 'CastSpell' ? Math.max(0, (action.chosenModes?.length ?? 0) - 1) : 0
      if (!costInfo || extraModes === 0) return

      const scaled = (perMode: number | undefined) => (perMode ?? 1) * extraModes
      const flags: Partial<TargetingState> = { targetDescription: costInfo.description }
      let validTargets: EntityId[]
      let count: number

      switch (costInfo.costType) {
        case 'DiscardCard':
          validTargets = [...costInfo.validDiscardTargets!]
          count = scaled(costInfo.discardCount)
          flags.isSacrificeSelection = true
          flags.isDiscardSelection = true
          break
        case 'TapPermanents':
          validTargets = [...costInfo.validTapTargets!]
          count = scaled(costInfo.tapCount)
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          flags.targetDescription = costInfo.description
          break
        case 'SacrificePermanent':
          validTargets = [...costInfo.validSacrificeTargets!]
          count = scaled(costInfo.sacrificeCount)
          flags.isSacrificeSelection = true
          break
        case 'BouncePermanent':
          validTargets = [...costInfo.validBounceTargets!]
          count = scaled(costInfo.bounceCount)
          flags.isSacrificeSelection = true
          flags.isBounceSelection = true
          break
        case 'ExileFromGraveyard':
          validTargets = [...costInfo.validExileTargets!]
          count = scaled(costInfo.exileMinCount)
          flags.isSacrificeSelection = true
          flags.targetZone = 'Graveyard'
          break
        default:
          return
      }

      store.startTargeting({
        action,
        validTargets,
        selectedTargets: [],
        minTargets: count,
        maxTargets: count,
        ...flags,
      })
      break
    }

    case 'costPayment': {
      const costInfo = costInfoForPhase(actionInfo, phase)!
      const costType = costInfo.costType!

      let validTargets: EntityId[]
      let minTargets: number
      let maxTargets: number
      const flags: Partial<TargetingState> = {}

      switch (costType) {
        case 'SacrificePermanent':
        case 'SacrificeSelf':
          validTargets = [...(costInfo.validSacrificeTargets ?? [])]
          minTargets = costInfo.sacrificeCount ?? 1
          maxTargets = costInfo.sacrificeCount ?? 1
          flags.isSacrificeSelection = true
          // The cost knows what it wants ("sacrifice an artifact"); without forwarding it the
          // overlay falls back to hardcoded "creature" wording and misdescribes every
          // non-creature sacrifice cost (Castle Doom's artifact, a land, an enchantment).
          flags.targetDescription = costInfo.description
          // Emerge (CR 702.119) is the one sacrifice cost where the choice changes the mana owed.
          // Forward the server's per-candidate costs so the overlay can price each pick. Every other
          // sacrifice cost arrives with an empty map, which must not switch the emerge pricing on.
          if (costInfo.costAfterSacrifice && Object.keys(costInfo.costAfterSacrifice).length > 0) {
            flags.costAfterSacrifice = costInfo.costAfterSacrifice
            if (actionInfo.manaCostString) flags.costBeforeSacrifice = actionInfo.manaCostString
          }
          break
        case 'SacrificeForCostReduction':
          validTargets = [...(costInfo.validSacrificeTargets ?? [])]
          minTargets = 0
          maxTargets = validTargets.length
          flags.isSacrificeSelection = true
          flags.targetDescription = costInfo.description
          break
        // "You may tap any number of untapped creatures you control; this spell costs {1} less for
        // each" (Explosive Singularity) — any number, none included.
        case 'TapForCostReduction':
          validTargets = [...(costInfo.validTapTargets ?? [])]
          minTargets = 0
          maxTargets = validTargets.length
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          flags.targetDescription = costInfo.description
          break
        // "Tap any number of untapped creatures you control" (Burn at the Stake): from the floor
        // (usually none) up to every candidate.
        case 'TapVariable':
          validTargets = [...(costInfo.validTapTargets ?? [])]
          minTargets = costInfo.tapCount ?? 0
          maxTargets = validTargets.length
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          flags.targetDescription = costInfo.description
          break
        case 'SacrificeVariable': {
          validTargets = [...(costInfo.validSacrificeTargets ?? [])]
          // "Sacrifice X creatures": exactly the X the xSelection phase put on the action.
          const xCount = announcedCostX(costInfo, action)
          minTargets = xCount ?? costInfo.sacrificeCount ?? 0
          maxTargets = xCount ?? validTargets.length
          flags.isSacrificeSelection = true
          flags.targetDescription = xCount == null ? costInfo.description : describeCostX(costInfo.description, xCount)
          break
        }
        case 'TapPermanents': {
          validTargets = [...(costInfo.validTapTargets ?? [])]
          // Station-style multi-select shortcut (CR 702.184a): each chosen creature becomes its
          // own activation on the stack (one tap each). Let the player pick 1..N distinct
          // creatures; mergeResult sets repeatCount to the number chosen. tapBatchMaxActivations
          // is the server-validated cap (the count of legal tap targets). Picking one is the
          // unchanged single-station behaviour, so this is strictly additive.
          const batchMax = costInfo.tapBatchMaxActivations ?? 1
          if (batchMax > 1) {
            minTargets = 1
            maxTargets = Math.min(batchMax, validTargets.length)
          } else {
            // `tapCount = 0` from the server is the TapXPermanents sentinel for "variable,
            // equals the chosen X". The xSelection pipeline phase already ran and put the
            // chosen value on action.xValue; use it as the required tap count so the prompt
            // reads "Select 3/3" instead of "Select 0/0".
            const xTapCount =
              actionInfo.hasXCost &&
              (action.type === 'ActivateAbility' || action.type === 'CastSpell') &&
              typeof action.xValue === 'number'
                ? action.xValue
                : null
            const requiredTaps = xTapCount ?? costInfo.tapCount ?? 1
            minTargets = requiredTaps
            maxTargets = requiredTaps
          }
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          // Shown verbatim as the prompt: it is what tells "Untap two tapped creatures you
          // control" (Halo Fountain) apart from an ordinary tap cost.
          flags.targetDescription = costInfo.description
          break
        }
        // Casualty N / X (CR 702.153a): casualty is its own legal action — declining it is the plain
        // cast — so exactly one creature with power N (or the announced X) or greater is picked here.
        case 'Casualty': {
          const chosenX = action.type === 'CastSpell' ? action.xValue : undefined
          const candidates = costInfo.validSacrificeTargets ?? []
          validTargets =
            costInfo.sacrificeMinPowerIsX && typeof chosenX === 'number' && gameState != null
              ? candidates.filter((id) => (gameState.cards[id]?.power ?? -1) >= chosenX)
              : [...candidates]
          minTargets = 1
          maxTargets = 1
          flags.isSacrificeSelection = true
          // Name the announced X in the prompt: "power 2 or greater", not "power X or greater".
          flags.targetDescription =
            costInfo.sacrificeMinPowerIsX && typeof chosenX === 'number'
              ? costInfo.description.replace('power X', `power ${chosenX}`)
              : costInfo.description
          break
        }
        case 'Conspire':
          validTargets = [...(costInfo.validTapTargets ?? [])]
          minTargets = costInfo.tapCount ?? 2
          maxTargets = costInfo.tapCount ?? 2
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          flags.targetDescription = costInfo.description
          break
        // Teamwork N (CR 702.194a) — "tap any number of creatures you control with total power N
        // or more". The count is free, so the confirm gate is the power total, not minTargets.
        case 'TapForTotalPower': {
          const creatures = costInfo.tapForPowerCreatures ?? []
          validTargets = creatures.map((c) => c.entityId)
          minTargets = 0
          maxTargets = validTargets.length
          flags.isSacrificeSelection = true
          flags.isTapPermanentSelection = true
          flags.targetDescription = costInfo.description
          flags.requiredTotalPower = costInfo.tapForPowerRequired ?? 0
          const powerByEntityId: Record<EntityId, number> = {}
          for (const c of creatures) powerByEntityId[c.entityId] = c.power
          flags.powerByEntityId = powerByEntityId
          break
        }
        case 'BouncePermanent':
          validTargets = [...(costInfo.validBounceTargets ?? [])]
          minTargets = announcedCostX(costInfo, action) ?? costInfo.bounceCount ?? 1
          maxTargets = minTargets
          // isSacrificeSelection drives the on-battlefield "click a permanent you control"
          // selection behavior; isBounceSelection + targetDescription give the correct
          // "return to hand" wording (Sneak, CR 702.190 — it's a return, not a sacrifice).
          flags.isSacrificeSelection = true
          flags.isBounceSelection = true
          flags.targetDescription = costInfo.countIsX ? describeCostX(costInfo.description, minTargets) : costInfo.description
          break
        case 'DiscardCard': {
          validTargets = [...(costInfo.validDiscardTargets ?? [])]
          // "Discard X cards": exactly the X the xSelection phase put on the action.
          const xCount = announcedCostX(costInfo, action)
          minTargets = xCount ?? costInfo.discardCount ?? 1
          // A variable discard sends its own upper bound; a fixed one doesn't.
          maxTargets = xCount ?? costInfo.discardMaxCount ?? costInfo.discardCount ?? 1
          flags.isSacrificeSelection = true
          flags.isDiscardSelection = true
          // An exact X reads "Select cards to discard (0/2)"; only a range names the cost.
          if (xCount == null && costInfo.discardMaxCount != null) flags.targetDescription = costInfo.description
          // Same-name discard: once a card is picked, only cards of its name stay selectable.
          if (costInfo.discardSelectionGroups) {
            flags.selectionGroups = costInfo.discardSelectionGroups
            flags.targetDescription = costInfo.description
          }
          break
        }
        case 'ExileFromGraveyard': {
          validTargets = [...(costInfo.validExileTargets ?? [])]
          minTargets = announcedCostX(costInfo, action) ?? costInfo.exileMinCount ?? 1
          maxTargets = announcedCostX(costInfo, action) ?? costInfo.exileMaxCount ?? costInfo.validExileTargets?.length ?? 1
          flags.isSacrificeSelection = true
          flags.targetZone = 'Graveyard'
          flags.targetDescription = costInfo.description
          // A special action's description can be the entire instruction, including the cost.
          const sourceId = 'sourceId' in action ? action.sourceId : 'cardId' in action ? action.cardId : undefined
          const source = sourceId && gameState?.cards[sourceId]
          if (source) flags.sourceCardName = castOfferFace(source, [actionInfo]).name
          break
        }
        // "Exile an instant or sorcery spell you control" (Nivmagus Elemental): the spells are
        // clicked where they sit, on the stack, so no zone picker is named.
        case 'ExileFromStack':
          validTargets = [...(costInfo.validExileTargets ?? [])]
          minTargets = costInfo.exileMinCount ?? 1
          maxTargets = costInfo.exileMaxCount ?? costInfo.validExileTargets?.length ?? 1
          flags.isSacrificeSelection = true
          flags.targetDescription = costInfo.description
          break
        case 'ExileFromHand':
          validTargets = [...(costInfo.validExileTargets ?? [])]
          minTargets = costInfo.exileMinCount ?? 1
          maxTargets = costInfo.exileMaxCount ?? costInfo.validExileTargets?.length ?? 1
          flags.isSacrificeSelection = true
          flags.targetZone = 'Hand'
          flags.targetDescription = costInfo.description
          break
        // The sum-gated graveyard exiles: collect evidence N (CR 701.59a) and "exile any number of
        // <filter> cards from your graveyard with N or more <measure>" (Baron Helmut Zemo). Any
        // number of cards, gated on a summed measure rather than a count — so the count bounds are
        // simply 1..whole graveyard and `minTotalWeight` carries the real constraint. Both read the
        // server's per-card weights: the client computes no measure of its own, which is what lets
        // one branch serve both costs.
        case 'CollectEvidence':
        case 'ExileForTotal': {
          validTargets = [...(costInfo.validExileTargets ?? [])]
          maxTargets = costInfo.validExileTargets?.length ?? 1
          flags.isSacrificeSelection = true
          flags.targetZone = 'Graveyard'
          flags.targetDescription = costInfo.description
          if (costInfo.exileMinTotalWeight != null) {
            // A target-priced threshold (Urgent Necropsy) reaches its real value only here, once
            // `computePhases` has run this step behind targeting: the server's floor plus the
            // per-target price of everything the caster actually chose (CR 601.2c → 601.2f). The
            // weights are still the server's — the client only adds up the ones it picked.
            const perTarget = costInfo.exileWeightPerTarget
            const chosenTargets =
              perTarget && (action.type === 'CastSpell' || action.type === 'ActivateAbility')
                ? (action.targets ?? [])
                : []
            const targetTotal = chosenTargets.reduce(
              (sum, t) => sum + (perTarget![targetEntityId(t)] ?? 0),
              0,
            )
            flags.minTotalWeight = costInfo.exileMinTotalWeight + targetTotal
            flags.cardWeights = { ...(costInfo.exileCardWeights ?? {}) }
            if (costInfo.exileWeightUnit != null) flags.weightUnit = costInfo.exileWeightUnit
            if (costInfo.exileCardTypes != null && Object.keys(costInfo.exileCardTypes).length > 0) {
              flags.cardTypes = { ...costInfo.exileCardTypes }
            }
          }
          // The count floor follows the sum gate rather than leading it: any threshold above 0
          // needs at least one card, but collecting evidence 0 — Urgent Necropsy cast with no
          // targets — is paid by exiling nothing, and a floor of 1 would make Confirm unreachable.
          minTargets = (flags.minTotalWeight ?? 0) > 0 ? 1 : 0
          break
        }
        case 'ExileFromZone':
          validTargets = [...(costInfo.validExileTargets ?? [])]
          minTargets = costInfo.exileMaxCount ?? 1
          maxTargets = costInfo.exileMaxCount ?? 1
          flags.isSacrificeSelection = true
          break
        case 'RevealCard':
          validTargets = [...(costInfo.validRevealTargets ?? [])]
          minTargets = costInfo.revealCount ?? 1
          maxTargets = costInfo.revealCount ?? 1
          flags.isSacrificeSelection = true
          flags.isRevealSelection = true
          break
        case 'Behold':
        case 'ChooseEntity':
          validTargets = [...(costInfo.validBeholdTargets ?? [])]
          minTargets = costInfo.beholdCount ?? 1
          maxTargets = costInfo.beholdCount ?? 1
          flags.isSacrificeSelection = true
          flags.isBeholdSelection = true
          flags.targetDescription = costInfo.description
          break
        case 'Blight':
        case 'BlightVariable':
          validTargets = [...(costInfo.validBlightTargets ?? [])]
          minTargets = 1
          maxTargets = 1
          flags.targetDescription =
            costType === 'BlightVariable'
              ? `Choose a creature to receive ${(action as { additionalCostPayment?: { blightAmount?: number } }).additionalCostPayment?.blightAmount ?? 0} -1/-1 counter(s)`
              : costInfo.description
          break
        case 'PutCounters':
          // "Put a -1/-1 counter on a creature you control" (Lethal Sting): pick it on the battlefield.
          validTargets = [...(costInfo.validCounterPlacementTargets ?? [])]
          minTargets = 1
          maxTargets = 1
          flags.targetDescription = costInfo.description
          break
        case 'Craft':
          // Craft materials span both battlefield and graveyard (CR 702.167a-b). Route to the
          // dedicated cross-zone overlay rather than the single-zone targeting flow.
          validTargets = [...(costInfo.validCraftMaterials ?? [])]
          minTargets = costInfo.craftMinCount ?? 1
          maxTargets = costInfo.craftMaxCount ?? validTargets.length
          flags.isCraftMaterialSelection = true
          flags.targetDescription = costInfo.description
          flags.sourceCardName = actionInfo.description
            .replace(/^Cast /, '')
            .replace(/^Activate /, '')
          break
        default:
          return
      }

      // An earlier picker of this cast that fills the same list already took these.
      if (action.type === 'CastSpell') {
        const taken = new Set(action.additionalCostPayment?.[castCostPaymentField(costType)] ?? [])
        if (taken.size > 0) validTargets = validTargets.filter((id) => !taken.has(id))
      }

      store.startTargeting({
        action,
        validTargets,
        selectedTargets: [],
        minTargets,
        maxTargets,
        ...flags,
      })
      break
    }

    case 'targeting': {
      // X-cost spells with "mana value X or less" target restrictions: the engine
      // enumerates targets permissively because X is unbound at enumeration time.
      // Once X has been chosen (cast-time or activation-time), narrow the candidate
      // list to creatures whose mana value the chosen X actually covers.
      const chosenX: number | null = gameState == null ? null : announcedX(action)
      const filterByX = (
        ids: readonly EntityId[],
        constrained: boolean | undefined,
      ): EntityId[] => {
        if (!constrained || chosenX == null || gameState == null) return [...ids]
        return ids.filter((id) => {
          const mv = gameState.cards[id]?.manaValue
          return typeof mv === 'number' && mv <= chosenX
        })
      }
      // Ent-Draught Basin: "target creature with power X" — keep only creatures whose
      // (projected) power equals the chosen X. The server enumerates permissively before X
      // is bound, so the client narrows the list once X is known.
      const filterByPowerX = (
        ids: readonly EntityId[],
        constrained: boolean | undefined,
      ): EntityId[] => {
        if (!constrained || chosenX == null || gameState == null) return [...ids]
        return ids.filter((id) => {
          const power = gameState.cards[id]?.power
          return typeof power === 'number' && power === chosenX
        })
      }
      // Likeness Looter / Rydia: "with mana value X" is an *equality* filter, not "X or less".
      const filterByExactManaValueX = (
        ids: readonly EntityId[],
        constrained: boolean | undefined,
      ): EntityId[] => {
        if (!constrained || chosenX == null || gameState == null) return [...ids]
        return ids.filter((id) => {
          const mv = gameState.cards[id]?.manaValue
          return typeof mv === 'number' && mv === chosenX
        })
      }
      const applyXFilters = (
        ids: readonly EntityId[],
        mvConstrained: boolean | undefined,
        powerConstrained: boolean | undefined,
        exactMvConstrained?: boolean | undefined,
      ): EntityId[] =>
        filterByExactManaValueX(
          filterByPowerX(filterByX(ids, mvConstrained), powerConstrained),
          exactMvConstrained,
        )

      // When a requirement's max-count is X-driven (TargetObject.dynamicMaxCount =
      // XValue server-side), the static `count` field is just a placeholder (often
      // its default of 1). After the user picks X via the cast-time xSelection
      // phase, the chosen X *replaces* the placeholder as the max — not min(static, X).
      // A division whose total the server priced per X (Shatterskull Smashing: "X damage divided
      // … among up to two targets") can only reach as many targets as that total covers at the
      // server's per-target floor — X = 1 can't be split between two creatures.
      const divisionTotal =
        actionInfo.totalDamageByX && chosenX != null ? actionInfo.totalDamageByX[chosenX] : undefined
      const divisionCap =
        divisionTotal != null ? Math.floor(divisionTotal / (actionInfo.minDamagePerTarget ?? 1)) : Infinity
      const resolveMaxByX = (staticMax: number, constrained: boolean | undefined, divided = true): number => {
        const max = !constrained || chosenX == null ? staticMax : chosenX
        return divided ? Math.min(max, divisionCap) : max
      }
      // "X target creatures" (as opposed to "up to X") is exact: the server flags it, and the
      // chosen X becomes the minimum as well as the maximum.
      const resolveMinByX = (staticMin: number, max: number, exact: boolean | undefined): number =>
        exact && chosenX != null ? chosenX : Math.min(staticMin, max)
      // "Select up to X target creatures" reads "up to 2" once X is announced.
      const withChosenX = (description: string, constrained: boolean | undefined): string =>
        describeWithX(description, constrained, chosenX)
      // Name the spell the targets are for — "for Catlike Curiosity (Disturb)". The banner is all
      // the player sees once the menu closes, and the server's description is the one place that
      // names the face actually being cast (a disturb or modal-DFC back, CR 712.8c) and how.
      const spellSource = action.type === 'CastSpell' && actionInfo.description
        ? { sourceCardName: actionInfo.description.replace(/^Cast /, '') }
        : {}

      if (actionInfo.targetRequirements && actionInfo.targetRequirements.length > 0) {
        const firstReq = actionInfo.targetRequirements[0]!
        const maxTargets = resolveMaxByX(
          firstReq.maxTargets,
          firstReq.xConstrainsCount,
          (actionInfo.distributionTargetGroup ?? 0) === 0,
        )
        store.startTargeting({
          action,
          validTargets: reachableUnderX(
            applyXFilters(firstReq.validTargets, firstReq.xConstrainsManaValue, firstReq.xConstrainsPower, firstReq.xConstrainsManaValueExactly),
            actionInfo.targetRequirements, 0, [], chosenX,
          ),
          selectedTargets: [],
          selectionGroups: firstReq.selectionGroups ?? null,
          exclusiveGroups: firstReq.exclusiveGroups ?? null,
          distinctCategories: firstReq.distinctCategories ?? null,
          minTargets: resolveMinByX(firstReq.minTargets, maxTargets, firstReq.xConstrainsCountExactly),
          maxTargets,
          currentRequirementIndex: 0,
          allSelectedTargets: [],
          targetRequirements: actionInfo.targetRequirements,
          ...(firstReq.targetZone ? { targetZone: firstReq.targetZone } : {}),
          targetDescription: withChosenX(firstReq.description, firstReq.xConstrainsCount),
          totalRequirements: actionInfo.targetRequirements.length,
          ...(actionInfo.requiresDamageDistribution ? { requiresDamageDistribution: true } : {}),
          ...spellSource,
        })
      } else {
        const rawMax = actionInfo.targetCount ?? 1
        const maxTargets = resolveMaxByX(rawMax, actionInfo.xConstrainsTargetCount)
        const rawMin = actionInfo.minTargets ?? rawMax
        store.startTargeting({
          action,
          validTargets: applyXFilters(actionInfo.validTargets ?? [], actionInfo.xConstrainsTargetManaValue, actionInfo.xConstrainsTargetPower, actionInfo.xConstrainsTargetManaValueExactly),
          selectedTargets: [],
          minTargets: resolveMinByX(rawMin, maxTargets, actionInfo.xConstrainsTargetCountExactly),
          maxTargets,
          // "Select target creature (0/1)" rather than a bare "Select targets" — the server
          // already derives the requirement's wording, the single-target path just dropped it.
          ...(actionInfo.targetDescription
            ? { targetDescription: withChosenX(actionInfo.targetDescription, actionInfo.xConstrainsTargetCount) }
            : {}),
          ...(actionInfo.requiresDamageDistribution ? { requiresDamageDistribution: true } : {}),
          ...spellSource,
        })
      }
      break
    }

    case 'manaColorChoice': {
      store.startManaColorSelection({
        action,
        ...(actionInfo.availableManaColors ? { availableColors: actionInfo.availableManaColors } : {}),
      })
      break
    }

    case 'blightVariable': {
      const costInfo = actionInfo.additionalCostInfo
      if (!costInfo) return
      const cardName = actionInfo.description
        .replace(/^Cast /, '')
        .replace(/^Activate /, '')
      store.startBlightVariableSelection({
        actionInfo,
        cardName,
        maxX: costInfo.blightVariableMaxX ?? 0,
        selectedX: 0,
      })
      break
    }

    case 'payXLife': {
      const costInfo = actionInfo.additionalCostInfo
      if (!costInfo) return
      const cardName = actionInfo.description
        .replace(/^Cast /, '')
        .replace(/^Activate /, '')
      store.startPayXLifeSelection({
        actionInfo,
        cardName,
        maxX: costInfo.payXLifeMaxX ?? 0,
        selectedX: 0,
      })
      break
    }

    case 'damageDistribution': {
      // This phase is entered directly by advancePipeline, not via enterPhase.
      // See advancePipeline for damage distribution setup.
      break
    }
  }
}
