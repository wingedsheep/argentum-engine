package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.permanent.phasing.PhaseInLocks
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.mechanics.SagaChapters
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.ExertedComponent
import com.wingedsheep.engine.handlers.effects.permanent.phasing.Phasing
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CardsInHandAtTurnStartComponent
import com.wingedsheep.engine.state.components.player.SkipNextUntapStepComponent
import com.wingedsheep.engine.state.components.player.UntappedLandsAtTurnStartComponent
import com.wingedsheep.engine.state.components.player.SkipUntapComponent
import com.wingedsheep.engine.state.components.player.ReturnDuringUntapComponent
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.UntapDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapSelfDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * Handles beginning phase logic: untap step, upkeep step, and saga lore counters.
 */
class BeginningPhaseManager(
    private val cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
    private val decisionHandler: DecisionHandler,
    private val cleanupPhaseManager: CleanupPhaseManager,
    private val predicateEvaluator: PredicateEvaluator,
    private val zones: ZoneTransitionService
) {
    /**
     * A turn-based instruction, independent of what was allowed or chosen to untap. Skipped steps
     * leave the instruction pending. A flicker breaks the link even if the same card returned.
     */
    internal fun returnDuringUntap(state: GameState, untappingTeam: Set<EntityId>, events: MutableList<GameEvent>): GameState {
        var current = state
        for (player in untappingTeam) {
            val pending = current.getEntity(player)?.get<ReturnDuringUntapComponent>() ?: continue
            current = current.updateEntity(player) { it.without<ReturnDuringUntapComponent>() }
            val battlefield = current.getBattlefield()
            val ids = pending.objects.filter { it.entityId in battlefield && current.isCurrentObject(it) }
                .map { it.entityId }
            if (ids.isEmpty()) continue
            val result = zones.moveToZoneBatch(current, ids, Zone.HAND)
            current = result.state
            events.addAll(result.events)
        }
        return current
    }


    fun resumeUntapStepSkipChoice(state: GameState, frame: UntapStepSkipChoiceContinuation,
        response: DecisionResponse): ExecutionResult {
        if (response !is OptionChosenResponse || response.optionIndex !in 0..frame.pendingPlayers.size)
            return ExecutionResult.error(state, "Expected a valid untap-step skip choice")
        var current = state
        if (response.optionIndex < frame.pendingPlayers.size) {
            val player = frame.pendingPlayers[response.optionIndex]
            val pending = state.getEntity(player)?.get<SkipNextUntapStepComponent>()
                ?: return ExecutionResult.error(state, "The pending untap-step skip is no longer available")
            current = current.updateEntity(player) {
                if (pending.steps > 1) it.with(pending.copy(steps = pending.steps - 1))
                else it.without<SkipNextUntapStepComponent>()
            }
        }
        return performUntapStep(current, skipChoiceMade = true)
    }

    /**
     * Perform the untap step.
     * - Untap all permanents controlled by the active player
     * - Respects SkipUntapComponent which prevents certain permanents from untapping
     * - No priority is given during untap step
     */
    fun performUntapStep(state: GameState, skipChoiceMade: Boolean = false): ExecutionResult {
        val activePlayer = state.activePlayerId
            ?: return ExecutionResult.error(state, "No active player")
        // CR 805.4 — in a shared team turn both teammates untap (and phase in / lose summoning
        // sickness) together. Without shared team turns (Team vs. Team — CR 808.4, non-team games)
        // only the active player untaps on their own turn.
        val activeTeam = state.sharedTurnTeam(activePlayer).toHashSet()
        // CR 500.11 / 614.10a — a member with a pending "skip your next untap step" has no untap
        // step this turn: nothing of theirs phases or untaps, and their own next-untap-step markers
        // (SkipUntapComponent, exert) wait for the next step that isn't skipped. The skip itself is
        // consumed by TurnManager once the step is over (finishUntapStep, or the
        // Step.UNTAP branch of advanceStep). When the whole active team skips, the step never
        // happens at all, so its game-wide actions (day/night, Seedborn untaps) don't either.
        val standingSkip = activeTeam.any { skipsUntapStep(state, cardRegistry, predicateEvaluator, it) }
        if (standingSkip && !skipChoiceMade) {
            val pendingPlayers = state.sharedTurnTeam(activePlayer).filter {
                state.getEntity(it)?.has<SkipNextUntapStepComponent>() == true
            }
            if (pendingPlayers.isNotEmpty()) {
                val options = pendingPlayers.map { player ->
                    if (player == activePlayer) "Use your pending untap-step skip"
                    else "Use ${state.getEntity(player)?.get<PlayerComponent>()?.name ?: "your teammate"}'s pending untap-step skip"
                } + "Use the standing untap-step skip and keep pending skips"
                return state.suspendForDecision(
                    question = { id -> ChooseOptionDecision(id, activePlayer,
                        "Your untap step will be skipped. Choose which effect to use.",
                        DecisionContext(phase = DecisionPhase.STATE_BASED), options, defaultSearch = options.first()) },
                    answer = UntapStepSkipChoiceContinuation(pendingPlayers))
            }
        }
        val untappingTeam = activeTeam.filterTo(HashSet()) {
            state.getEntity(it)?.has<SkipNextUntapStepComponent>() != true &&
                !standingSkip
        }
        val stepHappens = untappingTeam.isNotEmpty()

        val events = mutableListOf<GameEvent>()
        var newState = state

        // CR 502 — snapshot every player's hand size before anything else happens this turn.
        // "At the beginning of this turn" has to be captured here rather than read later: by the
        // upkeep, the very cards a card like Mindstorm Crown is measuring may already have moved.
        // Recorded for every player, not just the active one, so an opponent-scoped reading of the
        // same tracker is available for free. Untapped lands (Power Surge) are counted here too,
        // before anything phases in or untaps; phased-out lands aren't controlled and don't count.
        val turnStartProjected = newState.projectedState
        val untappedLands = newState.getBattlefield()
            .filter { turnStartProjected.hasType(it, "LAND") && newState.getEntity(it)?.has<TappedComponent>() != true }
            .groupingBy { turnStartProjected.getController(it) }
            .eachCount()
        for (pid in newState.turnOrder) {
            val handSize = newState.getZone(ZoneKey(pid, Zone.HAND)).size
            newState = newState.updateEntity(pid) { container ->
                container.with(CardsInHandAtTurnStartComponent(count = handSize))
                    .with(UntappedLandsAtTurnStartComponent(count = untappedLands[pid] ?: 0))
            }
        }

        // CR 502.1 — one simultaneous event for the entire untapping team, even if a
        // standing restriction prevents the phase-in half of the action.
        if (stepHappens) {
            val locked = PhaseInLocks.locked(newState, cardRegistry, predicateEvaluator)
            newState = Phasing.changeStatus(newState, untapping = untappingTeam, locked = locked, events = events)
        }

        // CR 502.2 / 731.2 — the second turn-based action of the untap step: check the previous
        // active side's spell counts and change the day/night designation if warranted. If it's day
        // and nobody on that side cast a spell, it becomes night; if it's night and any one of them
        // cast two or more, it becomes day; if it's neither, nothing happens (731.2c). No stack, no
        // priority. TurnManager.startTurn took the snapshot before resetting the counters. Any
        // daybound/nightbound transforms this designation change entails are
        // cascaded by DayNightService in the same event batch, and those events flow up through advanceStep
        // to PassPriorityHandler's detectTriggers so "whenever this transforms" abilities fire (CR 702.145b/e).
        if (stepHappens) {
            val (afterDayNight, dayNightEvents) = com.wingedsheep.engine.mechanics.daynight.DayNightService
                .checkUntapStepDesignation(newState, cardRegistry)
            newState = afterDayNight
            events.addAll(dayNightEvents)
        }

        // Each active-team member's own "doesn't untap" marker applies to the permanents *they*
        // control — in a shared team turn (CR 805.4) both heads untap, each under their own marker.
        val skipUntapByPlayer = untappingTeam.associateWith { newState.getEntity(it)?.get<SkipUntapComponent>() }

        // Use projected state for controller checks (control-changing effects like Annex).
        // Recomputed from newState so just-phased-in permanents are visible.
        val projected = newState.projectedState

        // Find all tapped permanents controlled by the active team (CR 805.4)
        val permanentsToUntap = newState.entities.filter { (entityId, container) ->
            projected.getController(entityId) in untappingTeam &&
                container.has<TappedComponent>()
        }.keys.filter { entityId ->
            // If the controller has a skip untap component, check if this permanent should be skipped
            val controller = projected.getController(entityId)
            val skipUntap = skipUntapByPlayer[controller]
            // Current characteristics, not the card's: a face-down permanent is a creature whatever
            // it is (CR 708.2), and type-changing effects count too.
            skipUntap == null || controller == null || (skipUntap.objects.none { it.entityId == entityId && newState.isCurrentObject(it) } &&
                skipUntap.permanents.none { filter ->
                    predicateEvaluator.matches(newState, projected, entityId, filter, PredicateContext(controllerId = controller))
                })
        }

        // Remove the SkipUntapComponents after processing (they've been consumed)
        for ((member, skipUntap) in skipUntapByPlayer) {
            if (skipUntap == null) continue
            newState = newState.updateEntity(member) { container ->
                container.without<SkipUntapComponent>()
            }
        }

        // Filter out permanents that don't untap this step (e.g., Goblin Sharpshooter's
        // DOESNT_UNTAP, or the stronger CANT_BECOME_UNTAPPED from Blossombind).
        // Temporal Distortion's hourglass counters route through DOESNT_UNTAP via a
        // counter-keyed static ability (so the restriction is projection-scoped and
        // disappears if Temporal Distortion leaves play).
        //
        // Exerted permanents (CR 701.43a, ExertedComponent — a one-shot per-object marker, not a
        // continuous static ability) are filtered the same way. Unlike DOESNT_UNTAP, the marker is
        // cleared unconditionally below regardless of whether this filter actually skipped an
        // untap (2024-06-07 ruling: an exerted-but-already-untapped permanent's marker still
        // expires having done nothing).
        val permanentsNotRestricted = permanentsToUntap.filter { entityId ->
            !projected.doesntUntapDuringUntapStep(entityId) &&
                newState.getEntity(entityId)?.has<ExertedComponent>() != true
        }

        val choices = untapTypeChoices(newState, cardRegistry, predicateEvaluator, untappingTeam, permanentsNotRestricted)
        return finishUntap(newState, untappingTeam, permanentsNotRestricted, choices, events)
    }

    fun resumeUntapType(state: GameState, frame: UntapTypeContinuation, response: DecisionResponse): ExecutionResult {
        val choice = frame.remaining.first()
        if (response !is OptionChosenResponse || response.optionIndex !in choice.types.indices) {
            return ExecutionResult.error(state, "Choose an available permanent type")
        }
        val type = choice.types[response.optionIndex]
        val projected = state.projectedState
        val blocked = choice.matching.filterNotTo(hashSetOf()) { projected.hasType(it, type.name) }
        return finishUntap(state, frame.untappingTeam, frame.candidates.filterNot { it in blocked },
            frame.remaining.drop(1), mutableListOf())
    }

    private fun finishUntap(
        state: GameState,
        untappingTeam: Set<EntityId>,
        permanentsNotRestricted: List<EntityId>,
        choices: List<UntapTypeChoice>,
        events: MutableList<GameEvent>,
    ): ExecutionResult {
        val activePlayer = state.activePlayerId ?: return ExecutionResult.error(state, "No active player")
        // A choice that can no longer hold anything back isn't worth asking about.
        val pending = choices.filter { choice -> choice.matching.any { it in permanentsNotRestricted } }
        if (pending.isNotEmpty()) {
            val choice = pending.first()
            val sourceName = state.getEntity(choice.source)?.get<CardComponent>()?.name
            val options = choice.types.map { it.displayName }
            return state.suspendForDecision(
                question = { id -> ChooseOptionDecision(id, choice.player, "Choose which permanent type can untap",
                    DecisionContext(choice.source, sourceName, DecisionPhase.STATE_BASED), options, defaultSearch = options.first()) },
                answer = UntapTypeContinuation(pending, permanentsNotRestricted, untappingTeam),
                events = events,
            )
        }
        var newState = state
        val projected = state.projectedState
        val activeTeam = state.sharedTurnTeam(activePlayer).toSet()
        val stepHappens = untappingTeam.isNotEmpty()

        // Freeze restrictions before the simultaneous untap: a tapped conditional source may
        // untap alongside everything else without retroactively restricting that same action.
        // A zero cap (Meekstone — "creatures with power 3 or greater don't untap") leaves the
        // player nothing to choose, so its permanents simply drop out of the untap like
        // DOESNT_UNTAP ones, and the remaining caps are recomputed over what is left. Caps read
        // the final projected state, so a filter on power sees every layer-7 modification.
        val allUntapLimits = untapLimitChoices(
            newState, cardRegistry, predicateEvaluator, permanentsNotRestricted
        )
        val keptTappedByZeroCap = allUntapLimits.filter { it.max == 0 }
            .flatMapTo(HashSet()) { it.matchingPermanents }
        val permanentsAfterCantUntap = permanentsNotRestricted.filter { it !in keptTappedByZeroCap }
        val untapLimits = if (keptTappedByZeroCap.isEmpty()) allUntapLimits else untapLimitChoices(
            newState, cardRegistry, predicateEvaluator, permanentsAfterCantUntap
        )

        // Check if any permanents have MAY_NOT_UNTAP keyword (e.g., Everglove Courier)
        val mayNotUntapPermanents = permanentsAfterCantUntap.filter { entityId ->
            projected.hasKeyword(entityId, AbilityFlag.MAY_NOT_UNTAP)
        }

        // Overlapping caps share kept permanents. A sum can exceed the whole option pool;
        // this lower bound stays reachable, and the resumer validates every cap separately.
        val forcedKeepCount = untapLimits.maxOfOrNull { it.matchingPermanents.size - it.max } ?: 0

        // Raise a single "keep tapped" decision when the player has any choice to make: optional
        // MAY_NOT_UNTAP permanents and/or a forced keep from an untap-count cap. The option pool is
        // the union of the optional permanents and every limit-constrained permanent.
        val choosablePermanents = (mayNotUntapPermanents + untapLimits.flatMap { it.matchingPermanents })
            .distinct()
        if (mayNotUntapPermanents.isNotEmpty() || forcedKeepCount > 0) {
            // Ask the player which permanents to keep tapped
            val decisionResult = decisionHandler.createCardSelectionDecision(
                state = newState,
                playerId = activePlayer,
                sourceId = null,
                sourceName = null,
                prompt = "Select permanents to keep tapped",
                options = choosablePermanents,
                minSelections = forcedKeepCount,
                maxSelections = choosablePermanents.size,
                ordered = false,
                phase = DecisionPhase.STATE_BASED,
                useTargetingUI = true,
                answer = UntapChoiceContinuation(
                    playerId = activePlayer,
                    allPermanentsToUntap = permanentsAfterCantUntap,
                    untapLimits = untapLimits,
                    untappingTeam = untappingTeam
                ),
            )



            return ExecutionResult.propagatePause(
                decisionResult.state,
                events + decisionResult.events
            )
        }

        // No MAY_NOT_UNTAP permanents — untap everything normally. Stun counters
        // replace each untap event per Rule 122.1d (handled by untapOrConsumeStun).
        for (entityId in permanentsAfterCantUntap) {
            val (afterUntap, untapEvents) = untapOrConsumeStun(newState, entityId, projected)
            newState = afterUntap
            events.addAll(untapEvents)
        }

        // Untap permanents for non-active players with UntapDuringOtherUntapSteps (e.g., Seedborn Muse)
        // or UntapFilteredDuringOtherUntapSteps (e.g., Ivorytusk Fortress).
        //
        // DOESNT_UNTAP is deliberately not consulted here: every such clause reads "doesn't untap
        // during its controller's (your) untap step", and this is another player's untap step
        // (Seedborn Muse / Unwinding Clock rulings — Rust Tick's artifact still untaps). The
        // stronger CANT_BECOME_UNTAPPED is enforced by untapOrConsumeStun itself.
        val projectedForSeedborn = newState.projectedState
        // Read through standingStaticResults so a static wrapped in a condition (Quest for
        // Renewal's "as long as there are four or more quest counters"), granted, held on an
        // emblem (Teferi, Who Slows the Sunset), or lost with all abilities is read correctly.
        val untapAllControllers = if (stepHappens) {
            standingStaticResults(newState, cardRegistry, predicateEvaluator, UntapDuringOtherUntapSteps::class) { ability, _, controller ->
                controller.takeIf { actsInStepOf(newState, ability.duringStepsOf, controller, activePlayer) }
            }.toSet()
        } else emptySet()
        val filteredUntaps = if (stepHappens) {
            standingStaticResults(newState, cardRegistry, predicateEvaluator, UntapFilteredDuringOtherUntapSteps::class) { ability, source, controller ->
                ability.filter to PredicateContext(controllerId = controller, sourceId = source)
            }
        } else emptyList()
        for (playerId in if (stepHappens) newState.turnOrder else emptyList()) {
            if (playerId in activeTeam) continue // active team already untapped above (CR 805.4)

            val untapAll = playerId in untapAllControllers
            val filteredUntapFilters = filteredUntaps.filter { (_, context) -> context.controllerId == playerId }
            val selfUntapIds = mutableListOf<EntityId>()

            for (permanentId in projectedForSeedborn.getBattlefieldControlledBy(playerId)) {
                // Read off projected statics (not the printed script), so one granted by an Aura
                // (Urban Burgeoning's enchanted land) counts and one lost with all abilities doesn't.
                if (projectedForSeedborn.getStaticAbilities(permanentId).any { it is UntapSelfDuringOtherUntapSteps }) {
                    selfUntapIds.add(permanentId)
                }
            }

            if (untapAll) {
                val tappedPermanents = newState.entities.filter { (entityId, container) ->
                    projectedForSeedborn.getController(entityId) == playerId &&
                        container.has<TappedComponent>()
                }.keys
                for (entityId in tappedPermanents) {
                    // Another player's untap step (Seedborn Muse, etc.) — the
                    // "during your untap step" counter-removal replacement is not
                    // active here, so pass projected = null.
                    val (afterUntap, untapEvents) = untapOrConsumeStun(newState, entityId)
                    newState = afterUntap
                    events.addAll(untapEvents)
                }
            } else if (filteredUntapFilters.isNotEmpty()) {
                val alreadyUntapped = mutableSetOf<EntityId>()
                for ((filter, context) in filteredUntapFilters) {
                    val tappedPermanents = newState.entities.filter { (entityId, container) ->
                        entityId !in alreadyUntapped &&
                            projectedForSeedborn.getController(entityId) == playerId &&
                            container.has<TappedComponent>() &&
                            predicateEvaluator.matches(newState, projectedForSeedborn, entityId, filter, context)
                    }.keys
                    for (entityId in tappedPermanents) {
                        val (afterUntap, untapEvents) = untapOrConsumeStun(newState, entityId)
                        newState = afterUntap
                        events.addAll(untapEvents)
                        alreadyUntapped.add(entityId)
                    }
                }
            }

            // Self-scoped untap (Bender's Waterskin — "Untap this artifact during each other
            // player's untap step"). Only the source permanent itself untaps. Guarded on
            // TappedComponent so it never double-processes a permanent the broad/filtered
            // branches above already untapped (avoids consuming a second stun counter).
            for (entityId in selfUntapIds) {
                val container = newState.getEntity(entityId) ?: continue
                if (!container.has<TappedComponent>()) continue
                val (afterUntap, untapEvents) = untapOrConsumeStun(newState, entityId)
                newState = afterUntap
                events.addAll(untapEvents)
            }
        }

        newState = returnDuringUntap(newState, untappingTeam, events)

        // Remove WhileSourceTapped floating effects whose source is no longer tapped
        newState = cleanupPhaseManager.cleanupWhileSourceTappedEffects(newState)

        // Remove summoning sickness from all creatures the active team controls (CR 805.4 — both
        // teammates' creatures lose summoning sickness on the team's turn; projected state).
        val projectedAfterUntap = newState.projectedState
        val creaturesToRefresh = newState.entities.filter { (entityId, container) ->
            projectedAfterUntap.getController(entityId) in activeTeam &&
                container.has<SummoningSicknessComponent>()
        }.keys

        for (entityId in creaturesToRefresh) {
            newState = newState.updateEntity(entityId) { it.without<SummoningSicknessComponent>() }
        }

        // Remove "entered this turn" tracking from all permanents
        val enteredThisTurn = newState.entities.filter { (_, container) ->
            container.has<EnteredThisTurnComponent>()
        }.keys
        for (entityId in enteredThisTurn) {
            newState = newState.updateEntity(entityId) { it.without<EnteredThisTurnComponent>() }
        }

        // Clear exert markers (CR 701.43a — "your next untap step") for every permanent the
        // active team controls, unconditionally: an exerted permanent that was already untapped
        // (or already had its untap replaced/skipped above) still has the marker expire here per
        // the 2024-06-07 ruling, having prevented nothing. Scoped to the active team, not every
        // permanent, since exert only ever refers to its controller's own next untap step — and
        // only members whose untap step actually happened: a skipped step leaves it waiting.
        val exertedForActiveTeam = newState.entities.filter { (entityId, container) ->
            container.has<ExertedComponent>() && projectedAfterUntap.getController(entityId) in untappingTeam
        }.keys
        for (entityId in exertedForActiveTeam) {
            newState = newState.updateEntity(entityId) { it.without<ExertedComponent>() }
        }

        // Wipe "put into a graveyard this turn" markers on every turn boundary so the
        // predicates (Abyssal Harvester — FDN; Samwise, Lobelia — LTR) match only cards
        // that arrived in a graveyard this turn, not last turn. Scans all entities (the
        // marker lives on graveyard cards, not battlefield permanents).
        val stampedThisTurn = newState.entities.filter { (_, container) ->
            container.has<com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent>()
        }.keys
        for (entityId in stampedThisTurn) {
            newState = newState.updateEntity(entityId) {
                it.without<com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent>()
            }
        }

        // CR 712.20 — a permanent the day/night change above turned into an "attach it to a player"
        // Aura face gets its player now, still inside the untap step: no one has priority and the
        // enchanted player's upkeep triggers must see the attachment. May pause for the choice;
        // every caller parks the rest of the turn beneath it.
        com.wingedsheep.engine.handlers.effects.permanent.attachments.TransformAttachToPlayer
            .settle(newState, cardRegistry, predicateEvaluator, events)?.let { return it }

        return ExecutionResult.success(newState, events)
    }

    /**
     * Add a lore counter to each Saga with a chapter ability that the active player controls (CR 715.3c).
     * This is a turn-based action that happens at the beginning of precombat main phase. In a
     * shared team turn (CR 805.4) the precombat main phase belongs to both heads, so each
     * teammate's Sagas advance; outside shared team turns the team is the active player alone.
     */
    fun addLoreCountersToSagas(state: GameState, activePlayer: EntityId): ExecutionResult {
        var newState = state
        val events = mutableListOf<GameEvent>()

        // Sagas the team *controls* (a stolen Saga advances on its controller's turn, not its
        // owner's); getBattlefield also skips phased-out Sagas, which don't exist.
        val team = state.sharedTurnTeam(activePlayer).toSet()
        val projected = state.projectedState
        val sagaIds = state.getBattlefield().filter { projected.getController(it) in team }
        for (entityId in sagaIds) {
            val container = newState.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val sagaComponent = container.get<SagaComponent>() ?: continue
            val chapters = SagaChapters.ofSaga(newState, entityId, cardRegistry)
            if (chapters.isEmpty()) continue

            // This entity is a Saga — add a lore counter and mark newly triggered chapters. The
            // lore counter is put on by a turn-based action (CR 715.3c): a placement, so the
            // placement replacements see it (Innkeeper's Talent), but not an effect's, so
            // Doubling Season's "if an effect would put" doesn't.
            val counters = container.get<CountersComponent>() ?: CountersComponent()
            // CR 715.3c — the Saga's controller puts the counter on it ("whenever you put a lore
            // counter on a Saga you control" sees it).
            val placerId = projected.getController(entityId)
            val added = com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers(
                newState, entityId, CounterType.LORE, 1, placerId = placerId,
                predicateEvaluator = predicateEvaluator, byEffect = false
            )
            if (added <= 0) continue
            val newLoreCount = counters.getCount(CounterType.LORE) + added

            // Determine which chapters this lore counter triggers
            var updatedSaga = sagaComponent
            for (chapter in chapters) {
                if (newLoreCount >= chapter.chapter && chapter.chapter !in sagaComponent.triggeredChapters) {
                    updatedSaga = updatedSaga.withChapterTriggered(chapter.chapter)
                }
            }

            newState = newState.updateEntity(entityId) { c ->
                c.with(counters.withAdded(CounterType.LORE, added))
                    .with(updatedSaga)
            }
            newState = com.wingedsheep.engine.handlers.effects.DamageUtils.markCounterOnControlledPermanent(newState, entityId, CounterType.LORE)
            events.add(CountersAddedEvent(entityId, CounterType.LORE, added, cardComponent.name, placedBy = placerId))
        }

        return ExecutionResult.success(newState, events)
    }
}
