package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.FaceUpInstead
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.HasBecomeTappedComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.EntryTapStateComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.UntapCountComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.ReplaceUntapWithCounterRemoval
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.TapReason

/**
 * Tap a single permanent on the battlefield, emitting the [TappedEvent] that
 * "whenever this becomes tapped" triggers (Station, Cryptic Gateway, …) and the
 * client tap animation react to.
 *
 * This is the canonical *tap atom* — the analogue of [untapOrConsumeStun] for the
 * untap direction and of `DamageUtils.gainLife` for life. Route every place a
 * permanent *becomes tapped while on the battlefield* through here so the mutation
 * and its event can never drift apart. Past bugs (station creatures, declare-attackers)
 * came from open-coding `with(TappedComponent)` and forgetting the paired event;
 * `TapEventEnforcementTest` now bans that pattern outside the legitimate
 * enters-tapped/cleanup sites.
 *
 * Tapping is a transition (CR 701.26a — "only untapped permanents can be tapped"):
 * a permanent that is *already* tapped does not
 * become tapped again, so this is a no-op that emits no event. The same is true for an
 * entity that no longer exists. In both cases the original [state] is returned with no
 * events, so callers can fold the events in without a special case:
 *
 * ```
 * val (next, events) = tap(state, id)
 * return EffectResult.success(next, events)
 * ```
 *
 * **Not for permanents entering tapped.** A permanent that *enters the battlefield
 * tapped* (taplands, tokens created tapped, phased-in-tapped, sneak) is
 * not transitioning from untapped to tapped, so those sites set [TappedComponent]
 * directly and emit no event — they are the allowlist in `TapEventEnforcementTest`.
 * Regeneration is *not* one of these: it genuinely taps (CR 701.19a) and so calls
 * this atom like any other tap.
 *
 * **Attribution.** [TappedEvent.tappedById] records *who tapped it*, which the "whenever you tap a
 * creature an opponent controls" trigger family reads. It defaults to the permanent's own
 * controller, which is already correct for every tap a permanent's controller performs on it — a
 * cost payment (convoke, crew, saddle, a tap symbol in an activation cost), a mana ability, or the
 * turn-based action of declaring it as an attacker. Only an *effect* that taps a permanent needs to
 * pass [tappedById] explicitly: there the tapper is the controller of that effect, not of the
 * permanent, and the two differ exactly when it matters. Pass the player the game instructs to tap,
 * not the controller of the card that gave the instruction — a spell you control that makes an
 * opponent tap their own creature is *their* tap (Tangle Wire; Hylda of the Icy Crown ruling).
 *
 * The default reads the controller from **projected** state, so a permanent whose control was changed
 * (Threaten, Mind Control) attributes its cost/attack taps to the player actually wielding it rather
 * than to its owner. That costs a projection on a state instance that may not have one cached yet —
 * deliberate, and the same price [untapOrConsumeStun] already pays for its can't-untap check. It is
 * bounded by how many permanents one action taps (a mana payment, a combat declaration), not by board
 * size; if it ever shows up in a profile, the fix is to pass [tappedById] at the tapping call sites
 * — every one of them knows the acting player — not to fall back to base [ControllerComponent],
 * which would misattribute a stolen creature's taps to its owner.
 *
 * **Cause.** [TappedEvent.reason] records *why* it was tapped, which "becomes tapped to pay a
 * teamwork cost" (Agent Maria Hill) reads. It is a separate axis from [tappedById] — a teamwork tap
 * and an attack tap are both performed by the permanent's own controller, so attribution alone can
 * never tell them apart. It defaults to [TapReason.UNSPECIFIED] and stays there for every tap site
 * the engine has not been taught to name: an unclassified cause must never masquerade as a
 * classified one, because a card reading that cause would then fire wrongly. Only the teamwork
 * additional-cost payment and the declare-attackers tap classify themselves today; see [TapReason]
 * for how to add the next cause.
 *
 * **First time each turn.** Every tap through this atom increments the permanent's
 * [HasBecomeTappedComponent] count for the current turn, and [TappedEvent.firstThisTurn] records
 * whether the count was zero beforehand. Both halves of Captain America, Living Legend's printed
 * intervening "if" (CR 603.4) read that one component: the event flag answers the check made *when
 * the trigger event occurs* (matched by
 * [com.wingedsheep.sdk.scripting.EventPattern.TapEvent.firstTimeEachTurn]), and the live count
 * answers the second check made *as the ability resolves*
 * (`StatePredicate.BecameTappedOnlyOnceThisTurn`, via
 * `Conditions.TriggeringPermanentBecameTappedOnlyOnceThisTurn`). Counting here covers every tap path
 * that goes through this atom — attack declaration, convoke/crew/teamwork and other cost payments,
 * `Effects.Tap`, mana abilities and mana payment, continuation resumers, and regeneration — with no
 * per-site threading to forget, and `TapEventEnforcementTest` keeps new bypasses from being added by
 * banning open-coded `with(TappedComponent)` outside its allowlist.
 *
 * Every remaining allowlisted site is a permanent entering the battlefield tapped or
 * leave-the-battlefield cleanup, neither of which is a transition — so the allowlist no longer
 * grandfathers any real tap.
 *
 * @param tappedById the player causing the tap; null (the default) attributes it to the permanent's
 *   controller.
 * @param reason why the permanent is becoming tapped; [TapReason.UNSPECIFIED] (the default) leaves
 *   the cause unnamed.
 * **Turned face up instead.** A face-down permanent carrying Illusionary Mask's rider is turned
 * face up as it would become tapped, and then becomes tapped ([FaceUpInstead]). That is why the
 * result can carry a [TurnFaceUpEvent] ahead of the [TappedEvent].
 *
 * @return a [TapOutcome] — the updated state and the emitted events, or the original state and
 *   no events when the permanent was already tapped or doesn't exist (no mutation performed).
 */
fun tap(
    state: GameState,
    entityId: EntityId,
    tappedById: EntityId? = null,
    reason: TapReason = TapReason.UNSPECIFIED,
): TapOutcome {
    val original = state.getEntity(entityId) ?: return TapOutcome(state, null)
    // CR 701.26a: only untapped permanents can be tapped, so tapping an already-tapped
    // permanent is not a transition — no event.
    if (original.has<TappedComponent>()) return TapOutcome(state, null)
    if (reason != TapReason.ATTACK && state.projectedState.hasKeyword(entityId, AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK)) {
        return TapOutcome(state, null)
    }
    val (faceUpState, turnedFaceUp) = FaceUpInstead.turnFaceUp(state, entityId)
    @Suppress("NAME_SHADOWING")
    val state = faceUpState
    val container = state.getEntity(entityId)!!
    val cardName = nameVisibleToAll(state, entityId, container.get<CardComponent>()?.name ?: "Permanent")
    val tapper = tappedById
        ?: state.projectedState.getController(entityId)
        ?: container.get<ControllerComponent>()?.playerId
    // Read the "first time this turn" answer *before* counting this tap onto the marker.
    val priorTapsThisTurn = becameTappedTimesThisTurn(state, entityId)
    val newState = state.updateEntity(entityId) {
        it.withEntryTapState(enteredTapped = false)
            .with(TappedComponent)
            .with(HasBecomeTappedComponent(state.turnNumber, priorTapsThisTurn + 1))
    }
    return TapOutcome(newState, TappedEvent(entityId, cardName, tapper, reason, priorTapsThisTurn == 0), turnedFaceUp)
}

/**
 * The result of the [tap] atom: the new state, the [TappedEvent] when the permanent really became
 * tapped, and the [TurnFaceUpEvent] when it was turned face up first ([FaceUpInstead]).
 *
 * Destructures as `(state, events)` — the events in the order they happened — which is what almost
 * every caller wants; read [tapped] directly to ask whether the tap happened at all.
 */
class TapOutcome(
    val state: GameState,
    val tapped: TappedEvent?,
    val turnedFaceUp: TurnFaceUpEvent? = null,
) {
    val events: List<GameEvent> get() = listOfNotNull(turnedFaceUp, tapped)
    operator fun component1(): GameState = state
    operator fun component2(): List<GameEvent> = events
}

/**
 * Tap [sourceId] as the cost of its mana ability — the [tap] atom plus
 * the [PermanentTappedForManaEvent] that "whenever you tap a [permanent] for mana" triggers watch
 * (Forbidden Orchard, Treasure Nabber), and the [ManaAbilityResolvedEvent] for the mana ability it resolved ([producedAmount]
 * mana). Every path that taps a source to pay mana routes through here — the manual activation
 * pipeline, the solver's auto-pay, explicit source lists and the source-selection prompt — so the
 * trigger fires the same way however the player paid. Which permanents a trigger cares about (lands, artifacts…) is its pattern's filter, read off projected state.
 *
 * Returns `state` and no events when the source was already tapped (see [tap]).
 */
fun tapForMana(
    state: GameState,
    sourceId: EntityId,
    tapperId: EntityId,
    producedColors: Set<Color>,
    producedAmount: Int,
): Pair<GameState, List<GameEvent>> {
    val outcome = tap(state, sourceId)
    val tapEvent = outcome.tapped ?: return state to emptyList()
    val tapped = outcome.state
    // Tapping for mana activates the source's mana ability, so auto-pay marks it "activated this
    // turn" exactly as the manual activation pipeline does.
    // ...and records it on the tapper's per-turn activation memory (Tezzeret, Betrayer of Flesh
    // counts a mana ability as an artifact's first activated ability), snapshotted before the tap.
    val stamped = recordPermanentActivation(
        tapped.updateEntity(sourceId) { c ->
            c.with((c.get<AbilityActivatedThisTurnComponent>() ?: AbilityActivatedThisTurnComponent()).withAnyActivated())
        },
        tapperId,
        activationSourceSnapshot(state, sourceId),
        tappedForMana = true,
    )
    return stamped to listOfNotNull(
        outcome.turnedFaceUp, tapEvent, permanentTappedForManaEvent(state, sourceId, tapperId, producedColors),
        // The auto-payer resolved the source's mana ability ("whenever a mana ability of this
        // creature resolves" — Tyvar the Bellicose), crediting [producedAmount] mana.
        ManaAbilityResolvedEvent(playerId = tapperId, sourceId = sourceId, amount = producedAmount),
    )
}

/**
 * The [PermanentTappedForManaEvent] for [tapperId] tapping [sourceId] for mana, or null when the
 * source has no card to name. Split out for the manual mana-ability pipeline, which taps as part of
 * paying the ability's cost and emits this once the mana has been added.
 */
fun permanentTappedForManaEvent(
    state: GameState,
    sourceId: EntityId,
    tapperId: EntityId,
    producedColors: Set<Color> = emptySet(),
): PermanentTappedForManaEvent? {
    val source = state.getEntity(sourceId) ?: return null
    val name = source.get<CardComponent>()?.name ?: return null
    return PermanentTappedForManaEvent(
        tapperId = tapperId, permanentId = sourceId, permanentName = name, producedColors = producedColors,
        lastKnown = if (sourceId in state.getBattlefield()) null else source.get<LastKnownPermanentComponent>()?.snapshot,
    )
}

/**
 * How many times [entityId] has already **become tapped this turn** — its
 * [HasBecomeTappedComponent] count, or 0 when it carries no marker or one stamped on an earlier
 * turn. The single place the "a stale stamp means zero taps this turn" rule lives.
 *
 * Zero for an unknown entity: nothing has recorded a tap for it this turn.
 */
fun becameTappedTimesThisTurn(state: GameState, entityId: EntityId): Int {
    val stamp = state.getEntity(entityId)?.get<HasBecomeTappedComponent>() ?: return 0
    return if (stamp.lastBecameTappedTurn == state.turnNumber) stamp.timesThisTurn else 0
}

/**
 * Whether a tap of [entityId] happening now would be the **first time it became tapped this turn**.
 *
 * The read half of the per-permanent first-time-tapped window, the analogue of
 * `DamageUtils.isFirstCounterThisTurn`. [tap] answers it inline before counting; the two
 * mana-payment sites that emit a [TappedEvent] for a `{T}, Sacrifice this` source (a Treasure)
 * without ever setting [TappedComponent] — the permanent leaves the battlefield instead — call this
 * directly, so their events carry the same honestly-computed flag rather than a hopeful default.
 */
fun isFirstTapThisTurn(state: GameState, entityId: EntityId): Boolean =
    becameTappedTimesThisTurn(state, entityId) == 0

/**
 * Apply the untap-step untap replacements to a single permanent that *would*
 * become untapped:
 *
 * - **Stun counters** (Rule 122.1d): if the permanent has a stun counter, remove
 *   one stun counter and leave it tapped (no [UntappedEvent]). This applies to
 *   both the natural untap step and explicit "untap target permanent" effects.
 * - **[AbilityFlag.REMOVE_COUNTER_TO_UNTAP]** (CR 614 replacement applied during
 *   the untap step, CR 502 — e.g. the creature enchanted by Bewitching
 *   Leechcraft): if [projected] is supplied (untap-step path only) and the
 *   permanent has this granted flag, the engine tries to remove a +1/+1 counter
 *   instead of untapping. The permanent untaps **only if** a counter was removed;
 *   with no +1/+1 counter present it stays tapped. This replacement is keyed to
 *   the natural untap step, so callers outside the untap step (explicit untap
 *   effects) pass `projected = null` and never apply it.
 *
 * Resolution order: stun counters are checked first (Rule 122.1d removes one stun
 * counter and stops), then the granted +1/+1-counter replacement.
 *
 * - If [entityId] is already untapped: no-op (the replacement only fires on a
 *   permanent that *would* become untapped — already-untapped permanents are not
 *   eligible).
 *
 * @param projected projected state used to read granted untap-step flags. Pass the
 *   untap-step projected state on the natural untap path; pass `null` for explicit
 *   "untap target" effects so the [AbilityFlag.REMOVE_COUNTER_TO_UNTAP] replacement
 *   does not apply.
 * @return the updated state plus an optional [UntappedEvent] (null when the
 *   permanent stayed tapped or wasn't tapped to begin with). When a +1/+1 counter
 *   is removed and the permanent untaps, a [CountersRemovedEvent] is also returned.
 */
fun untapOrConsumeStun(
    state: GameState,
    entityId: EntityId,
    projected: ProjectedState? = null,
): Pair<GameState, List<UntappedOrConsumeEvent>> {
    val container = state.getEntity(entityId) ?: return state to emptyList()
    if (!container.has<TappedComponent>()) return state to emptyList()

    // "Can't become untapped" (e.g. Blossombind) — the stronger continuous restriction
    // that blocks *every* untap source, not only the untap step (contrast DOESNT_UNTAP,
    // CR 502.3). Because this atom is the single chokepoint for untapping, checking it
    // here covers explicit untap effects, provoke, untap costs, and the untap step alike.
    // Read off the always-cached projected state so it applies even when a caller passed
    // projected = null (explicit "untap target" path). A permanent that can't untap never
    // "would become untapped", so this precedes the stun/counter replacements (which only
    // fire on a permanent that would otherwise untap).
    if (state.projectedState.hasKeyword(entityId, AbilityFlag.CANT_BECOME_UNTAPPED)) {
        return state to emptyList()
    }

    // Rule 122.1d: a stun counter replaces becoming untapped by removing itself.
    val stunCounters = container.get<CountersComponent>()?.getCount(CounterType.STUN) ?: 0
    if (stunCounters > 0) {
        if (!state.projectedState.canRemoveCounters(entityId, CounterType.STUN)) return state to emptyList()
        val newState = state.updateEntity(entityId) { c ->
            val counters = c.get<CountersComponent>() ?: CountersComponent()
            c.with(counters.withRemoved(CounterType.STUN, 1))
        }
        return newState to emptyList()
    }

    val cardName = nameVisibleToAll(state, entityId, container.get<CardComponent>()?.name ?: "Permanent")

    // Only the untap-step caller supplies a projection. An explicit "untap" spell
    // leaves these counters in place, and removing them does not produce an untap event.
    if (projected != null && state.activePlayerId?.let { projected.getController(entityId) in state.sharedTurnTeam(it) } == true) {
        val replacement = projected.getStaticAbilities(entityId)
            .filterIsInstance<ReplaceUntapWithCounterRemoval>().firstOrNull()
        val counters = container.get<CountersComponent>()
        if (replacement != null && counters != null) {
            val type = replacement.counterType
            val count = counters.getCount(type)
            if (count > 0) {
                val updated = state.updateEntity(entityId) { it.with(counters.withRemoved(type, count)) }
                return updated to listOf(CountersRemovedEvent(entityId, type, count, cardName))
            }
        }
    }

    // Granted "remove a +1/+1 counter to untap" replacement (untap-step path only).
    if (projected != null && projected.hasKeyword(entityId, AbilityFlag.REMOVE_COUNTER_TO_UNTAP)) {
        val plusOneCounters = container.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
        if (plusOneCounters <= 0) {
            // No +1/+1 counter to remove — it doesn't untap.
            return state to emptyList()
        }
        val newState = state.updateEntity(entityId) { c ->
            val counters = c.get<CountersComponent>() ?: CountersComponent()
            c.with(counters.withRemoved(CounterType.PLUS_ONE_PLUS_ONE, 1))
                .withEntryTapState(enteredTapped = true)
                .without<TappedComponent>()
                .withUntapCounted()
        }
        return newState to listOf(
            CountersRemovedEvent(entityId, CounterType.PLUS_ONE_PLUS_ONE, 1, cardName),
            UntappedEvent(entityId, cardName),
        )
    }

    val newState = state.updateEntity(entityId) {
        it.withEntryTapState(enteredTapped = true).without<TappedComponent>().withUntapCounted()
    }
    return newState to listOf(UntappedEvent(entityId, cardName))
}

/**
 * Whether the permanent in [container] entered the battlefield tapped (CR 110.5b: a permanent's
 * status as it enters). The answer frozen by the first tap/untap transition of this visit
 * ([EntryTapStateComponent]); before any, its current tap state is still its entry state.
 */
fun enteredBattlefieldTapped(container: ComponentContainer): Boolean =
    container.get<EntryTapStateComponent>()?.enteredTapped ?: container.has<TappedComponent>()

/** The permanent's [UntapCountComponent] clock — how many times it has untapped this battlefield visit. */
fun untapCount(container: ComponentContainer?): Int = container?.get<UntapCountComponent>()?.count ?: 0

private fun ComponentContainer.withUntapCounted(): ComponentContainer =
    with(UntapCountComponent(untapCount(this) + 1))

/** Freeze [enteredTapped] as the entry tap state, unless an earlier transition already did. */
private fun ComponentContainer.withEntryTapState(enteredTapped: Boolean): ComponentContainer =
    if (has<EntryTapStateComponent>()) this else with(EntryTapStateComponent(enteredTapped))

/** Marker for the events [untapOrConsumeStun] may emit ([UntappedEvent], [CountersRemovedEvent]). */
typealias UntappedOrConsumeEvent = GameEvent

/**
 * True if [entityId] must be skipped by an untap step (CR 502.3) — either the narrow
 * [AbilityFlag.DOESNT_UNTAP] ("doesn't untap during your untap step") or the stronger
 * [AbilityFlag.CANT_BECOME_UNTAPPED], which also blocks untap *effects* and therefore
 * subsumes the untap-step behavior. Use this at every gate of the *active* player's own
 * untap step in [BeginningPhaseManager] so both restrictions drop the permanent from the
 * untap list (and from the MAY_NOT_UNTAP / untap-limit choice pools). Not for "during each
 * other player's untap step" untaps (Seedborn Muse): DOESNT_UNTAP is controller-scoped and
 * doesn't apply there. Universal untap enforcement
 * still lives in [untapOrConsumeStun]; this is the untap-step-only convenience.
 */
fun ProjectedState.doesntUntapDuringUntapStep(entityId: EntityId): Boolean =
    hasKeyword(entityId, AbilityFlag.DOESNT_UNTAP) ||
        hasKeyword(entityId, AbilityFlag.CANT_BECOME_UNTAPPED)
