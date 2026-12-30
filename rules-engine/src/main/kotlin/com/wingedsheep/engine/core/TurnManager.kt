package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.variants.VariantDeckService
import com.wingedsheep.engine.handlers.effects.copy.copyExpiryEvents
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.sdk.scripting.OptionalSkipTurnWith
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.engine.state.components.player.PendingExtraTurn
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.effects.AttractionService
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.combat.CombatManager
import com.wingedsheep.engine.mechanics.combat.rules.TappedBlockBypass
import com.wingedsheep.engine.mechanics.StateBasedActionChecker
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.combat.MustAttackDefendersThisTurnComponent
import com.wingedsheep.engine.state.components.combat.MustAttackNextTurnComponent
import com.wingedsheep.engine.state.components.combat.MustAttackPlayerComponent
import com.wingedsheep.engine.state.components.combat.MustAttackThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.engine.state.components.player.PlayerEffectRemoval
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.state.components.player.InAdditionalCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsAfterStepComponent
import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsComponent
import com.wingedsheep.engine.state.components.player.InAdditionalUpkeepStepComponent
import com.wingedsheep.engine.state.components.player.CleanupCheckPendingComponent
import com.wingedsheep.engine.state.components.player.UpkeepStepEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.InAdditionalBeginningPhaseComponent
import com.wingedsheep.engine.state.components.player.InsertedPhasesResumeComponent
import com.wingedsheep.engine.state.components.player.CombatPhaseEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.AnchoredAdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.MainPhasesEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.AdditionalEndStepsComponent
import com.wingedsheep.engine.state.components.player.InAdditionalEndStepComponent
import com.wingedsheep.engine.state.components.player.BendsThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LandsPlayedThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoExileThisTurnComponent
import com.wingedsheep.engine.state.components.player.EquipActivationsThisTurnComponent
import com.wingedsheep.engine.state.components.player.ExhaustAbilitiesActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LoyaltyAbilitiesActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaSpentOnSpellsThisTurnComponent
import com.wingedsheep.engine.state.components.player.LoseAtEndStepComponent
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnsTakenComponent
import com.wingedsheep.engine.state.components.player.SkipCombatPhasesComponent
import com.wingedsheep.engine.state.components.player.SkipNextCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.SkippingCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.SkippedTurnPartsComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.SkipNextUntapStepComponent
import com.wingedsheep.engine.state.components.player.EndTheTurnRequestedComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.HijackScope
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ReplacementEffectProcessor
import com.wingedsheep.sdk.scripting.Duration

/**
 * The last step of each phase an extra phase can be added after (CR 500.8): leaving one of these ends
 * its phase, so the extra-phase queue is drained there. The ending phase is absent — a phase added
 * during it would come after the turn's last phase.
 */
private val PHASE_ENDING_STEPS = setOf(Step.DRAW, Step.PRECOMBAT_MAIN, Step.END_COMBAT, Step.POSTCOMBAT_MAIN)

/**
 * Manages turn-based game flow: phases, steps, and turn transitions.
 *
 * The turn structure follows MTG rules:
 * - Beginning Phase: Untap, Upkeep, Draw
 * - Precombat Main Phase
 * - Combat Phase: Begin Combat, Declare Attackers, Declare Blockers, Combat Damage, End Combat
 * - Postcombat Main Phase
 * - Ending Phase: End Step, Cleanup
 *
 * Delegates domain-specific logic to:
 * - [BeginningPhaseManager] — untap, upkeep, saga lore counters
 * - [DrawPhaseManager] — draw step, draw replacement effects
 * - [CleanupPhaseManager] — cleanup step, end-of-turn expiration
 */
class TurnManager(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val combatManager: CombatManager,
    private val sbaChecker: StateBasedActionChecker,
    private val spellCounterer: SpellCounterer,
    private val effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    replacementProcessor: ReplacementEffectProcessor,
    private val decisionHandler: DecisionHandler = DecisionHandler()
) {

    val cleanupPhaseManager = CleanupPhaseManager(cardRegistry, decisionHandler, conditionEvaluator = zones.predicateEvaluator.conditions)
    val drawPhaseManager = DrawPhaseManager(cardRegistry, decisionHandler, effectExecutor, replacementProcessor, predicateEvaluator = zones.predicateEvaluator)
    val beginningPhaseManager = BeginningPhaseManager(cardRegistry, decisionHandler, cleanupPhaseManager, zones.predicateEvaluator, zones)

    // ── Delegate methods for external callers ──

    /** Draw cards for a player. Delegates to [DrawPhaseManager]. */
    fun drawCards(
        state: GameState,
        playerId: EntityId,
        count: Int,
        announce: Boolean = true
    ): ExecutionResult = drawPhaseManager.drawCards(state, playerId, count, announce)

    // ── Turn lifecycle ──

    /** Hand the face-up planes to the active player and offer the turn's first planar die roll. */
    internal fun startVariants(state: GameState): GameState = VariantDeckService.beginTurn(state, zones)

    /**
     * Start a new turn for a player.
     */
    fun startTurn(state: GameState, playerId: EntityId): ExecutionResult {
        // [GameState.turnNumber] counts player turns, so every turn that begins gets the next
        // number — a four-player pod's opening round is turns 1..4, and an extra turn (CR 500.7)
        // is a turn of its own. The game's *first* turn doesn't come through here (GameInitializer
        // seeds turnNumber = 1 directly), so this is only ever a transition into a later turn.
        //
        // This used to increment only for `turnOrder.first()`, making it a round counter. That made
        // `turnNumber + 1` mean "next round" rather than "next turn" for delayed triggers, and it
        // froze outright once the opening seat was eliminated — turnOrder keeps eliminated players,
        // so nothing ever matched the boundary again and a pod played on at a fixed turn number.
        val newTurnNumber = state.turnNumber + 1

        var newState = state.copy(
            activePlayerId = playerId,
            turnNumber = newTurnNumber,
            monarchAtTurnStart = state.monarch,
            initiativeAtTurnStart = state.initiative,
            roundNumber = nextRoundNumber(state, playerId),
            phase = Phase.BEGINNING,
            step = Step.UNTAP,
            priorityPlayerId = null, // No priority during untap
            priorityPassedBy = emptySet(),
            // The untap-step day/night check reads the previous turn's active side. Snapshot every
            // member's count before the per-turn counters are reset; shared-team-turn formats need
            // each teammate's individual count, while ordinary formats produce a singleton map.
            previousTurnActivePlayerId = state.activePlayerId,
            previousTurnActiveTeamSpellCounts = state.activePlayerId
                ?.let(state::sharedTurnTeam)
                .orEmpty()
                .associateWith { state.playerSpellsCastThisTurn[it] ?: 0 },
            // Old werewolves' "spells cast last turn" counts every player's spells, not just the
            // active side's — keep the whole per-player map as well.
            previousTurnSpellCountsByPlayer = state.playerSpellsCastThisTurn,
            spellsCastThisTurn = 0,
            playerSpellsCastThisTurn = emptyMap(),
            spellsCastThisTurnByPlayer = emptyMap(),
            dieResultsThisTurn = emptyMap(),
            planarRollsThisTurn = emptyMap(),
            usedDieModifiers = emptySet(),
            attractionsVisitedThisTurn = emptyMap(),
            guessesOrPilesThisTurn = emptySet(),
            pendingSpellCopies = emptyList(),
            pendingNextSpellRiders = emptyList(),
            // "Next spell this turn has affinity" riders are turn-scoped — an unused grant (you
            // attacked with Don & Raph but cast no matching spell) must not leak into a later turn.
            pendingNextSpellAffinities = emptyList(),
            // "The next spell you cast this turn has improvise" riders (Archway of Innovation) too.
            pendingNextSpellKeywords = emptyList(),
            // "The next matching spell you cast this turn can be cast without paying its mana cost"
            // riders (World War Hulk I) are turn-scoped too — an unused free cast must not leak
            // into a later turn.
            pendingFreeCastSpells = emptyList(),
            // "The next time you cast … this turn, put that card into your hand instead" riders
            // (Soulfire Grand Master) are turn-scoped as well.
            pendingNextSpellResolveDestinations = emptyList(),
            // "For one spell this turn, … mana of any type" riders (North Star) likewise.
            pendingAnyManaTypeSpells = emptyList(),
            // "Spells you cast this turn cost {N} less" discounts (Will / Rowan, Scion of …) end
            // with the turn that installed them; "until your next turn" ones (Ral, Leyline
            // Prodigy) survive and expire after their controller's next untap step.
            spellCostModifiers = state.spellCostModifiers.filter { it.duration != Duration.EndOfTurn },
            spellWarpedThisTurn = false,
            damageCantBePreventedThisTurn = false,
            restrictBlockingToSectorThisTurn = false,
            untargetableThroughTurn = state.untargetableThroughTurn.filterValues { it >= newTurnNumber },
            untapStepSkippedThisTurn = false,
            isExtraTurn = false,
            lastRegularTurnPlayerId = null,
            // Kang the Conqueror's "during that turn, power-up abilities can't be activated" is
            // stamped against a future turn number, so it is *not* cleared at the boundary — only
            // stamps for turns that have already passed are dropped.
            powerUpRestrictedTurns = state.powerUpRestrictedTurns.filter { it >= newTurnNumber }.toSet(),
            nonlandPermanentLeftBattlefieldThisTurn = false,
            permanentsSacrificedThisTurn = 0,
            playersWhoCommittedCrimeThisTurn = emptySet(),
            specialActionsThisTurn = emptyMap(),
            playersDealtNoncombatDamageLastTurn = state.playersDealtNoncombatDamageThisTurn,
            playersDealtNoncombatDamageThisTurn = emptySet(),
            playersWithPermanentDealtExcessDamageThisTurn = emptySet(),
            // "Since your last turn" ends with the outgoing active player's (or team's) own turn;
            // everyone else keeps accumulating across this boundary.
            playersDealtCombatDamageSinceTheirLastTurn = state.playersDealtCombatDamageSinceTheirLastTurn -
                state.activePlayerId?.let(state::sharedTurnTeam).orEmpty(),
            lastCastSpellColors = null,
            lastCardDrawnThisTurnByPlayer = emptyMap(),
            regenerationsThisTurn = emptyList(),
            drawStepStartDrawCountByPlayer = emptyMap(),
            departedSpells = emptyMap(),
            priorDepartedSpells = emptyMap(),
            departedAbilities = emptyMap(),
            // Safety net mirroring CleanupPhaseManager.cleanupEndOfTurn: any end-of-turn /
            // end-of-combat counter-placement modifier still lingering at a turn boundary is
            // dropped. Longer-lived durations (UntilYourNextTurn, Permanent) survive.
            activeCounterPlacementModifiers = state.activeCounterPlacementModifiers.filter { modifier ->
                modifier.duration !is Duration.EndOfTurn &&
                    modifier.duration !is Duration.EndOfCombat
            }
        )

        // "Drawn this turn" stamps (Sylvan Library) end with the turn they were drawn in. Cleared
        // here rather than in the untap step, which a "may choose not to untap" prompt can pause.
        val drawnStamped = newState.entities.filter { (_, container) ->
            container.has<com.wingedsheep.engine.state.components.identity.DrawnThisTurnComponent>()
        }.keys
        for (entityId in drawnStamped) {
            newState = newState.updateEntity(entityId) {
                it.without<com.wingedsheep.engine.state.components.identity.DrawnThisTurnComponent>()
            }
        }

        // Reset cards-drawn-this-turn count for ALL players (not just active player)
        // because "each turn" means every turn transition resets the count
        for (pid in state.turnOrder) {
            newState = newState.updateEntity(pid) { container ->
                val drawn = container.get<CardsDrawnThisTurnComponent>()?.count ?: 0
                container.with(CardsDrawnThisTurnComponent(lastTurnCount = drawn))
                    .with(CardsPutIntoExileThisTurnComponent(count = 0))
                    .with(ManaSpentOnSpellsThisTurnComponent(totalSpent = 0))
                    .with(EquipActivationsThisTurnComponent(count = 0))
                    // Exhaust activations reset each turn (Elvish Refueler's "you haven't
                    // activated an exhaust ability this turn" gate).
                    .with(ExhaustAbilitiesActivatedThisTurnComponent(count = 0))
                    // Permanents whose abilities were activated reset each turn (Tezzeret, Betrayer
                    // of Flesh's "first activated ability of an artifact you activate each turn").
                    .without<com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent>()
                    // Loyalty activations reset each turn (Kiora of Salt and Sand's gate).
                    .with(LoyaltyAbilitiesActivatedThisTurnComponent(count = 0))
                    // Dilemmas faced reset each turn (Captain Benjamin Sisko, The Caretaker).
                    .with(com.wingedsheep.engine.state.components.player.DilemmasFacedThisTurnComponent(count = 0))
                    // Cards discarded this turn reset for every player (Mayhem gate + Green Goblin count).
                    .with(CardsDiscardedThisTurnComponent(cardIds = emptyList()))
                    // Lands played this turn (with zone-of-origin) reset (Spider-Man 2099).
                    .with(LandsPlayedThisTurnComponent(fromZones = emptyList()))
                    // Ventures this turn reset (Keen-Eared Sentry's per-turn venture cap).
                    .without<com.wingedsheep.engine.state.components.player.VenturesThisTurnComponent>()
                    // Distinct bends reset each turn for every player ("this turn" is per game-turn).
                    .with(BendsThisTurnComponent(types = emptySet()))
            }
        }

        // "During their last turn" (Arboria): the outgoing active side's own turn ends here, so roll
        // what each of them did into their last-turn record. Everyone else keeps the record of their
        // own last turn across this boundary; the this-turn put count then restarts for all.
        val outgoingSide = state.activePlayerId?.let(state::sharedTurnTeam).orEmpty()
        for (pid in state.turnOrder) {
            newState = newState.updateEntity(pid) { container ->
                val withRecord = if (pid in outgoingSide) container.with(
                    com.wingedsheep.engine.state.components.player.LastTurnActivityComponent(
                        spellsCast = state.playerSpellsCastThisTurn[pid] ?: 0,
                        nontokenPermanentsPutOntoBattlefield = container
                            .get<com.wingedsheep.engine.state.components.player.NontokenPermanentsPutOntoBattlefieldThisTurnComponent>()
                            ?.count ?: 0,
                        endedOnTurn = state.turnNumber
                    )
                ) else container
                withRecord.without<com.wingedsheep.engine.state.components.player.NontokenPermanentsPutOntoBattlefieldThisTurnComponent>()
            }
        }

        // "Entered since your last turn ended" (Premature Burial): the outgoing turn's entries keep
        // their turn number once the next untap step clears the entered-this-turn marker.
        for ((entityId, container) in state.entities) {
            if (!container.has<com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent>()) continue
            newState = newState.updateEntity(entityId) {
                it.with(com.wingedsheep.engine.state.components.battlefield.EnteredOnTurnComponent(state.turnNumber))
            }
        }

        // Increment the turn-taken counter for every player on the active team. CR 500.11 / 614.10a
        // make a skipped turn "proceed past as though it didn't exist", so a skipped turn should not
        // count — the increment lives here, downstream of the SkipNextTurn consumption path. In a
        // shared team turn (CR 805.4) both teammates are taking the turn, so both counters advance;
        // in a non-team game (and in Team vs. Team, CR 808.4) this is just the active player.
        for (member in newState.sharedTurnTeam(playerId)) {
            newState = newState.updateEntity(member) { container ->
                val prev = container.get<PlayerTurnsTakenComponent>() ?: PlayerTurnsTakenComponent()
                container.with(prev.increment())
            }
        }

        // Activate MustAttackPlayerComponent if present (Taunt effect)
        val mustAttack = newState.getEntity(playerId)?.get<MustAttackPlayerComponent>()
        if (mustAttack != null && !mustAttack.activeThisTurn) {
            newState = newState.updateEntity(playerId) { container ->
                container.with(mustAttack.copy(activeThisTurn = true))
            }
        }

        newState = startVariants(newState)
        val events = mutableListOf<GameEvent>(TurnChangedEvent(newState.turnNumber, playerId))

        // Activate a Mindslaver-style *turn*-scoped hijack scheduled on this player. Per Scryfall
        // ruling, a scheduled hijack waits through any skipped turns and engages on the next turn
        // the affected player actually takes. Combat-phase-scoped hijacks (Secret of Bloodbending)
        // are ignored here — they engage at beginning of combat (see advanceStep) instead.
        // The turn is the whole active team's in a shared team turn (CR 805.4), and a hijack
        // controls the team (CR 805.8), so every member's scheduled hijack engages — the second
        // head is never `playerId` here, and reading only that seat left them un-hijacked.
        for (member in newState.sharedTurnTeam(playerId)) {
            val scheduledHijack = newState.getEntity(member)?.get<PlayerTurnHijackedComponent>() ?: continue
            if (scheduledHijack.state == PlayerTurnHijackedComponent.HijackState.SCHEDULED &&
                scheduledHijack.scope == HijackScope.NextTurn
            ) {
                newState = newState.updateEntity(member) { container ->
                    container.with(
                        scheduledHijack.copy(state = PlayerTurnHijackedComponent.HijackState.ACTIVE)
                    )
                }
                events += TurnHijackedEvent(
                    controllerId = scheduledHijack.controllerId,
                    hijackedPlayerId = member,
                    sourceId = member,
                    sourceName = "Hijack engaged"
                )
            }
        }

        // The first step starts here, bypassing advanceStep. A play window lasting until the
        // player's next turn (Three Wishes) must close even when that turn skips untapping.
        newState = cleanupPhaseManager.expireStepKeyedPermissions(newState, Step.UNTAP)
        return ExecutionResult.success(ControlHistory.beginTurn(newState), events)
    }

    /**
     * The display-only [GameState.roundNumber] for a turn [next] is about to begin. A new round
     * starts when the turn wraps back around [GameState.turnOrder] — the incoming seat sits at or
     * before the outgoing one. Comparing seats rather than watching for `turnOrder.first()` keeps
     * it advancing after the opening seat is eliminated, and an extra turn for the same player
     * (CR 500.7) stays in the round it was taken in.
     */
    private fun nextRoundNumber(state: GameState, next: EntityId): Int {
        val previous = state.activePlayerId ?: return state.roundNumber + 1
        if (previous == next) return state.roundNumber
        val prevSeat = state.turnOrder.indexOf(previous)
        val nextSeat = state.turnOrder.indexOf(next)
        return if (prevSeat < 0 || nextSeat <= prevSeat) state.roundNumber + 1 else state.roundNumber
    }

    /**
     * Pop the next entry from the active player's [AdditionalPhasesComponent] queue (CR 500.8) and
     * redirect the turn into that phase, or return `null` if the queue is empty. Called as any phase
     * ends, so a phase is inserted directly after the phase that created it ("after this phase"). A
     * COMBAT entry re-enters the combat phase at its begin-combat step and sets
     * [InAdditionalCombatPhaseComponent]; a MAIN entry re-enters a fresh postcombat main phase and
     * clears that marker. The first phase of a chain records the ended step as the
     * [InsertedPhasesResumeComponent] anchor, where the natural turn resumes once the queue is
     * exhausted. The active player gets priority in the new phase.
     */
    private fun drainAdditionalPhase(state: GameState, activePlayer: EntityId): ExecutionResult? {
        var current = state
        // True once an entry has been drained *and skipped*: the queue has been mutated, so the
        // caller's own `state` is stale and returning null (its "nothing drained" signal) would
        // silently lose the consumption.
        var skippedAnEntry = false

        while (true) {
            val queued = current.getEntity(activePlayer)
                ?.get<AdditionalPhasesComponent>()?.phases.orEmpty()
            val next = queued.firstOrNull()
                ?: return if (skippedAnEntry) advanceStepFromEndedStep(current) else null
            val remaining = queued.drop(1)

            var redirectedState = if (remaining.isEmpty()) {
                current.updateEntity(activePlayer) { it.without<AdditionalPhasesComponent>() }
            } else {
                current.updateEntity(activePlayer) { it.with(AdditionalPhasesComponent(remaining)) }
            }

            val (step, phase) = when (next.kind) {
                ExtraPhaseKind.COMBAT -> Step.BEGIN_COMBAT to Phase.COMBAT
                ExtraPhaseKind.MAIN -> Step.POSTCOMBAT_MAIN to Phase.POSTCOMBAT_MAIN
                ExtraPhaseKind.BEGINNING -> Step.UNTAP to Phase.BEGINNING
            }

            // CR 500.11 — an inserted phase whose kind the active player is skipping every
            // instance of this turn (Fatespinner) is proceeded past as though it didn't exist.
            // The queue entry is still consumed: the phase *was* created, it just never happens,
            // and the next queued entry takes its place. Without this the natural combat phase
            // would be skipped while an Aggravated Assault combat phase sailed through.
            // A "skip all combat phases of your next turn" marker (False Peace) skips an inserted
            // combat too; it stays for the natural combat phase, which consumes it.
            val skipped = skipsTurnPart(current, step, activePlayer) ||
                (next.kind == ExtraPhaseKind.COMBAT &&
                    current.getEntity(activePlayer)?.has<SkipCombatPhasesComponent>() == true)
            // "Skips their next combat phase" (Stonehorn Dignitary) is satisfied by an inserted
            // combat phase as well, provided nothing else already skips it.
            if (!skipped && next.kind == ExtraPhaseKind.COMBAT && hasNextCombatSkip(current, activePlayer)) {
                current = consumeNextCombatSkip(redirectedState, activePlayer)
                skippedAnEntry = true
                continue
            }
            if (skipped) {
                current = redirectedState
                skippedAnEntry = true
                continue
            }

            val events = mutableListOf<GameEvent>()

            // A combat phase that ends here is over, whatever phase follows — even another combat
            // phase (CR 511.3): remove every creature from combat and end "until end of combat"
            // effects, as entering the natural postcombat main phase does.
            if (current.step == Step.END_COMBAT) {
                val closed = closeCombatPhase(redirectedState)
                if (closed.outcome !is Outcome.Done) return closed
                redirectedState = closed.newState
                events.addAll(closed.events)
            }

            redirectedState = redirectedState.updateEntity(activePlayer) { container ->
                val cleared = container.without<InAdditionalCombatPhaseComponent>()
                    .without<InAdditionalBeginningPhaseComponent>()
                // Leaving a natural phase starts a chain: remember where the turn picks up again.
                // Leaving an inserted phase keeps the chain's anchor.
                val left = if (cleared.has<InsertedPhasesResumeComponent>()) cleared
                    else cleared.with(InsertedPhasesResumeComponent(anchor = state.step))
                when (next.kind) {
                    // Copy the entry's attacker restriction onto the marker so the declare-attackers
                    // legality check (AdditionalCombatPhaseAttackerRule) can enforce it for the
                    // duration of this inserted phase. `null` yields an ordinary unrestricted combat.
                    ExtraPhaseKind.COMBAT -> left.with(InAdditionalCombatPhaseComponent(next.attackerRestriction))
                    ExtraPhaseKind.MAIN -> left
                    ExtraPhaseKind.BEGINNING -> left.with(InAdditionalBeginningPhaseComponent)
                }
            }

            redirectedState = redirectedState.copy(step = step, phase = phase, priorityPassedBy = emptySet())
            events += PhaseChangedEvent(phase)
            if (step != Step.UNTAP || untapStepSkippers(redirectedState, activePlayer).size < redirectedState.sharedTurnTeam(activePlayer).size) {
                events += StepChangedEvent(step)
            }

            if (next.kind == ExtraPhaseKind.COMBAT) {
                // "At the beginning of that combat, …" (Moraug): the rider joins the delayed
                // triggers only now, so the beginning-of-combat step this redirect starts is the
                // one that fires and consumes it — never the natural combat or another added one.
                next.beginningTrigger?.let { redirectedState = redirectedState.addDelayedTrigger(it) }
                redirectedState = engageScheduledCombatHijacks(redirectedState, activePlayer, events)
            }
            if (next.kind == ExtraPhaseKind.BEGINNING) {
                return runInsertedUntapStep(redirectedState.copy(priorityPlayerId = null), activePlayer, events)
            }
            return ExecutionResult.success(redirectedState.withPriority(activePlayer), events)
        }
    }

    /**
     * The untap step of an inserted beginning phase ([ExtraPhaseKind.BEGINNING]). It is a real untap
     * step — permanents phase and untap, "doesn't untap during its controller's next untap step"
     * effects are satisfied by it — but not a new turn, so "until your next turn" effects stay. No
     * player gets priority; the game moves straight on to the upkeep step.
     */
    private fun runInsertedUntapStep(
        state: GameState,
        activePlayer: EntityId,
        events: List<GameEvent>
    ): ExecutionResult {
        val skippers = untapStepSkippers(state, activePlayer)
        val pendingSkips = pendingUntapSkipsToConsume(state, activePlayer, skippers)
        val untapResult = beginningPhaseManager.performUntapStep(
            cleanupPhaseManager.expireAffectedControllersNextUntapEffects(state, activePlayer, skippers, beforeUntap = true)
        )
        if (untapResult.error != null) return untapResult
        fun afterUntap(s: GameState) = consumeUntapStepSkips(
            cleanupPhaseManager.expireAffectedControllersNextUntapEffects(s, activePlayer, skippers),
            pendingSkips
        )
        if (untapResult.outcome is Outcome.Paused) {
            val consumed = untapResult.copy(state = afterUntap(untapResult.state))
            return parkRestOfTurn(consumed, state, AdvanceStepContinuation, events + untapResult.events)
        }
        val afterUntapStep = advanceStep(afterUntap(untapResult.newState))
        return afterUntapStep.copy(events = events + untapResult.events + afterUntapStep.events)
    }

    /**
     * The combat phase has ended: remove every creature from combat and drop "this combat" delayed
     * triggers (Goblin Flotilla). Deferred from the end of combat step so end-of-combat abilities
     * resolve while their attacking targets are still legal.
     */
    private fun closeCombatPhase(state: GameState, combatPhaseRan: Boolean = true): ExecutionResult {
        val endCombatResult = combatManager.endCombat(state, combatPhaseRan)
        if (endCombatResult.outcome !is Outcome.Done) return endCombatResult
        val newState = endCombatResult.newState.copy(
            delayedTriggers = endCombatResult.newState.delayedTriggers.filter {
                it.expiry !is com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry.EndOfCombat
            }
        )
        return ExecutionResult.success(newState, endCombatResult.events)
    }

    /**
     * Engage a combat-phase-scoped hijack (Secret of Bloodbending) scheduled on the active player as
     * a combat phase — natural or inserted — begins: input authority moves to the hijacker for the
     * duration of this phase. A hijack scheduled while combat was skipped stays SCHEDULED and waits
     * for a combat phase they actually reach. Every member of the active team — a combat hijack
     * controls the team (CR 805.8).
     */
    private fun engageScheduledCombatHijacks(
        state: GameState,
        activePlayer: EntityId,
        events: MutableList<GameEvent>
    ): GameState {
        var newState = state
        for (member in newState.sharedTurnTeam(activePlayer)) {
            val combatHijack = newState.getEntity(member)?.get<PlayerTurnHijackedComponent>() ?: continue
            if (combatHijack.state == PlayerTurnHijackedComponent.HijackState.SCHEDULED &&
                combatHijack.scope == HijackScope.NextCombatPhase
            ) {
                newState = newState.updateEntity(member) { container ->
                    container.with(combatHijack.copy(state = PlayerTurnHijackedComponent.HijackState.ACTIVE))
                }
                events.add(
                    TurnHijackedEvent(
                        controllerId = combatHijack.controllerId,
                        hijackedPlayerId = member,
                        sourceId = member,
                        sourceName = "Combat hijack engaged"
                    )
                )
            }
        }
        return newState
    }

    /**
     * Leave the last inserted phase of a chain: the turn continues as though [anchor] — the natural
     * phase the chain was added after — had just ended (CR 500.8), so an extra combat added during the
     * precombat main phase is followed by the natural combat phase and never by an unwanted main phase.
     * An inserted combat phase ending here is closed first. Every combat phase of the chain is then
     * closed — the natural one was closed as the chain began — so resuming after an end-of-combat
     * anchor enters the postcombat main phase without closing combat again.
     */
    private fun resumeAfterInsertedPhases(state: GameState, activePlayer: EntityId, anchor: Step): ExecutionResult {
        val events = mutableListOf<GameEvent>()
        var resumed = state
        if (state.step == Step.END_COMBAT) {
            val closed = closeCombatPhase(resumed)
            if (closed.outcome !is Outcome.Done) return closed
            resumed = closed.newState
            events.addAll(closed.events)
        }
        resumed = resumed
            .updateEntity(activePlayer) {
                it.without<InAdditionalCombatPhaseComponent>()
                    .without<InAdditionalBeginningPhaseComponent>()
                    .without<InsertedPhasesResumeComponent>()
            }
            .copy(step = anchor, phase = anchor.phase)
        val onward = advanceStepFromEndedStep(resumed, combatAlreadyClosed = anchor == Step.END_COMBAT)
        return onward.copy(events = events + onward.events)
    }

    /**
     * Advance to the next step.
     * Handles automatic step-based actions and turn transitions.
     */
    fun advanceStep(state: GameState): ExecutionResult {
        // CR 500.5 / 703.4q: as the ending step or phase closes, each player's unspent mana empties
        // (a turn-based action). This is the general per-step/phase emptying — the same action
        // end-of-turn cleanup performs — applying the Upwelling / Ozai / Last Agni Kai statics.
        // Firebending (END_OF_COMBAT) mana is preserved and handled by CombatManager.endCombat;
        // KEPT_UNTIL_END_OF_TURN mana is preserved until end-of-turn cleanup.
        val events = mutableListOf<GameEvent>()
        val advanced = advanceStepFromEndedStep(releaseAnchoredPhases(cleanupPhaseManager.emptyManaPools(state, events)))
        return if (events.isEmpty()) advanced else advanced.copy(events = events + advanced.events)
    }

    /**
     * A main phase that actually happened is ending (CR 505.1a — precombat or postcombat, natural or
     * inserted): count it, and release the extra phases held for "after the Nth main phase this
     * turn" (World at War) into the [AdditionalPhasesComponent] queue so the drain below inserts them
     * directly after this phase (CR 500.8). Released and freshly queued entries merge most recently
     * created first; one creation keeps its own order. Only [advanceStep] calls this — a resume
     * re-entering an anchor step is not a main phase ending again.
     */
    private fun releaseAnchoredPhases(state: GameState): GameState {
        val combat = state.step == Step.END_COMBAT
        if (!combat && state.step != Step.PRECOMBAT_MAIN && state.step != Step.POSTCOMBAT_MAIN) return state
        val activePlayer = state.activePlayerId ?: return state
        if (skipsTurnPart(state, state.step, activePlayer)) return state
        val player = state.getEntity(activePlayer) ?: return state
        if (combat && !player.has<AnchoredAdditionalPhasesComponent>()) return state
        val ended = if (combat) null else (player.get<MainPhasesEndedThisTurnComponent>()?.count ?: 0) + 1
        val held = player.get<AnchoredAdditionalPhasesComponent>()?.entries.orEmpty()
        val (released, kept) = held.partition { it.mainPhaseOrdinal == ended }
        return state.updateEntity(activePlayer) { container ->
            var c = if (ended == null) container else container.with(MainPhasesEndedThisTurnComponent(ended))
            c = if (kept.isEmpty()) c.without<AnchoredAdditionalPhasesComponent>()
                else c.with(AnchoredAdditionalPhasesComponent(kept))
            if (released.isNotEmpty()) {
                val queued = c.get<AdditionalPhasesComponent>()?.phases.orEmpty()
                val merged = (queued + released.map { it.phase }).sortedByDescending { it.createdAt }
                c = c.with(AdditionalPhasesComponent(merged))
            }
            c
        }
    }

    /**
     * True when [step] belongs to a part of the turn [playerId] is skipping every instance of this
     * turn (`SkippedTurnPartsComponent`, written by a this-turn `SkipStepOrPhaseEffect`).
     *
     * One [com.wingedsheep.sdk.core.TurnPart] can cover several steps, which is the point: naming
     * `COMBAT_PHASE` skips all five combat steps one after another as this is consulted per step,
     * and `MAIN_PHASE` skips both main phases (CR 505.1).
     */
    /**
     * Whether [playerId]'s turn skips [step]. CR 805.8 — in a shared team turn a step one teammate
     * is made to skip is skipped by the team, so the marker is read off every member of the active
     * team; outside shared team turns [GameState.sharedTurnTeam] is just the player.
     */
    private fun skipsTurnPart(state: GameState, step: Step, playerId: EntityId): Boolean =
        state.sharedTurnTeam(playerId).any { member ->
            val entity = state.getEntity(member)
            entity?.get<SkippedTurnPartsComponent>()?.parts?.any { it.covers(step) } == true ||
                (step.phase == Phase.COMBAT && entity?.has<SkippingCombatPhaseComponent>() == true)
        }

    /**
     * Whether an upkeep step of [playerId]'s turn, natural or additional, is skipped if it would
     * begin now: a this-turn skip, or a standing one (Gibbering Descent) on any member of the active
     * team. Asked only as an upkeep step would begin — once it has begun it can't be skipped
     * (CR 614.10), however the standing skip's condition changes during it.
     */
    private fun skipsUpkeepStep(state: GameState, playerId: EntityId): Boolean =
        skipsTurnPart(state, Step.UPKEEP, playerId) || state.sharedTurnTeam(playerId).any {
            hasStandingSkip(state, cardRegistry, zones.predicateEvaluator, it, TurnPart.UPKEEP_STEP)
        }

    /** True when a member of [playerId]'s (shared-turn) team has a pending "skip your next combat phase". */
    private fun hasNextCombatSkip(state: GameState, playerId: EntityId): Boolean =
        state.sharedTurnTeam(playerId).any { member ->
            val entity = state.getEntity(member)
            entity?.has<SkipNextCombatPhaseComponent>() == true ||
                (entity?.get<SkippedTurnPartsComponent>()?.nextCombatPhases ?: 0) > 0
        }

    /**
     * Use up one pending [SkipNextCombatPhaseComponent] from [playerId]'s team. A player's skip is
     * their team's (CR 805.8) and each skip effect is satisfied by one skipped occurrence
     * (CR 614.10a), so two teammates' pending skips skip the team's next two combat phases. The
     * skips aren't told apart by the effect that made them, so a single effect arming both
     * teammates would cost the team two phases rather than one; no card does that today.
     */
    private fun consumeNextCombatSkip(state: GameState, playerId: EntityId): GameState {
        val team = state.sharedTurnTeam(playerId)
        // Spend a skip that expires this turn before one that can wait for a later turn.
        for (member in team) {
            val skips = state.getEntity(member)?.get<SkippedTurnPartsComponent>() ?: continue
            if (skips.nextCombatPhases == 0) continue
            return state.updateEntity(member) {
                if (skips.nextCombatPhases == 1 && skips.parts.isEmpty()) it.without<SkippedTurnPartsComponent>()
                else it.with(skips.copy(nextCombatPhases = skips.nextCombatPhases - 1))
            }
        }
        val member = team.firstOrNull { state.getEntity(it)?.has<SkipNextCombatPhaseComponent>() == true } ?: return state
        val pending = requireNotNull(state.getEntity(member)?.get<SkipNextCombatPhaseComponent>())
        return state.updateEntity(member) {
            if (pending.phases > 1) it.with(SkipNextCombatPhaseComponent(pending.phases - 1))
            else it.without<SkipNextCombatPhaseComponent>()
        }
    }

    /** The skipped natural combat phase is over: drop its [SkippingCombatPhaseComponent]. */
    private fun endCombatPhaseSkip(state: GameState, activePlayer: EntityId): GameState =
        if (state.getEntity(activePlayer)?.has<SkippingCombatPhaseComponent>() == true) {
            state.updateEntity(activePlayer) { it.without<SkippingCombatPhaseComponent>() }
        } else state

    /**
     * @param combatAlreadyClosed The combat phase that just ended was already closed (resuming after
     *   a chain of inserted phases anchored at the end of combat), so entering the postcombat main
     *   phase must not close it a second time.
     */
    private fun advanceStepFromEndedStep(
        incomingState: GameState,
        combatAlreadyClosed: Boolean = false
    ): ExecutionResult {
        val currentStep = incomingState.step
        val activePlayer = incomingState.activePlayerId
            ?: return ExecutionResult.error(incomingState, "No active player")

        // End a combat-phase-scoped hijack (Secret of Bloodbending) as its combat phase closes:
        // the affected player is leaving their end-of-combat step, so input authority reverts.
        // Done here (rather than on entry to postcombat main) so it also fires when an *additional*
        // combat phase follows — "their next combat phase" is a single phase, never the extra ones.
        var state = incomingState
        if (currentStep == Step.END_COMBAT) {
            // A combat phase that actually happened is over: later combat phases this turn are not
            // its first (IsFirstCombatPhaseOfTurn), and attackers have been declared.
            if (!skipsTurnPart(state, Step.END_COMBAT, activePlayer)) {
                state = state.updateEntity(activePlayer) { it.with(CombatPhaseEndedThisTurnComponent) }
            }
            // Every member of the active team — a combat hijack controls the team (CR 805.8).
            for (member in state.sharedTurnTeam(activePlayer)) {
                val combatHijack = state.getEntity(member)?.get<PlayerTurnHijackedComponent>()
                if (combatHijack != null &&
                    combatHijack.state == PlayerTurnHijackedComponent.HijackState.ACTIVE &&
                    combatHijack.scope == HijackScope.NextCombatPhase
                ) {
                    state = state.updateEntity(member) { it.without<PlayerTurnHijackedComponent>() }
                }
            }
        }

        // Leaving a cleanup step by passing priority: players received priority in it (CR 514.3a),
        // and once the stack is empty and all players pass in succession, another cleanup step
        // begins. A cleanup step nobody received priority in passes the turn from the Settler.
        if (currentStep == Step.CLEANUP) {
            val again = state.copy(priorityPlayerId = null, priorityPassedBy = emptySet())
            return runCleanupStep(again, listOf(StepChangedEvent(Step.CLEANUP)))
        }

        // An upkeep step of the active (team) player's turn is ending: "until the end of your next
        // upkeep" effects past their floor end now (Halfdane). Before the additional-upkeep
        // redirect below, so an inserted upkeep step (Obeka) on a turn past the floor ends them too.
        if (currentStep == Step.UPKEEP) {
            state = cleanupPhaseManager.expireEndOfYourNextUpkeepEffects(state, activePlayer)
            state = ControlHistory.endUpkeep(state, state.sharedTurnTeam(activePlayer))
            // An upkeep that actually happened is over: later upkeeps this turn are not its first
            // (IsFirstUpkeepStepOfTurn). A skipped one is never entered, so it never ends here.
            if (state.getEntity(activePlayer)?.has<UpkeepStepEndedThisTurnComponent>() != true) {
                state = state.updateEntity(activePlayer) { it.with(UpkeepStepEndedThisTurnComponent) }
            }
        }

        // CR 500.11 — additional upkeep steps about to begin while upkeeps are skipped never happen.
        // Nothing can change between one skipped step and the next (CR 500.12), so the whole queue
        // goes at once. Each is asked as it would begin: a hand emptied during the first upkeep makes
        // Gibbering Descent skip the one Paradox Haze added after it.
        if (currentStep == Step.UPKEEP &&
            state.getEntity(activePlayer)?.has<AdditionalUpkeepStepsAfterStepComponent>() == true &&
            skipsUpkeepStep(state, activePlayer)
        ) {
            state = state.updateEntity(activePlayer) { it.without<AdditionalUpkeepStepsAfterStepComponent>() }
        }

        // Drain any additional upkeep steps added "after this step" (Paradox Haze). Per CR 500.9 each
        // is a bare upkeep step inserted directly after this one in the same beginning phase, so we
        // re-enter a fresh upkeep step instead of moving on — upkeep triggers fire again, and once the
        // count is exhausted the turn proceeds as it would have from the first (to the draw step, or
        // back to the postcombat main phase from an Obeka upkeep, whose marker is left in place).
        if (currentStep == Step.UPKEEP) {
            val afterStep = state.getEntity(activePlayer)?.get<AdditionalUpkeepStepsAfterStepComponent>()
            if (afterStep != null && afterStep.count > 0) {
                var redirectedState = state.updateEntity(activePlayer) { container ->
                    if (afterStep.count <= 1) container.without<AdditionalUpkeepStepsAfterStepComponent>()
                    else container.with(AdditionalUpkeepStepsAfterStepComponent(afterStep.count - 1))
                }.copy(step = Step.UPKEEP, phase = Phase.BEGINNING, priorityPassedBy = emptySet())
                // Same entry bookkeeping as the natural upkeep step (see Step.UPKEEP below).
                redirectedState = ControlHistory.beginUpkeep(redirectedState, redirectedState.sharedTurnTeam(activePlayer))
                redirectedState = cleanupPhaseManager.expireUntilYourNextUpkeepEffects(redirectedState, activePlayer)
                    .withPriority(activePlayer)
                // Same phase, so only the step-changed event — that re-fires the upkeep triggers.
                return ExecutionResult.success(redirectedState, listOf(StepChangedEvent(Step.UPKEEP)))
            }
        }

        // Leaving an inserted additional upkeep step (Obeka, Splitter of Seconds). Per CR 500.10
        // the extra beginning phase has only its upkeep step (its untap and draw steps are
        // skipped), and the game then returns to the phase after which the steps were added — the
        // postcombat main phase. The active player gets priority there; when they pass, the
        // POSTCOMBAT_MAIN drain below inserts the next remaining additional upkeep step (if any).
        if (currentStep == Step.UPKEEP &&
            state.getEntity(activePlayer)?.has<InAdditionalUpkeepStepComponent>() == true
        ) {
            var redirectedState = state.updateEntity(activePlayer) { container ->
                container.without<InAdditionalUpkeepStepComponent>()
            }
            redirectedState = redirectedState.copy(
                step = Step.POSTCOMBAT_MAIN,
                phase = Phase.POSTCOMBAT_MAIN,
                priorityPassedBy = emptySet()
            )
            val events = mutableListOf<GameEvent>(
                PhaseChangedEvent(Phase.POSTCOMBAT_MAIN),
                StepChangedEvent(Step.POSTCOMBAT_MAIN)
            )
            redirectedState = redirectedState.withPriority(activePlayer)
            return ExecutionResult.success(redirectedState, events)
        }

        // A phase is ending: drain the extra phases added "after this phase" (CR 500.8) — Grim
        // Reaper's Sprint's precombat combat, Aurelia's combat, Aggravated Assault's combat and main,
        // Shadow of the Second Sun's beginning phase. When the queue is empty and the phase ending
        // is itself an inserted one, the natural turn resumes after the chain's anchor; an inserted
        // combat or beginning phase never falls through into the main phase that would normally
        // follow it, and a trailing main phase exists only when an AddMainPhaseEffect queued one.
        if (currentStep in PHASE_ENDING_STEPS) {
            drainAdditionalPhase(state, activePlayer)?.let { return it }
            state.getEntity(activePlayer)?.get<InsertedPhasesResumeComponent>()?.let {
                return resumeAfterInsertedPhases(state, activePlayer, it.anchor)
            }
        }

        if (currentStep == Step.POSTCOMBAT_MAIN) {
            // No more additional combat/main phases — now drain any additional upkeep steps
            // (Obeka, Splitter of Seconds). Per the card's rulings, extra combat phases (created
            // earlier) happen before the extra beginning phases, which is why this check follows
            // the combat-phase check above. Each remaining count inserts one fresh beginning phase
            // whose only step is the upkeep step (untap and draw skipped); the
            // InAdditionalUpkeepStepComponent marker makes the redirect at the top of advanceStep
            // send the game back here after that upkeep step, draining the next one until the
            // count is exhausted, after which the turn proceeds to the postcombat main phase.
            // A player skipping upkeeps skips those too, leaving each such phase with no step at all.
            if (state.getEntity(activePlayer)?.has<AdditionalUpkeepStepsComponent>() == true &&
                skipsUpkeepStep(state, activePlayer)
            ) {
                state = state.updateEntity(activePlayer) { it.without<AdditionalUpkeepStepsComponent>() }
            }
            val additionalUpkeeps = state.getEntity(activePlayer)?.get<AdditionalUpkeepStepsComponent>()
            if (additionalUpkeeps != null && additionalUpkeeps.count > 0) {
                var redirectedState = if (additionalUpkeeps.count <= 1) {
                    state.updateEntity(activePlayer) { it.without<AdditionalUpkeepStepsComponent>() }
                } else {
                    state.updateEntity(activePlayer) { container ->
                        container.with(AdditionalUpkeepStepsComponent(additionalUpkeeps.count - 1))
                    }
                }

                redirectedState = redirectedState
                    .updateEntity(activePlayer) { it.with(InAdditionalUpkeepStepComponent) }
                    .copy(
                        step = Step.UPKEEP,
                        phase = Phase.BEGINNING,
                        priorityPassedBy = emptySet()
                    )

                val events = mutableListOf<GameEvent>(
                    PhaseChangedEvent(Phase.BEGINNING),
                    StepChangedEvent(Step.UPKEEP)
                )

                redirectedState = ControlHistory.beginUpkeep(redirectedState, redirectedState.sharedTurnTeam(activePlayer))
                    .withPriority(activePlayer)
                return ExecutionResult.success(redirectedState, events)
            }
        }

        // Drain any additional end steps (Y'shtola Rhul). Per CR 500.9 an "additional end step
        // after this step" is inserted directly after the current end step; each is a full end step
        // (CR 513) where the active player gets priority and "at the beginning of the end step"
        // abilities trigger again. So instead of advancing from the end step to the cleanup step, we
        // re-enter a fresh end step, decrementing the count, until it's exhausted. The
        // InAdditionalEndStepComponent marker (set on the first redirect, cleared at end-of-turn
        // cleanup) lets IsFirstEndStepOfTurn distinguish these extra steps from the natural one, so
        // the rider that created them doesn't loop.
        if (currentStep == Step.END) {
            val additionalEndSteps = state.getEntity(activePlayer)?.get<AdditionalEndStepsComponent>()
            if (additionalEndSteps != null && additionalEndSteps.count > 0) {
                var redirectedState = if (additionalEndSteps.count <= 1) {
                    state.updateEntity(activePlayer) { it.without<AdditionalEndStepsComponent>() }
                } else {
                    state.updateEntity(activePlayer) { container ->
                        container.with(AdditionalEndStepsComponent(additionalEndSteps.count - 1))
                    }
                }

                redirectedState = redirectedState
                    .updateEntity(activePlayer) { it.with(InAdditionalEndStepComponent) }
                    .copy(
                        step = Step.END,
                        phase = Phase.ENDING,
                        priorityPassedBy = emptySet()
                    )

                // An "until the next end step" effect created during the previous end step wears
                // off now, on entry to this additional one (CR 500.9).
                val beforeCopyExpiry = redirectedState
                redirectedState = cleanupPhaseManager.performNextEndStepExpiry(redirectedState)
                redirectedState = cleanupPhaseManager.expireStepKeyedPermissions(redirectedState, Step.END)

                // Phase is unchanged (END and CLEANUP both live in the ending phase), so only the
                // step-changed event is emitted — that re-fires the end-step triggers.
                val events = mutableListOf<GameEvent>(StepChangedEvent(Step.END))
                events += copyExpiryEvents(beforeCopyExpiry, redirectedState)
                redirectedState = redirectedState.withPriority(activePlayer)
                return ExecutionResult.success(redirectedState, events)
            }
        }

        // A skipped upkeep step is proceeded past without being entered: none of the bookkeeping that
        // belongs to an upkeep beginning or ending runs, so "until your next upkeep", "until the end
        // of your next upkeep" and "since your last upkeep" all wait for one that happens (CR 614.10a).
        val nextStep = currentStep.next().let {
            if (it == Step.UPKEEP && skipsUpkeepStep(state, activePlayer)) it.next() else it
        }

        // "Skips their next combat phase" (Stonehorn Dignitary): the natural combat phase is about
        // to begin, nothing else skips it, so it uses up one pending skip and every one of its
        // steps is proceeded past by the skip below (SkippingCombatPhaseComponent). A False Peace
        // marker skips this combat itself, so the pending skip waits for the next one.
        if (nextStep == Step.BEGIN_COMBAT && hasNextCombatSkip(state, activePlayer) &&
            !skipsTurnPart(state, Step.BEGIN_COMBAT, activePlayer) &&
            state.getEntity(activePlayer)?.has<SkipCombatPhasesComponent>() != true
        ) {
            state = consumeNextCombatSkip(state, activePlayer)
                .updateEntity(activePlayer) { it.with(SkippingCombatPhaseComponent) }
        }

        // A skipped draw step (Fatigue's one-shot, Necropotence's standing skip) is proceeded past
        // here too. A this-turn skip takes the step by itself, so a pending one keeps waiting.
        val drawStepSkipped = nextStep == Step.DRAW && !skipsTurnPart(state, Step.DRAW, activePlayer) &&
            drawPhaseManager.skipDrawStep(state, activePlayer)?.also { state = it } != null

        // CR 500.11 / 614.10 — to skip a step or phase is to proceed past it as though it didn't
        // exist. That has to happen *here*, before the StepChangedEvent below is built: that event
        // is what `PassPriorityHandler` feeds to `detectPhaseStepTriggers`, so emitting it for a
        // skipped step would fire "at the beginning of ..." abilities for a step that never
        // happened, and the withPriority calls in the `when` would open a priority window in it.
        // The marker is turn-scoped (Fatespinner skips *each* instance this turn), so it is not
        // consumed here — end-of-turn cleanup drops it.
        if (drawStepSkipped || skipsTurnPart(state, nextStep, activePlayer)) {
            var skipped = state.copy(
                step = nextStep,
                phase = nextStep.phase,
                priorityPassedBy = emptySet()
            )
            val skipEvents = mutableListOf<GameEvent>()
            // The postcombat main phase owns the deferred end-of-combat bookkeeping (see the
            // POSTCOMBAT_MAIN branch below), so skipping the phase must still run it or creatures
            // stay in combat for the rest of the turn.
            if (nextStep == Step.POSTCOMBAT_MAIN && !combatAlreadyClosed) {
                val endCombatResult = combatManager.endCombat(
                    skipped, combatPhaseRan = !skipsTurnPart(skipped, Step.BEGIN_COMBAT, activePlayer)
                )
                if (endCombatResult.outcome !is Outcome.Done) return endCombatResult
                skipped = endCombatPhaseSkip(endCombatResult.newState, activePlayer)
                skipEvents.addAll(endCombatResult.events)
            }
            val onward = advanceStep(skipped)
            return onward.copy(events = skipEvents + onward.events)
        }

        val nextPhase = nextStep.phase

        var newState = state.copy(
            step = nextStep,
            phase = nextPhase,
            priorityPassedBy = emptySet()
        )
        // "Until your next end step" may-play windows close as their step begins (Rocco).
        newState = cleanupPhaseManager.expireStepKeyedPermissions(newState, nextStep)

        val events = mutableListOf<GameEvent>()

        // Emit phase change event if phase changed
        if (nextPhase != currentStep.phase) {
            events.add(PhaseChangedEvent(nextPhase))
        }

        if (nextStep != Step.UNTAP || untapStepSkippers(newState, activePlayer).size < newState.sharedTurnTeam(activePlayer).size) {
            events.add(StepChangedEvent(nextStep))
        }

        // Perform automatic step actions
        when (nextStep) {
            Step.UNTAP -> {
                val skippers = untapStepSkippers(newState, activePlayer)
                val pendingSkips = pendingUntapSkipsToConsume(newState, activePlayer, skippers)
                val untapResult = beginningPhaseManager.performUntapStep(
                    cleanupPhaseManager.expireAffectedControllersNextUntapEffects(newState, activePlayer, skippers, beforeUntap = true)
                )
                if (untapResult.error != null) return untapResult
                if (untapResult.outcome is Outcome.Paused) {
                    val consumed = untapResult.copy(state = consumeUntapStepSkips(untapResult.state, pendingSkips))
                    return parkRestOfTurn(consumed, newState, AdvanceStepContinuation, events + untapResult.events)
                }
                newState = consumeUntapStepSkips(untapResult.newState, pendingSkips)
                events.addAll(untapResult.events)
                // Immediately advance past untap (no priority). Carry the untap-step events
                // (untaps, and phase-ins from Rule 702.26) forward on the result so the caller's
                // trigger detection sees them — e.g. King of the Oathbreakers' "phases in" trigger,
                // which fires when its controller's untap step phases it back in.
                val afterUntap = advanceStep(newState.copy(step = Step.UNTAP))
                return afterUntap.copy(events = events + afterUntap.events)
            }

            Step.UPKEEP -> {
                // Expire "until your next upkeep" effects controlled by the active player at the
                // beginning of their upkeep (before upkeep triggers resolve, so a re-applying
                // upkeep trigger like Erhnam Djinn's re-grants afterward). Xenic Poltergeist's
                // dynamic animate reverts here.
                newState = ControlHistory.beginUpkeep(newState, newState.sharedTurnTeam(activePlayer))
                newState = cleanupPhaseManager.expireUntilYourNextUpkeepEffects(newState, activePlayer)
                newState = newState.withPriority(activePlayer)
            }

            Step.DRAW -> {
                val drawResult = drawPhaseManager.performDrawStep(newState)
                if (drawResult.outcome is Outcome.Paused) {
                    return ExecutionResult.propagatePause(
                        drawResult.state,
                        events + drawResult.events
                    )
                }
                if (drawResult.outcome !is Outcome.Done) return drawResult
                newState = drawResult.newState
                events.addAll(drawResult.events)
                // Check state-based actions after draw (Rule 704.3)
                val sbaResult = sbaChecker.checkAndApply(newState)
                if (sbaResult.outcome !is Outcome.Done) {
                    return sbaResult.copy(events = events + sbaResult.events)
                }
                newState = sbaResult.newState
                events.addAll(sbaResult.events)
                if (newState.gameOver) {
                    newState = newState.copy(priorityPlayerId = null)
                }
            }

            Step.PRECOMBAT_MAIN -> {
                if (newState.variants?.archenemy == activePlayer) {
                    val schemes = VariantDeckService.setInMotion(newState, zones)
                    newState = schemes.state
                    events.addAll(schemes.events)
                }
                val sagaLoreResult = beginningPhaseManager.addLoreCountersToSagas(newState, activePlayer)
                newState = sagaLoreResult.newState
                events.addAll(sagaLoreResult.events)
                newState = newState.withPriority(activePlayer)
                // Keep the other active players' rolls in the continuation if a modifier asks for a choice.
                val rolls = newState.sharedTurnTeam(activePlayer)
                    .filter { AttractionService.controlled(newState, it).isNotEmpty() }
                    .map { Effects.RollToVisit(EffectTarget.SpecificEntity(it)) }
                if (rolls.isNotEmpty()) {
                    val roll = effectExecutor(newState, rolls.singleOrNull() ?: Effects.Composite(rolls), EffectContext(null, activePlayer))
                        .toExecutionResult()
                    events.addAll(roll.events)
                    if (roll.outcome !is Outcome.Done) return roll.copy(events = events)
                    newState = roll.state
                }
            }

            Step.POSTCOMBAT_MAIN -> {
                // The combat phase has now ended: remove every creature from combat (clear
                // attacking/blocking and related components). Deferred from the end of combat step
                // so end-of-combat abilities resolve while their attacking targets are still legal.
                if (!combatAlreadyClosed) {
                    val endCombatResult = closeCombatPhase(
                        newState, combatPhaseRan = !skipsTurnPart(newState, Step.BEGIN_COMBAT, activePlayer)
                    )
                    if (endCombatResult.outcome !is Outcome.Done) return endCombatResult
                    newState = endCombatResult.newState
                    events.addAll(endCombatResult.events)
                }
                newState = endCombatPhaseSkip(newState, activePlayer)

                newState = newState.withPriority(activePlayer)
            }

            Step.BEGIN_COMBAT -> {
                val playerEntity = newState.getEntity(activePlayer)
                if (playerEntity?.has<SkipCombatPhasesComponent>() == true) {
                    newState = newState.updateEntity(activePlayer) { container ->
                        container.without<SkipCombatPhasesComponent>()
                    }
                    newState = newState.copy(
                        step = Step.POSTCOMBAT_MAIN,
                        phase = Phase.POSTCOMBAT_MAIN
                    ).withPriority(activePlayer)
                    events.add(PhaseChangedEvent(Phase.POSTCOMBAT_MAIN))
                    events.add(StepChangedEvent(Step.POSTCOMBAT_MAIN))
                    return ExecutionResult.success(newState, events)
                }
                newState = engageScheduledCombatHijacks(newState, activePlayer, events)
                newState = newState.withPriority(activePlayer)
            }

            Step.DECLARE_ATTACKERS -> {
                // The step happens even when nothing can attack: CR 508.8 skips only the declare
                // blockers and combat damage steps after an empty declaration, so "at the beginning
                // of the declare attackers step" still triggers and players still get priority here
                // (CR 508.2). With no creature able to attack, the only legal declaration is the
                // empty one, so the turn-based action (CR 508.1) makes it instead of asking. The
                // stamped markers then let the active player pass, and auto-pass carries clients
                // through the window exactly as after a hand-made empty declaration.
                if (!hasValidAttackers(newState, activePlayer)) {
                    val declared = combatManager.declareAttackers(newState, activePlayer, emptyMap())
                    // An empty declaration has no costs to pause on. Should a requirement still
                    // reject it, leave the declaration to the player rather than wedge the turn.
                    if (declared.outcome is Outcome.Done) {
                        newState = declared.newState
                        events.addAll(declared.events)
                    }
                }
                newState = newState.withPriority(activePlayer)
            }

            Step.DECLARE_BLOCKERS -> {
                if (!hasAttackingCreatures(newState)) {
                    return advanceStep(newState.copy(step = Step.DECLARE_BLOCKERS))
                }
                // Each defending player declares blockers for the attackers aimed at them,
                // in APNAP order (CR 802.4 / 101.4). Hand the baton to the first defender; each
                // declaration passes it to the next one, and the last gives the active player
                // priority (CombatDefenders.handOnAfterBlockDeclaration). A defending player who
                // hasn't declared can't pass — see PassPriorityHandler.
                val firstDefender = CombatDefenders
                    .defendingPlayersInApnapOrder(newState).firstOrNull()
                    ?: newState.turnOrder.firstOrNull { it != activePlayer }
                    ?: activePlayer
                newState = newState.withPriority(firstDefender)
            }

            Step.FIRST_STRIKE_COMBAT_DAMAGE -> {
                if (!hasAttackingCreatures(newState) || !hasCombatFirstStrikeOrDoubleStrike(newState)) {
                    return advanceStep(newState.copy(step = Step.FIRST_STRIKE_COMBAT_DAMAGE))
                }
                // Whoever answers a question the damage asks, the active player has priority once it
                // is dealt (CR 117.3a), not the player who passed last in the previous step.
                newState = combatManager.stampFirstStrikeStepAssigners(newState).withPriority(activePlayer)
                val damageResult = combatManager.applyCombatDamage(newState, firstStrike = true)
                if (damageResult.outcome !is Outcome.Done) return damageResult
                newState = damageResult.newState
                events.addAll(damageResult.events)
                val sbaHelperResult = StepActionHelper.applySbasAndCheckGameOver(newState, activePlayer, sbaChecker, events)
                if (sbaHelperResult.outcome !is Outcome.Done) return sbaHelperResult
                newState = sbaHelperResult.newState
                // events already updated by helper
                if (!newState.gameOver) {
                    newState = newState.withPriority(activePlayer)
                }
                return ExecutionResult.success(newState, sbaHelperResult.events)
            }

            Step.COMBAT_DAMAGE -> {
                if (!hasAttackingCreatures(newState)) {
                    return advanceStep(newState.copy(step = Step.COMBAT_DAMAGE))
                }
                // CR 510.1 / 510.4: this step's damage is assigned from scratch. Anything a
                // first-strike assignment locked in belongs to the step that just ended — a
                // double striker re-divides among the blockers still blocking it.
                newState = combatManager.clearDamageAssignmentsForNewDamageStep(newState).withPriority(activePlayer)
                val damageResult = combatManager.applyCombatDamage(newState, firstStrike = false)
                if (damageResult.outcome !is Outcome.Done) return damageResult
                newState = damageResult.newState
                events.addAll(damageResult.events)
                val sbaHelperResult = StepActionHelper.applySbasAndCheckGameOver(newState, activePlayer, sbaChecker, events)
                if (sbaHelperResult.outcome !is Outcome.Done) return sbaHelperResult
                newState = sbaHelperResult.newState
                if (!newState.gameOver) {
                    newState = newState.withPriority(activePlayer)
                }
                return ExecutionResult.success(newState, sbaHelperResult.events)
            }

            Step.END_COMBAT -> {
                // Creatures stay in combat until the combat phase *ends* (cleaned up on entry to
                // POSTCOMBAT_MAIN below), not when the end of combat step begins. This keeps them
                // flagged as attacking while players hold priority here, so abilities that target
                // an attacking creature only during the end of combat step (e.g. Desert) still
                // have legal targets.

                // Remove MustAttackPlayerComponent after combat (Taunt effect is consumed). Read
                // off every member of the active team: a shared team turn is either head's turn.
                for (member in newState.sharedTurnTeam(activePlayer)) {
                    val mustAttack = newState.getEntity(member)?.get<MustAttackPlayerComponent>()
                    if (mustAttack != null && mustAttack.activeThisTurn) {
                        newState = newState.updateEntity(member) { container ->
                            container.without<MustAttackPlayerComponent>()
                        }
                    }
                }

                newState = newState.withPriority(activePlayer)
            }

            Step.END -> {
                // "Until the next end step" effects and copies wear off on entry to the end step,
                // alongside the paired "return it at the beginning of the next end step" triggers.
                val beforeCopyExpiry = newState
                newState = cleanupPhaseManager.performNextEndStepExpiry(newState)
                events += copyExpiryEvents(beforeCopyExpiry, newState)

                // "At the beginning of the next end step, you lose the game" (Final Fortune) is
                // keyed to whoever took the extra turn. In a shared team turn (CR 805.8) that is
                // either head, so every member of the active team is checked — not just the seat
                // that happens to be [activePlayer]; outside shared team turns the team is the
                // active player alone.
                for (member in newState.sharedTurnTeam(activePlayer)) {
                    val loseComponent = newState.getEntity(member)?.get<LoseAtEndStepComponent>() ?: continue
                    if (loseComponent.turnsUntilLoss <= 0) {
                        // The marker is consumed whatever happens. "You can't lose the game"
                        // (Platinum Angel — CR 104.3, team-wide in 2HG per CR 810.8a) stops the loss
                        // and "if you would lose the game, instead …" (Exquisite Archangel) replaces
                        // it, exactly as for every other loss: GameLoss is the shared path, and a
                        // replaced loss's rest is drained by the state-based-action check below.
                        newState = newState.updateEntity(member) { it.without<LoseAtEndStepComponent>() }
                        val (afterLoss, lossEvents) = com.wingedsheep.engine.mechanics.sba.player.GameLoss.lose(
                            newState, member, LossReason.CARD_EFFECT, GameEndReason.CARD_EFFECT,
                            zones.predicateEvaluator, loseComponent.message)
                        newState = afterLoss
                        events.addAll(lossEvents)
                        val sbaResult = sbaChecker.checkAndApply(newState)
                        if (sbaResult.outcome !is Outcome.Done) {
                            return sbaResult.copy(events = events + sbaResult.events)
                        }
                        newState = sbaResult.newState
                        events.addAll(sbaResult.events)
                        if (newState.gameOver) {
                            newState = newState.copy(priorityPlayerId = null)
                            return ExecutionResult.success(newState, events)
                        }
                    } else {
                        newState = newState.updateEntity(member) { container ->
                            container.without<LoseAtEndStepComponent>()
                                .with(LoseAtEndStepComponent(loseComponent.turnsUntilLoss - 1, loseComponent.message))
                        }
                    }
                }
                newState = newState.withPriority(activePlayer)
            }

            Step.CLEANUP -> return runCleanupStep(newState, events)
        }

        return ExecutionResult.success(newState, events)
    }

    /**
     * Perform a cleanup step's turn-based actions (CR 514.1, 514.2). The hand-size discard stops for
     * the player's choice and its answer finishes the actions; otherwise they all happen here.
     * Either way the step ends marked [CleanupCheckPendingComponent] (see
     * [finishCleanupStepActions]), and the [Settler] performs the CR 514.3a check.
     */
    private fun runCleanupStep(state: GameState, priorEvents: List<GameEvent>): ExecutionResult {
        val cleanupResult = cleanupPhaseManager.performCleanupStep(state)
        if (cleanupResult.error != null) return cleanupResult
        val events = priorEvents + cleanupResult.events
        if (cleanupResult.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(cleanupResult.newState, events)
        }
        val finished = finishCleanupStepActions(cleanupResult.newState)
        return finished.copy(events = events + finished.events)
    }

    /**
     * The end of a cleanup step's turn-based actions, once marked damage is gone: "until end of
     * turn" and "this turn" effects end (CR 514.2), and the active player is marked
     * [CleanupCheckPendingComponent]. Only the settle boundary turns events into triggers, so the
     * [Settler] then checks for state-based actions and triggered abilities (CR 514.3a): if any,
     * the active player receives priority in this cleanup step, and another cleanup step follows
     * once everyone passes ([advanceStep]); if none, it passes the turn ([passTurn]).
     */
    fun finishCleanupStepActions(state: GameState): ExecutionResult {
        val activePlayer = state.activePlayerId
            ?: return ExecutionResult.error(state, "No active player")
        val manaEvents = mutableListOf<GameEvent>()
        val ended = cleanupPhaseManager.cleanupEndOfTurn(state, manaEvents)
            .copy(priorityPlayerId = null, priorityPassedBy = emptySet())
            .updateEntity(activePlayer) { it.with(CleanupCheckPendingComponent) }
        return ExecutionResult.success(ended, manaEvents + copyExpiryEvents(state, ended) + controlExpiryEvents(state, ended))
    }

    /** Start the next player's turn, the current turn's cleanup being over. */
    fun passTurn(state: GameState): ExecutionResult {
        if (state.activePlayerId == null) return ExecutionResult.error(state, "No active player")
        val ready = cleanupPhaseManager.forgetTheTurn(state)
            .copy(priorityPlayerId = null, priorityPassedBy = emptySet())
        return selectNextTurn(ready)
    }

    /**
     * End the current turn and start the next player's turn: end the turn's effects, then
     * [passTurn], with no CR 514.3a check between them.
     */
    fun endTurn(state: GameState): ExecutionResult {
        val manaEvents = mutableListOf<GameEvent>()
        val cleanedState = cleanupPhaseManager.cleanupEndOfTurn(state, manaEvents)
        val next = passTurn(cleanedState)
        return next.copy(events = manaEvents + copyExpiryEvents(state, cleanedState) + next.events)
    }

    /**
     * Start the next turn: the newest pending extra turn ([ExtraTurnQueue]), or the regular turn of
     * the seat after [regularSeat]. Walks skipped turns without a recursive call per pending skip.
     */
    private fun selectNextTurn(
        state: GameState,
        followUps: List<TurnStartFollowUp> = emptyList(),
        regularSeat: EntityId = ExtraTurnQueue.regularSeat(state),
    ): ExecutionResult {
        var current = state
        var previous = regularSeat
        val events = mutableListOf<GameEvent>()
        while (true) {
            val extraTaker = ExtraTurnQueue.nextTaker(current)
            val candidate = extraTaker ?: current.getNextTeam(previous)
            val team = current.sharedTurnTeam(candidate)
            // An extra turn comes ahead of the regular seat walk: departed seats on that walk have
            // not reached their would-be turns yet.
            if (extraTaker == null) {
                val beforeCopyExpiry = current
                current = expireEffectsOfDepartedSeatsWhoseTurnWouldBeginNow(current, previous, candidate)
                events += copyExpiryEvents(beforeCopyExpiry, current)
            }
            val choices = turnStartChoices(current, team)
            val skips = team.any { current.getEntity(it)?.has<SkipNextTurnComponent>() == true }
            // "If a player would begin an extra turn, that player skips that turn instead" is
            // mandatory, so it replaces the turn's beginning unless a pending skip already does.
            val extraSkip = if (skips) null else extraTaker?.let { extraTurnSkip(current, it) }
            if (choices.isNotEmpty()) {
                // Shared-turn teammates collectively choose the replacement for their side's turn.
                val alternatives = choices.map { it.second } + listOfNotNull(extraSkip)
                val choiceState = current
                val result = choiceState.suspendForDecision(
                    question = { id -> ChooseOptionDecision(id, choices.first().first,
                        if (extraSkip != null) "Your extra turn would begin and must be skipped. Choose which effect skips it."
                        else "Your turn would begin. Choose whether to skip it.", DecisionContext(),
                        alternatives.map { option ->
                            val source = option.context.sourceId?.takeIf { it in choiceState.getBattlefield() }
                            val name = source?.let {
                                if (choiceState.projectedState.isFaceDown(it)) "face-down permanent"
                                else choiceState.getEntity(it)?.get<CardComponent>()?.name
                            }
                            "Skip this turn — ${name ?: "replacement"}: ${option.effect.description}"
                        } + listOfNotNull(
                            if (extraSkip != null) null
                            else if (skips) "Skip this turn using the pending skip effect" else "Begin this turn"),
                        defaultSearch = if (extraSkip != null) null
                            else if (skips) "Skip this turn using the pending skip effect" else "Begin this turn",
                        optionCardIds = alternatives.mapIndexedNotNull { index, option ->
                            option.context.sourceId?.takeIf { it in choiceState.getBattlefield() }?.let { index to listOf(it) }
                        }.toMap()) },
                    answer = TurnStartReplacementContinuation(candidate, alternatives, followUps,
                        mustSkip = extraSkip != null)
                )
                return result.copy(events = events + result.events)
            }
            if (extraSkip != null) {
                current = spendPendingExtraTurn(current, candidate, began = false)
                events.add(TurnSkippedEvent(candidate, extraSkip.context.sourceId))
                continue
            }
            if (!skips) {
                val result = finishTurnSelection(current, candidate, followUps)
                return result.copy(events = events + result.events)
            }
            current = consumePendingTurnSkip(current, candidate)
            events.add(TurnSkippedEvent(candidate))
            if (extraTaker == null) previous = candidate
        }
    }

    private fun turnStartChoices(state: GameState, team: List<EntityId>): List<Pair<EntityId, TurnStartFollowUp>> {
        val choices = mutableListOf<Pair<EntityId, TurnStartFollowUp>>()
        for (active in ActiveReplacements.all(state)) {
            val replacement = active.effect as? OptionalSkipTurnWith ?: continue
            if (!active.granted && Zone.BATTLEFIELD !in replacement.activeZones) continue
            if (!active.granted && (state.projectedState.hasLostAllAbilities(active.sourceId) ||
                    state.projectedState.isFaceDown(active.sourceId))) continue
            for (member in team) {
                val context = EffectContext(sourceId = active.sourceId, controllerId = active.controllerId,
                    programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(OptionalSkipTurnWith::class),
                    triggeringPlayerId = member,
                    objectReferences = ObjectReferenceEnvironment(
                        captured = true, origin = state.objectRef(active.sourceId), source = state.objectRef(active.sourceId)))
                val players = context.resolvePlayerTargets(
                    EffectTarget.PlayerRef(replacement.appliesTo.player), state)
                if (member !in players || replacement.restrictions.any {
                        !zones.predicateEvaluator.conditions.evaluate(state, it, context)
                    }) continue
                choices.add(member to TurnStartFollowUp(replacement.effect, context))
            }
        }
        return choices
    }

    /**
     * The mandatory replacement that skips this turn because it is an extra turn (Ugin's Nexus,
     * Trouble in Pairs), or null. It applies when the replacement's player scope, read from its
     * controller, names [taker], whose extra turn is about to begin. Read as the turn would begin, not when it was created.
     */
    private fun extraTurnSkip(state: GameState, taker: EntityId): TurnStartFollowUp? {
        val context = ExtraTurnSkips.skipping(state, listOf(taker)) ?: return null
        return TurnStartFollowUp(CompositeEffect(emptyList(), descriptionOverride = "that extra turn is skipped"), context)
    }

    private fun consumePendingTurnSkip(state: GameState, player: EntityId): GameState =
        state.sharedTurnTeam(player).fold(spendPendingExtraTurn(state, player, began = false)) { current, member ->
            current.updateEntity(member) { container ->
                val remaining = container.get<SkipNextTurnComponent>()?.turns ?: 0
                if (remaining > 1) container.with(SkipNextTurnComponent(remaining - 1))
                else container.without<SkipNextTurnComponent>()
            }
        }

    fun resumeTurnStartReplacement(state: GameState, frame: TurnStartReplacementContinuation,
        response: DecisionResponse): ExecutionResult {
        // A mandatory skip leaves no "begin this turn" answer (the slot one past the options).
        val lastValid = if (frame.mustSkip) frame.options.size - 1 else frame.options.size
        if (response !is OptionChosenResponse || response.optionIndex !in 0..lastValid)
            return ExecutionResult.error(state, "Expected a valid turn replacement choice")
        if (response.optionIndex == frame.options.size)
            return finishTurnSelection(state, frame.nextPlayerId, frame.followUps)
        val chosen = frame.options[response.optionIndex]
        val skipped = spendPendingExtraTurn(state, frame.nextPlayerId, began = false)
        val result = selectNextTurn(skipped, frame.followUps + chosen, seatAfterSkipping(state, frame.nextPlayerId))
        return result.copy(events = listOf(TurnSkippedEvent(frame.nextPlayerId, chosen.context.sourceId)) + result.events)
    }

    private fun finishTurnSelection(state: GameState, nextPlayer: EntityId,
        followUps: List<TurnStartFollowUp>): ExecutionResult {
        val nextTeam = state.sharedTurnTeam(nextPlayer)
        if (nextTeam.any { state.getEntity(it)?.has<SkipNextTurnComponent>() == true }) {
            val skipped = consumePendingTurnSkip(state, nextPlayer)
            val result = selectNextTurn(skipped, followUps, seatAfterSkipping(state, nextPlayer))
            return result.copy(events = listOf(TurnSkippedEvent(nextPlayer)) + result.events)
        }
        val extraTurn = ExtraTurnQueue.nextTaker(state)?.let { taker ->
            state.getEntity(taker)?.get<ExtraTurnsComponent>()?.pending?.firstOrNull()?.let { taker to it }
        }
        val turnResult = startTurn(spendPendingExtraTurn(state, nextPlayer, began = true), nextPlayer)
        if (turnResult.outcome !is Outcome.Done) return turnResult
        // Set after the turn boundary has cleared last turn's flag, so it holds for this turn only.
        val begun = if (extraTurn == null) turnResult.state else applyExtraTurnRiders(
            turnResult.state.copy(isExtraTurn = true, lastRegularTurnPlayerId = ExtraTurnQueue.regularSeat(state)),
            extraTurn.first, extraTurn.second,
        )
        val result = finishTurnStart(begun, nextPlayer, followUps)
        return result.copy(events = turnResult.events + result.events)
    }

    /** Where the regular seat walk stands once [player]'s turn is skipped: an extra turn leaves it alone. */
    private fun seatAfterSkipping(state: GameState, player: EntityId): EntityId =
        if (ExtraTurnQueue.nextTaker(state) != null) ExtraTurnQueue.regularSeat(state) else player

    /**
     * [player]'s turn begins ([began]) or is skipped. If it was an extra turn it is spent, and a begun
     * one is counted in `begun` — backing `DynamicAmount.ExtraTurnsBegunThisGame` ("if you haven't
     * begun an extra turn this game").
     */
    private fun spendPendingExtraTurn(state: GameState, player: EntityId, began: Boolean): GameState {
        if (ExtraTurnQueue.nextTaker(state) != player) return state
        return state.updateEntity(player) { container ->
            val extra = requireNotNull(container.get<ExtraTurnsComponent>())
            container.with(extra.copy(pending = extra.pending.drop(1),
                begun = if (began) extra.begun + 1 else extra.begun))
        }
    }

    /**
     * The riders of an extra turn that has just begun ("during that turn" / "at the beginning of
     * that turn's end step"), applied to the new turn. [state] is already in that turn, so its turn
     * number is the one the lockout is stamped against. A skipped extra turn never gets here.
     */
    private fun applyExtraTurnRiders(
        state: GameState, taker: EntityId, rider: PendingExtraTurn
    ): GameState {
        var current = state
        if (rider.loseAtEndStep) {
            // Already in the extra turn, so its own end step is the very next one: lose there.
            current = current.updateEntity(taker) {
                it.with(LoseAtEndStepComponent(turnsUntilLoss = 0, message = "You lose the game (Last Chance)"))
            }
        }
        if (rider.powerUpAbilitiesCantBeActivated) {
            current = current.copy(powerUpRestrictedTurns = current.powerUpRestrictedTurns + current.turnNumber)
        }
        // Set after the turn boundary has cleared last turn's flag, so it holds for this turn only.
        if (rider.damageCantBePrevented) current = current.copy(damageCantBePreventedThisTurn = true)
        // Applied before finishTurnStart performs the untap step, which reads it as a standing skip.
        if (rider.skipUntapStep) current = current.copy(untapStepSkippedThisTurn = true)
        return current
    }

    /** Skip-then actions are the first work in the next actual turn (CR 614.10b). */
    fun finishTurnStart(state: GameState, playerId: EntityId,
        followUps: List<TurnStartFollowUp>): ExecutionResult {
        var current = state
        val events = mutableListOf<GameEvent>()
        for ((index, followUp) in followUps.withIndex()) {
            val result = effectExecutor(current, followUp.effect, followUp.context.withCurrentObjectReferences(current))
                .toExecutionResult()
            if (result.outcome is Outcome.Paused) return parkRestOfTurn(result, current,
                FinishTurnStartContinuation(playerId, followUps.drop(index + 1)), events + result.events)
            if (result.outcome !is Outcome.Done) return result.copy(events = events + result.events)
            current = result.state
            events.addAll(result.events)
            if (current.gameOver) return ExecutionResult.success(current, events)
        }
        val skippers = untapStepSkippers(current, playerId)
        val pendingSkips = pendingUntapSkipsToConsume(current, playerId, skippers)
        val untapResult = beginningPhaseManager.performUntapStep(
            cleanupPhaseManager.expireAffectedControllersNextUntapEffects(current, playerId, skippers, beforeUntap = true)
        )
        if (untapResult.error != null) return untapResult
        if (untapResult.outcome is Outcome.Paused) {
            return parkRestOfTurn(untapResult, current, FinishUntapStepContinuation(playerId, skippers, pendingSkips), events + untapResult.events)
        }
        val finished = finishUntapStep(untapResult.newState, playerId, skippers, pendingSkips)
        return finished.copy(events = events + untapResult.events + finished.events)
    }

    /**
     * The rest of starting [activePlayer]'s turn once its untap step is over: effects that last
     * "until your next turn" or until that player's next untap step end, goad designations end,
     * and the game advances to the upkeep step. Runs inline from [endTurn], or from a
     * [FinishUntapStepContinuation] when the untap step stopped for a choice.
     */
    fun finishUntapStep(
        state: GameState,
        activePlayer: EntityId,
        skippedUntapStep: Set<EntityId>,
        pendingSkipsToConsume: Set<EntityId>,
    ): ExecutionResult {
        var postUntapState = cleanupPhaseManager.expireUntilYourNextTurnEffects(state, activePlayer)
        postUntapState = cleanupPhaseManager.expireAffectedControllersNextUntapEffects(
            postUntapState, activePlayer, skippedUntapStep
        )
        postUntapState = consumeUntapStepSkips(postUntapState, pendingSkipsToConsume)
        // CR 701.15a: goaded designation lasts "until the next turn of the
        // controller of that spell or ability"; same hook as the floating-effect
        // path above so all "until your next turn" semantics share one site.
        val (goadCleanedState, goadEvents) = cleanupPhaseManager.expireGoadedDesignationFor(postUntapState, activePlayer)
        postUntapState = goadCleanedState
        // After phasing, so a creature that phased in this untap step is seen.
        postUntapState = activateNextTurnAttackMarks(postUntapState)

        // Advance to upkeep (this sets priority to the active player)
        val advanceResult = advanceStep(postUntapState)
        return advanceResult.copy(events = copyExpiryEvents(state, postUntapState) + goadEvents + advanceResult.events)
    }

    /** A standing skip affecting any member skips the shared team's step. */
    private fun standingUntapSkip(state: GameState, activePlayer: EntityId): Boolean =
        state.sharedTurnTeam(activePlayer).any { skipsUntapStep(state, cardRegistry, zones.predicateEvaluator, it) }

    /** Players whose untap-dependent durations must wait for an actual untap step. */
    private fun untapStepSkippers(state: GameState, activePlayer: EntityId): Set<EntityId> {
        val team = state.sharedTurnTeam(activePlayer)
        if (standingUntapSkip(state, activePlayer)) return team.toSet()
        return team.filterTo(HashSet()) { state.getEntity(it)?.has<SkipNextUntapStepComponent>() == true }
    }

    /** Capture before phasing/untapping: a source phasing in cannot retroactively skip this step. */
    private fun pendingUntapSkipsToConsume(state: GameState, activePlayer: EntityId, skippers: Set<EntityId>): Set<EntityId> =
        if (standingUntapSkip(state, activePlayer)) emptySet() else skippers

    /** Consume only the one-shot replacements selected before the step's actions. */
    private fun consumeUntapStepSkips(state: GameState, skippers: Set<EntityId>): GameState {
        return skippers.fold(state) { s, player ->
            s.updateEntity(player) { container ->
                val remaining = (container.get<SkipNextUntapStepComponent>()?.steps ?: 1) - 1
                if (remaining > 0) container.with(SkipNextUntapStepComponent(remaining))
                else container.without<SkipNextUntapStepComponent>()
            }
        }
    }

    /**
     * A turn-based action of the current step stopped for a choice. Park [rest] beneath every
     * frame that action pushed, measured from [before], so the choice and anything it chains into
     * finish first. After that, the turn carries on exactly as the unpaused path would have.
     */
    private fun parkRestOfTurn(
        paused: ExecutionResult,
        before: GameState,
        rest: AutomaticContinuation,
        events: List<GameEvent>
    ): ExecutionResult {
        val stack = paused.state.continuationStack
        val at = before.continuationStack.size
        val parked = paused.state.copy(
            continuationStack = stack.subList(0, at) + rest + stack.subList(at, stack.size)
        )
        return ExecutionResult.propagatePause(parked, events)
    }

    /**
     * CR 800.4m: when the turn passes from [from]'s team to [to]'s team, every player who has left
     * the game and sits between them in seat order — plus any departed member of [to]'s own team,
     * whose shared turn is beginning (CR 805.4) — is a player whose next turn "would have begun"
     * right now. Their "until your next turn" / "until your next upkeep" / "until the end of your
     * next turn" effects and delayed triggers, their goads and their may-play permissions end here, the same hooks a
     * living player's untap step runs for them. Nothing to do while nobody has left.
     */
    private fun expireEffectsOfDepartedSeatsWhoseTurnWouldBeginNow(
        state: GameState,
        from: EntityId,
        to: EntityId
    ): GameState {
        val order = state.turnOrder
        val departed = order.filter { state.getEntity(it)?.has<PlayerLostComponent>() == true }
        if (departed.isEmpty()) return state

        val fromTeam = state.teamOf(from).toHashSet()
        val toTeam = state.teamOf(to).toHashSet()
        val startIdx = order.indexOf(from)
        if (startIdx < 0) return state
        val passedOver = mutableListOf<EntityId>()
        // Walk the seats after the finished team until the next team is reached.
        for (step in 1 until order.size) {
            val seat = order[(startIdx + step) % order.size]
            if (seat in fromTeam) continue
            if (seat in toTeam) break
            if (seat in departed) passedOver += seat
        }
        // A departed member of the team now taking its turn: their turn is beginning too.
        passedOver += toTeam.filter { it in departed && it !in fromTeam }

        var s = state
        for (leaver in passedOver.distinct()) {
            s = cleanupPhaseManager.expireUntilYourNextTurnEffects(s, leaver)
            s = cleanupPhaseManager.expireUntilYourNextUpkeepEffects(s, leaver)
            s = cleanupPhaseManager.expireGoadedDesignationFor(s, leaver).first
            // "Until the end of your next turn" / "… next upkeep" are keyed to a turn the leaver
            // will never take (a turn-number floor plus a controller guard); CR 800.4m ends them
            // here as well.
            s = s.copy(
                floatingEffects = s.floatingEffects.filterNot { fe ->
                    (fe.duration is com.wingedsheep.sdk.scripting.Duration.EndOfYourNextTurn ||
                        fe.duration is com.wingedsheep.sdk.scripting.Duration.EndOfYourNextUpkeep) &&
                        fe.controllerId == leaver
                },
                mayPlayPermissions = s.mayPlayPermissions.filterNot { permission ->
                    !permission.permanent && permission.expiresAfterTurn != null &&
                        (permission.expiryControllerId ?: permission.controllerId) == leaver
                },
                delayedTriggers = s.delayedTriggers.filterNot { it.expiryPlayerId == leaver }
            )
            // ... and on a phased-out permanent's phase-in lock (Teferi, Timeless Voyager).
            s = cleanupPhaseManager.releasePhaseInLocks(s) { it.controllerId == leaver }
            // CR 702.26n — what phased out under the leaver's control phases in during the next
            // untap step after their turn would have begun: the one about to happen.
            for ((id, entity) in s.entities) {
                val phased = entity.get<com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent>()?.takeIf { it.phasedOutByController == leaver } ?: continue
                s = s.updateEntity(id) { it.with(phased.copy(phasedOutByController = to)) }
            }
            // The same floor-plus-controller window on a player's cast ban (Single Combat).
            for (playerId in s.turnOrder) {
                val bans = s.getEntity(playerId)?.get<CantCastSpellsComponent>() ?: continue
                val remaining = bans.restrictions.filterNot {
                    it.removeOn == PlayerEffectRemoval.EndOfYourNextTurn && it.controllerId == leaver
                }
                if (remaining.size == bans.restrictions.size) continue
                s = s.updateEntity(playerId) {
                    if (remaining.isEmpty()) it.without<CantCastSpellsComponent>()
                    else it.with(CantCastSpellsComponent(remaining))
                }
            }
        }
        return s
    }

    /**
     * Carry out an "end the turn" effect (CR 724.1). Invoked by [Settler] once the spell or ability
     * that requested it (via [EndTheTurnRequestedComponent]) has finished resolving.
     *
     * In order (CR 724.1):
     *  - **a.** triggered abilities waiting to be put on the stack cease to exist. The waiting queue
     *    is cleared, and a [TurnEndedByEffectEvent] tells the settle boundary to ignore every
     *    earlier event;
     *  - **b.** every spell and ability still on the stack is exiled (spells go to exile, abilities
     *    cease to exist), and the source of the effect is exiled too;
     *  - **c.** state-based actions are checked once, and no triggered abilities are put on the stack;
     *  - **d.** all creatures are removed from combat, and the game skips straight to the cleanup
     *    step, which runs as normal: the active player discards down to their maximum hand size,
     *    marked damage wears off, and "until end of turn" / "this turn" effects end. Then the turn
     *    ends into the next turn.
     *
     * Abilities that trigger during this process go on the stack during the cleanup step, then the
     * active player gets priority, and another cleanup step follows before the turn ends. This
     * returns in the cleanup step marked [CleanupCheckPendingComponent], and the [Settler] that
     * called it puts those triggers on the stack — or, with none, ends the turn.
     *
     * The cleanup reuses the machinery of a natural cleanup step. If the active player is over
     * their maximum hand size, this returns paused for the discard, and the answer's settle
     * finishes the step the same way.
     */
    fun performEndTheTurn(state: GameState): ExecutionResult {
        val activePlayer = state.activePlayerId
            ?: return ExecutionResult.error(state, "No active player")

        val request = state.getEntity(activePlayer)?.get<EndTheTurnRequestedComponent>()
        var newState = state.updateEntity(activePlayer) { it.without<EndTheTurnRequestedComponent>() }
            .copy(pendingTriggers = emptyList(), triggersBeingPlaced = emptyList())
        val events = mutableListOf<GameEvent>(TurnEndedByEffectEvent(activePlayer))

        // CR 724.1c: state-based actions are checked. (Creatures destroyed by a preceding board
        // wipe are already handled by that effect; this catches any other pending SBA.)
        val sbaResult = sbaChecker.checkAndApply(newState)
        if (sbaResult.outcome !is Outcome.Done) {
            return sbaResult.copy(events = events + sbaResult.events)
        }
        newState = sbaResult.newState
        events.addAll(sbaResult.events)
        if (newState.gameOver) {
            return ExecutionResult.success(newState.copy(priorityPlayerId = null), events)
        }

        // CR 724.1b: exile every remaining spell and ability on the stack. Snapshot the ids first
        // because exiling mutates the stack.
        for (entityId in newState.stack.toList()) {
            if (entityId !in newState.stack) continue
            val onStack = newState.getEntity(entityId) ?: continue
            val result = if (onStack.has<SpellOnStackComponent>()) {
                spellCounterer.exileSpell(newState, entityId, makePlotted = false)
            } else {
                // Exiled abilities cease to exist even under "abilities can't be countered".
                // No ability was countered, so this emits no AbilityCounteredEvent.
                ExecutionResult.success(newState.removeEntity(entityId))
            }
            if (result.outcome is Outcome.Done) {
                newState = result.newState
                events.addAll(result.events)
            }
        }

        // CR 724.1b: the source spell/ability is exiled along with the rest of the stack. After its
        // resolution a spell source has been put into its owner's graveyard — move it to exile.
        request?.sourceId?.let { sourceId ->
            val (movedState, moveEvents) = moveSourceToExile(newState, sourceId)
            newState = movedState
            events.addAll(moveEvents)
        }

        // End combat by leaving its last step without *beginning* that step. The normal phase
        // transition expires combat-scoped effects and honors any scheduled additional combat.
        if (request?.scope == com.wingedsheep.sdk.scripting.effects.EndingScope.COMBAT_PHASE) {
            if (newState.phase != Phase.COMBAT) return ExecutionResult.success(newState, events)
            val onward = advanceStepFromEndedStep(newState.copy(
                step = Step.END_COMBAT, priorityPlayerId = null, priorityPassedBy = emptySet(),
            ))
            return onward.copy(events = events + onward.events)
        }

        // CR 724.1d: remove all creatures from combat.
        if (newState.phase == Phase.COMBAT) {
            val endCombatResult = combatManager.endCombat(newState)
            if (endCombatResult.outcome is Outcome.Done) {
                newState = endCombatResult.newState
                events.addAll(endCombatResult.events)
            }
        }

        // An upkeep cut short is still that player's last upkeep.
        if (newState.step == Step.UPKEEP) {
            newState = ControlHistory.endUpkeep(newState, newState.sharedTurnTeam(activePlayer))
        }

        // CR 724.1d: skip straight to the cleanup step (bypassing the end step and any queued
        // additional end steps), run its turn-based actions, then end the turn. Mirrors the
        // Step.CLEANUP branch of [advanceStep] so hand-size discard and end-of-turn cleanup behave
        // identically.
        newState = newState.copy(
            step = Step.CLEANUP,
            phase = Phase.ENDING,
            priorityPlayerId = null,
            priorityPassedBy = emptySet()
        )
        events.add(PhaseChangedEvent(Phase.ENDING))
        events.add(StepChangedEvent(Step.CLEANUP))

        val cleanupResult = cleanupPhaseManager.performCleanupStep(newState)
        if (cleanupResult.outcome is Outcome.Paused) {
            // Over max hand size: pause for the discard. The HandSizeDiscardContinuation finishes the
            // cleanup turn-based actions, and the answer's settle performs the CR 514.3a check
            // (see [finishCleanupStepActions]).
            return ExecutionResult.propagatePause(cleanupResult.newState, events + cleanupResult.events)
        }
        if (cleanupResult.outcome is Outcome.Rejected) return cleanupResult
        // Abilities that triggered during this process go on the stack in this cleanup step, then the
        // active player gets priority and another cleanup step follows; with none, nobody gets
        // priority and the turn ends. Detection is the settle boundary's job, so the Settler that
        // called this finishes the step (see [finishCleanupStepActions]).
        events.addAll(cleanupResult.events)
        val finished = finishCleanupStepActions(cleanupResult.newState)
        return finished.copy(events = events + finished.events)
    }

    /**
     * Move an "end the turn" source from its owner's graveyard to exile (CR 724.1b). Best-effort:
     * if the source is not currently in a graveyard (e.g. it was a token or an ability that already
     * ceased to exist) it is left untouched.
     */
    private fun moveSourceToExile(state: GameState, sourceId: EntityId): Pair<GameState, List<GameEvent>> {
        val currentKey = state.zones.entries.firstOrNull { (_, ids) -> sourceId in ids }?.key
            ?: return state to emptyList()
        if (currentKey.zoneType != Zone.GRAVEYARD) return state to emptyList()
        val card = state.getEntity(sourceId)?.get<CardComponent>()
        val ownerId = card?.ownerId ?: currentKey.ownerId
        val exileKey = ZoneKey(ownerId, Zone.EXILE)
        val movedState = state.moveToZone(sourceId, currentKey, exileKey)
        val event = ZoneChangeEvent(
            entityId = sourceId,
            entityName = card?.name ?: "",
            fromZone = Zone.GRAVEYARD,
            toZone = Zone.EXILE,
            ownerId = ownerId,
            oldObject = state.objectRef(sourceId),
            newObject = movedState.objectRef(sourceId)
        )
        return movedState to listOf(event)
    }

    // ── Combat queries (thin delegates to CombatManager) ──

    fun canPlaySorcerySpeed(state: GameState, playerId: EntityId): Boolean {
        return state.step.allowsSorcerySpeed &&
            // CR 805.5a — either teammate may act while their team holds priority, on their
            // team's turn. Both gates collapse to plain equality outside a shared-turns format.
            state.hasPriority(playerId) &&
            state.isActiveTurnFor(playerId) &&
            state.stack.isEmpty()
    }

    fun hasValidAttackers(state: GameState, playerId: EntityId): Boolean {
        val battlefield = state.getBattlefield()
        return battlefield.any { entityId ->
            combatManager.isValidAttacker(state, entityId, playerId) &&
                !combatManager.isRestrictedFromAllDefenders(state, entityId, playerId)
        }
    }

    fun getValidAttackers(state: GameState, playerId: EntityId): List<EntityId> {
        val battlefield = state.getBattlefield()
        return battlefield.filter { entityId ->
            combatManager.isValidAttacker(state, entityId, playerId) &&
                !combatManager.isRestrictedFromAllDefenders(state, entityId, playerId)
        }
    }

    /** See [com.wingedsheep.engine.mechanics.combat.AttackPhaseManager.legalDefendersFor]. */
    fun legalDefendersFor(
        state: GameState,
        attackerId: EntityId,
        attackingPlayer: EntityId,
        candidates: List<EntityId>,
    ): List<EntityId> = combatManager.legalDefendersFor(state, attackerId, attackingPlayer, candidates)

    /**
     * "Attacks … during its controller's next turn if able" (Gideon, Battle-Forged): once the
     * untap step is done, every waiting [MustAttackNextTurnComponent] on a creature the active
     * player controls becomes this turn's marks, which cleanup removes. Read only now — after
     * phasing, before any combat — so the mark follows a change of control to the new controller's
     * next turn and a mark placed during its controller's own turn waits for the next one.
     */
    private fun activateNextTurnAttackMarks(state: GameState): GameState {
        val marked = state.getBattlefield().filter { state.getEntity(it)?.has<MustAttackNextTurnComponent>() == true }
        if (marked.isEmpty()) return state
        val projected = state.projectedState
        var newState = state
        for (creatureId in marked) {
            val controller = projected.getController(creatureId) ?: continue
            if (!newState.isActiveTurnFor(controller)) continue
            newState = newState.updateEntity(creatureId) { container ->
                val mark = container.get<MustAttackNextTurnComponent>() ?: return@updateEntity container
                var updated = container.without<MustAttackNextTurnComponent>()
                if (mark.anyDefender) updated = updated.with(MustAttackThisTurnComponent)
                if (!mark.defenders.isEmpty()) {
                    val existing = updated.get<MustAttackDefendersThisTurnComponent>()?.defenders
                    updated = updated.with(MustAttackDefendersThisTurnComponent(existing?.plus(mark.defenders) ?: mark.defenders))
                }
                updated
            }
        }
        return newState
    }

    /** See [com.wingedsheep.engine.mechanics.combat.AttackPhaseManager.boundAttackDefenders]. */
    fun boundAttackDefenders(state: GameState, attackingPlayer: EntityId): Map<EntityId, Set<EntityId>> =
        combatManager.boundAttackDefenders(state, attackingPlayer)

    fun getValidBlockers(state: GameState, playerId: EntityId): List<EntityId> {
        val battlefield = state.getBattlefield()
        val projected = state.projectedState

        return battlefield.filter { entityId ->
            val container = state.getEntity(entityId) ?: return@filter false
            container.get<CardComponent>() ?: return@filter false
            val controller = projected.getController(entityId)
            val projectedTypes = projected.getProjectedValues(entityId)?.types ?: emptySet()

            if ("CREATURE" !in projectedTypes || projected.isBattle(entityId) || controller !in state.sharedTurnTeam(playerId)) {
                return@filter false
            }

            if (TappedBlockBypass.tappedPreventsBlocking(state, entityId, cardRegistry, zones.predicateEvaluator)) {
                return@filter false
            }

            if (!combatManager.canCreatureBlockAnyAttacker(state, entityId, playerId)) {
                return@filter false
            }

            true
        }
    }

    fun getMandatoryAttackers(state: GameState, playerId: EntityId): List<EntityId> {
        return combatManager.getMandatoryAttackers(state, playerId)
    }

    fun getMandatoryBlockerAssignments(state: GameState, playerId: EntityId): Map<EntityId, List<EntityId>> {
        return combatManager.getMandatoryBlockerAssignments(state, playerId)
    }

    fun hasAttackingCreatures(state: GameState): Boolean {
        val battlefield = state.getBattlefield()
        return battlefield.any { entityId ->
            state.getEntity(entityId)?.has<AttackingComponent>() == true
        }
    }

    private fun hasCombatFirstStrikeOrDoubleStrike(state: GameState): Boolean {
        val projected = state.projectedState
        return state.getBattlefield().any { entityId ->
            val container = state.getEntity(entityId) ?: return@any false
            val isInCombat = container.has<AttackingComponent>() || container.has<BlockingComponent>()
            isInCombat && (projected.hasKeyword(entityId, Keyword.FIRST_STRIKE) || projected.hasKeyword(entityId, Keyword.DOUBLE_STRIKE))
        }
    }
}
