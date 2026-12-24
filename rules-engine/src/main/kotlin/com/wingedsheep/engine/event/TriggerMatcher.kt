package com.wingedsheep.engine.event

import com.wingedsheep.engine.handlers.predicates.matchesFilterTree
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.mechanics.layers.containsKeyword
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.handlers.predicates.isModified

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.ManaSpentReader
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaSpentOnSpellsThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.DrawStepFirstCard
import com.wingedsheep.sdk.scripting.AttackedDefenders
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TapSymbolInCost
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.ExploreReveal
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.evaluateWith
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent

/**
 * Contains shared trigger matching and predicate logic used by all detectors.
 */
class TriggerMatcher(
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator
) {
    private val targetFinder = com.wingedsheep.engine.handlers.TargetFinder(predicateEvaluator)

    /**
     * The activation-kind axes of [EventPattern.AbilityActivatedEvent] shared by the main loop and
     * the ATTACHED path: keyword, loyalty, once-only keyword (exhaust / power-up / boast), {T}-in-cost, and the mana-ability gate.
     */
    fun matchesActivationKind(state: GameState, trigger: EventPattern.AbilityActivatedEvent, event: AbilityActivatedEvent): Boolean {
        if (trigger.keywords.isNotEmpty() && event.keyword !in trigger.keywords) return false
        if (trigger.requireLoyalty && !event.isLoyalty) return false
        if (event.loyaltyCountersRemoved < trigger.minLoyaltyRemoved) return false
        if (trigger.requireXInCost && !event.hasXInCost) return false
        if (trigger.requireSacrificeInCost) {
            // Sacrifices are recorded on the activation they paid for, not on an outer
            // activation that spent mana produced by sacrificing a permanent.
            val id = event.abilityEntityId ?: return false
            if (state.getEntity(id)?.get<ActivatedAbilityOnStackComponent>()?.sacrificedPermanents.isNullOrEmpty()) return false
        }
        if (trigger.minimumManaSpent > 0) {
            val ability = event.abilityEntityId?.let { state.getEntity(it)?.get<ActivatedAbilityOnStackComponent>() }
            if ((ability?.manaSpent?.total ?: 0) < trigger.minimumManaSpent) return false
        }
        if (trigger.requireSacrificeInCost) {
            // Sacrifices are recorded on the activation they paid for, not on an outer
            // activation that spent mana produced by sacrificing a permanent.
            val id = event.abilityEntityId ?: return false
            if (state.getEntity(id)?.get<ActivatedAbilityOnStackComponent>()?.sacrificedPermanents.isNullOrEmpty()) return false
        }
        when (trigger.tapInCost) {
            TapSymbolInCost.WITH -> if (!event.costsTap) return false
            TapSymbolInCost.WITHOUT -> if (event.costsTap) return false
            null -> {}
        }
        return if (trigger.onceOnlyKind != null) {
            // Plain "whenever you activate an exhaust / boast ability" counts such a mana ability
            // too; only Pit Automaton's updated wording re-adds the exclusion.
            event.onceOnlyKind == trigger.onceOnlyKind && !(trigger.excludeManaAbilities && event.isManaAbility)
        } else {
            // Default "activates an ability that isn't a mana ability" (Flamescroll Celebrant):
            // the engine emits AbilityActivatedEvent for every activated ability, mana or not.
            // includeManaAbilities is the unqualified wording (Elrond, Moon-Reader) and the
            // Antiquities "without {T} in its activation cost" one, which count mana abilities.
            trigger.includeManaAbilities || !event.isManaAbility
        }
    }

    fun matchesTrigger(
        trigger: EventPattern,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        // ATTACHED triggers are generally handled by AttachmentTriggerDetector, not the main loop.
        // Combat exceptions need the full BlockersDeclaredEvent block map that the per-entity
        // attachment path never sees:
        //   - BecomesBlockedEvent, to fire once per matching blocker (Infiltration Lens)
        //   - BlocksOrBecomesBlockedByEvent, to find the equipped creature's combat partner
        //     (Barrow-Blade)
        //   - BecomesUnblockedEvent, whose "isn't blocked" is a negative over the whole map
        //     (Farrel's Mantle)
        //   - BlockEvent with an attackerFilter, to fire once per matching blocked attacker
        //     (Shield of the Righteous)
        if (binding == TriggerBinding.ATTACHED &&
            !(trigger is EventPattern.BlockEvent && trigger.attackerFilter != null) &&
            trigger !is EventPattern.BecomesBlockedEvent &&
            trigger !is EventPattern.BlocksOrBecomesBlockedByEvent &&
            trigger !is EventPattern.BecomesUnblockedEvent
        ) return false

        return when (trigger) {
            is EventPattern.AnyOf -> trigger.events.indices.any { index ->
                matchesTrigger(trigger.events[index], trigger.bindingAt(index, binding), event, sourceId, controllerId, state)
            }
            is EventPattern.ZoneChangeEvent -> matchesZoneChangeTrigger(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.DrawEvent -> matchesDrawEvent(trigger, event, sourceId, controllerId, state)
            // MillEvent is also the ModifyKeywordActionAmount announcement filter; as a trigger
            // it observes the cards a mill moved (CardsMilledEvent).
            is EventPattern.MillEvent -> {
                event is com.wingedsheep.engine.core.CardsMilledEvent &&
                    matchingMilledCards(trigger, event, sourceId, controllerId, state).isNotEmpty()
            }
            // ScryEvent / SurveilEvent are replacement-only patterns (ModifyKeywordActionAmount);
            // they never match a triggered ability. Applied at each action's announcement by
            // KeywordActionAmountModifier; "whenever you scry / surveil" is ScriedEvent /
            // SurveiledEvent.
            is EventPattern.ScryEvent,
            is EventPattern.SurveilEvent -> false
            // LearnEvent is replacement-only too (ReplaceKeywordAction, read by LearnEffectExecutor
            // through KeywordActionReplacements); no printed card triggers on learning.
            is EventPattern.LearnEvent -> false
            // DrawCardsEvent is a replacement-only pattern (ModifyDrawAmount for "N or more" draws);
            // it never matches a triggered ability. Checked at the draw announcement by
            // DrawReplacementDispatcher.checkDrawAmount.
            is EventPattern.DrawCardsEvent -> false
            is EventPattern.NthCardDrawnEvent -> {
                // Fires on CardsDrawnEvent when the drawing player's per-turn draw count
                // crosses the threshold inside this batch. The component is incremented
                // per individual draw in DrawCardPrimitive, so after the aggregate event
                // we have countAfter = CardsDrawnThisTurnComponent.count and
                // countBefore = countAfter - event.count.
                if (event !is CardsDrawnEvent) return false
                if (!matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)) return false
                val countAfter = state.getEntity(event.playerId)
                    ?.get<CardsDrawnThisTurnComponent>()
                    ?.count ?: 0
                val countBefore = countAfter - event.count
                countBefore < trigger.nthCard && trigger.nthCard <= countAfter
            }
            is EventPattern.CardRevealedFromDrawEvent -> {
                if (event !is CardRevealedFromDrawEvent) return false
                if (event.playerId != controllerId) return false
                // "Whenever you reveal … this way" is linked to its source's own reveal (CR 607.1).
                if (sourceId !in event.revealedBy) return false
                val filter = trigger.cardFilter ?: return true
                predicateEvaluator.matches(
                    state, state.projectedState, event.cardEntityId, filter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                )
            }
            is EventPattern.AttackEvent -> {
                event is AttackersDeclaredEvent &&
                    checkBinding(binding, sourceId, event.attackers) &&
                    attackPredicatesHold(trigger, binding, event, sourceId, controllerId, state)
            }
            is EventPattern.YouAttackEvent -> {
                if (event !is AttackersDeclaredEvent) return false
                // "Whenever you attack" — the controller's team is attacking (CR 805.10a). Only
                // the active player (team) declares attackers, so `player` reads the active turn
                // the way step triggers do: Each is any declaration ("two or more creatures
                // attack"), EachOpponent is an opposing team's.
                if (!matchesPlayerForStep(trigger.player, controllerId, state)) return false
                if (trigger.attackedPlayer != null) {
                    return attackedPlayersFor(trigger, event, sourceId, controllerId, state).isNotEmpty()
                }
                youAttackAttackers(trigger, event, sourceId, controllerId, state).size >= trigger.minAttackers
            }
            is EventPattern.LandPlayedEvent -> {
                // "Whenever you play a land …" (Shadow of the Goblin) / "whenever a player plays a
                // land …" (Cemetery Gatekeeper). ANY-binding player trigger scoped by `player`,
                // reading the same vocabulary as the SpellCastEvent branch above so the two compose
                // under an AnyOf. `fromZone` requires lands played from that zone (Pia Nalaar: from
                // exile); `fromZoneOtherThan` excludes lands played from that zone (Shadow: not from hand).
                if (event !is com.wingedsheep.engine.core.LandPlayedEvent) return false
                if (!matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)) return false
                (trigger.fromZone == null || event.fromZone == trigger.fromZone) &&
                    (trigger.fromZoneOtherThan == null || event.fromZone != trigger.fromZoneOtherThan)
            }
            is EventPattern.CreaturesAttackYouEvent ->
                if (trigger.defenders == AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL) {
                    attackedPlaneswalkersYouControl(trigger, event, controllerId, state).isNotEmpty()
                } else {
                    attackersAgainstYou(trigger, event, sourceId, controllerId, state).size >= trigger.minAttackers
                }
            is EventPattern.CreaturesAttackYourOpponentEvent -> matchesCreaturesAttackYourOpponentEvent(trigger, event, controllerId, state)
            is EventPattern.BlockEvent -> matchesBlockEvent(trigger, binding, event, sourceId, state)
            is EventPattern.BecomesBlockedEvent -> matchesBecomesBlockedEvent(trigger, binding, event, sourceId, state)
            is EventPattern.BecomesUnblockedEvent -> matchesBecomesUnblockedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.StateConditionMetEvent -> {
                // Synthetic — never matched against real events. State triggers fire via
                // StateTriggerPoller which produces PendingTriggers directly.
                false
            }
            is EventPattern.BlocksOrBecomesBlockedByEvent -> matchesBlocksOrBecomesBlockedByEvent(trigger, binding, event, sourceId, state)
            is EventPattern.DealsDamageEvent -> {
                // SELF-bound DealsDamageEvent handled separately in detectDamageSourceTriggers
                // Non-self (observer triggers like "whenever a creature deals damage to you") handled in
                // detectDamageToControllerTriggers and detectSubtypeDamageToPlayerTriggers
                false
            }
            is EventPattern.DamageReceivedEvent -> matchesDamageReceivedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.SpellCastEvent -> matchesSpellCastEvent(trigger, event, sourceId, controllerId, state)
            // "Whenever you copy a spell" — a copy isn't cast (CR 707.10), so only the copy event
            // reaches here; the player is the copy's controller.
            is EventPattern.SpellCopiedEvent -> {
                event is com.wingedsheep.engine.core.SpellCopiedEvent &&
                    matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId) &&
                    matchesSpellFilter(trigger.spellFilter, event.copyEntityId, event.controllerId, state, sourceId, controllerId)
            }
            is EventPattern.NthSpellCastEvent -> matchesNthSpellCastEvent(trigger, event, sourceId, controllerId, state)
            is EventPattern.CastThisSpellEvent -> {
                // "When you cast this spell" — fires on the spell's own cast while on the stack.
                // detectSelfCastTriggers only invokes the matcher for the spell being cast, so
                // this just confirms the event is that very spell's cast (intervening-if, if any,
                // is enforced separately by filterByTriggerCondition per CR 603.4).
                event is SpellCastEvent && event.spellEntityId == sourceId
            }
            is EventPattern.ExpendEvent -> matchesExpendEvent(trigger, event, sourceId, controllerId, state)
            is EventPattern.SpellOrAbilityOnStackEvent -> matchesSpellOrAbilityOnStackEvent(trigger, event, state)
            is EventPattern.AbilityActivatedEvent -> matchesAbilityActivatedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.AbilityTriggeredEvent -> {
                if (event !is AbilityTriggeredEvent) return false
                if (!matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)) return false
                // "attacking / a permanent entering causes a triggered ability to trigger", "the final
                // chapter ability of a Saga you control triggers": only fire
                // for abilities the engine stamped with that cause (see TriggerProcessor.triggerCauseOf).
                val cause = trigger.cause
                if (cause != null && event.triggerCause != cause) return false
                // sourceFilter: the permanent whose ability triggered must match (null = any).
                val sourceFilter = trigger.sourceFilter
                if (sourceFilter != null) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    if (!predicateEvaluator.matches(
                            state, state.projectedState, event.sourceId, sourceFilter, predicateContext
                        )
                    ) return false
                }
                true
            }
            is EventPattern.CycleEvent -> {
                event is CardCycledEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (binding != TriggerBinding.SELF || event.cardId == sourceId) &&
                    (!trigger.firstTimeEachTurn || event.firstThisTurn)
            }
            is EventPattern.GiftGivenEvent -> {
                event is GiftGivenEvent &&
                    matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)
            }
            is EventPattern.CommitCrimeEvent -> {
                event is CommitCrimeEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.DayNightChangedEvent -> {
                // CR 731.1a: "day becomes night or night becomes day" means losing one designation
                // and gaining the other — the game's first designation (from neither) is not one.
                event is com.wingedsheep.engine.core.DayNightChangedEvent && event.oldDesignation != null
            }
            is EventPattern.BecomesPlottedEvent -> {
                // "When this card becomes plotted" triggers fire on a card that is now in exile,
                // not on the battlefield, so the index-driven main loop never reaches them.
                // TriggerDetector.detectPlottedCardTriggers handles them directly; returning false
                // here keeps the regular loop from double-firing or mis-binding them.
                false
            }
            is EventPattern.EnlistedEvent ->
                event is com.wingedsheep.engine.core.EnlistedEvent && event.attackerId == sourceId
            is EventPattern.ExertedEvent -> {
                // asItAttacks = the "when you do" linked to ExertAsItAttacks (CR 607.2h): only an
                // exert chosen as an optional attack cost, never a Costs.Exert payment.
                if (event !is com.wingedsheep.engine.core.ExertedEvent) return false
                if (trigger.asItAttacks && !event.asItAttacks) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.entityId == sourceId) return false
                if (!matchesPlayer(state, trigger.exertedBy, event.exertedBy, controllerId, sourceId)) return false
                trigger.filter == GameObjectFilter.Any || predicateEvaluator.matches(
                    state, state.projectedState, event.entityId, trigger.filter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                )
            }
            is EventPattern.BecameSaddledEvent -> {
                // Saddled permanents stay on the battlefield (CR 702.171b), so this matches in the
                // regular battlefield trigger loop. SELF binding must match the saddled permanent.
                if (event !is com.wingedsheep.engine.core.BecameSaddledEvent) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                // "for the first time each turn" intervening-if — only the first saddle this turn.
                if (trigger.firstTimeEachTurn && !event.firstThisTurn) return false
                if (trigger.filter != GameObjectFilter.Any) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, trigger.filter, predicateContext
                    )
                } else true
            }
            is EventPattern.BecameCrewedEvent -> {
                // A crewed Vehicle stays on the battlefield, so this matches in the regular
                // battlefield trigger loop. SELF binding must match the crewed Vehicle.
                if (event !is com.wingedsheep.engine.core.BecameCrewedEvent) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                if (trigger.firstTimeEachTurn && !event.firstThisTurn) return false
                if (trigger.filter != GameObjectFilter.Any) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, trigger.filter, predicateContext
                    )
                } else true
            }
            is EventPattern.BecameRenownedEvent -> {
                // A renowned creature stays on the battlefield (CR 702.112b), so this matches in
                // the regular battlefield trigger loop, the same as the saddled designation. SELF
                // binding must match the creature that became renowned (Relic Seeker).
                if (event !is com.wingedsheep.engine.core.BecameRenownedEvent) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                if (trigger.filter != GameObjectFilter.Any) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, trigger.filter, predicateContext
                    )
                } else true
            }
            is EventPattern.BecameMonstrousEvent -> {
                // A monstrous permanent stays on the battlefield (CR 701.37b), so this matches in
                // the regular battlefield trigger loop, like renowned. SELF binding must match the
                // permanent that became monstrous (Ember Swallower).
                if (event !is com.wingedsheep.engine.core.BecameMonstrousEvent) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                if (trigger.filter != GameObjectFilter.Any) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, trigger.filter, predicateContext
                    )
                } else true
            }
            is EventPattern.CrewsEvent ->
                event is com.wingedsheep.engine.core.CrewOrSaddleContributionEvent &&
                    event.kind == com.wingedsheep.engine.core.CrewOrSaddleKind.CREW &&
                    binding == TriggerBinding.SELF &&
                    event.contributorId == sourceId
            is EventPattern.SaddlesEvent ->
                event is com.wingedsheep.engine.core.CrewOrSaddleContributionEvent &&
                    event.kind == com.wingedsheep.engine.core.CrewOrSaddleKind.SADDLE &&
                    binding == TriggerBinding.SELF &&
                    event.contributorId == sourceId
            is EventPattern.BecomesAttachedEvent -> matchesBecomesAttachedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.BecomesUnattachedEvent -> matchesBecomesUnattachedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.TargetsChosenEvent -> {
                event is com.wingedsheep.engine.core.TargetsChosenEvent &&
                    matchesPlayer(state, trigger.player, event.chooserId, controllerId, sourceId)
            }
            is EventPattern.RoomFullyUnlockedEvent -> {
                event is RoomFullyUnlockedEvent &&
                    matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)
            }
            is EventPattern.DoorUnlockedEvent -> {
                // Face-scoped "When you unlock this door" triggers (CR 709.5h) are handled
                // by TriggerDetector.detectDoorUnlockedTriggers, which knows the source face
                // of each face-script ability. Returning false here keeps the regular index
                // loop from firing them on the wrong face.
                false
            }
            is EventPattern.TapEvent -> matchesTapEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.UntapEvent -> {
                if (event !is UntappedEvent) return false
                // Batch ("one or more become untapped") triggers fire once per untap batch, handled
                // by detectUntapBatchTriggers — never once per event here.
                if (trigger.batch) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                val filter = trigger.filter
                if (filter != null) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, filter, predicateContext
                    )
                } else true
            }
            EventPattern.PhasesOutEvent -> event is PhasedOutEvent && when (binding) {
                TriggerBinding.ANY -> true
                TriggerBinding.OTHER -> event.entityId != sourceId
                else -> event.entityId == sourceId
            }
            is EventPattern.PhasesInEvent -> {
                if (event !is PhasedInEvent) return false
                if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.entityId == sourceId) return false
                val filter = trigger.filter
                if (filter != null) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    predicateEvaluator.matches(
                        state, state.projectedState, event.entityId, filter, predicateContext
                    )
                } else true
            }
            is EventPattern.PermanentTappedForMana -> {
                if (event !is PermanentTappedForManaEvent) return false
                if (binding == TriggerBinding.SELF && event.permanentId != sourceId) return false
                if (!matchesPlayer(state, trigger.player, event.tapperId, controllerId, sourceId)) return false
                val filter = trigger.permanentFilter ?: return true
                event.lastKnown?.let {
                    predicateEvaluator.matchesSnapshot(
                        state, it, filter,
                        com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                    )
                } ?: matchesPermanentFilter(state, filter, event.permanentId, sourceId, controllerId)
            }
            // SELF only: "whenever a mana ability of this creature resolves", whoever activated it.
            is EventPattern.ManaAbilityResolved ->
                event is com.wingedsheep.engine.core.ManaAbilityResolvedEvent && event.sourceId == sourceId
            is EventPattern.LifeGainEvent -> {
                event is LifeChangedEvent &&
                    event.reason == com.wingedsheep.engine.core.LifeChangeReason.LIFE_GAIN &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.firstTimeEachTurn || event.firstThisTurn)
            }
            EventPattern.VotingFinished -> event is com.wingedsheep.engine.core.VotingFinishedEvent
            is EventPattern.RingTemptedEvent -> {
                event is com.wingedsheep.engine.core.RingTemptedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.requireBearerChosen || event.bearerId != null)
            }
            is EventPattern.VenturedIntoDungeonEvent -> {
                event is com.wingedsheep.engine.core.VenturedIntoDungeonEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.DungeonCompletedEvent -> {
                event is com.wingedsheep.engine.core.DungeonCompletedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            // Retaking the initiative still triggers (CR 726.5); becoming the monarch again emits
            // no event at all, so a monarch match is always a real hand-off (CR 725.3).
            is EventPattern.DesignationTakenEvent -> when (trigger.designation) {
                com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE ->
                    event is com.wingedsheep.engine.core.InitiativeTakenEvent &&
                        matchesPlayer(state, trigger.player, event.newHolderId, controllerId, sourceId)
                com.wingedsheep.sdk.core.PlayerDesignation.MONARCH ->
                    event is com.wingedsheep.engine.core.MonarchChangedEvent &&
                        event.newMonarchId != null &&
                        matchesPlayer(state, trigger.player, event.newMonarchId, controllerId, sourceId)
            }
            is EventPattern.ClashedEvent -> {
                // Both participants clash, so the event names the player it is *about* rather
                // than the clash's initiator (Entangling Trap's ruling). `requireWin` is the
                // "and win" half of Sylvan Echoes' wording, checked here on the trigger rather
                // than gated inside its effect.
                event is com.wingedsheep.engine.core.ClashedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.requireWin || event.won)
            }
            is EventPattern.ScriedEvent -> {
                event is com.wingedsheep.engine.core.ScriedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.SurveiledEvent -> {
                event is com.wingedsheep.engine.core.SurveiledEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.firstTimeEachTurn || event.firstThisTurn)
            }
            is EventPattern.DilemmaFacedEvent -> {
                event is com.wingedsheep.engine.core.DilemmaFacedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ProliferatedEvent -> {
                event is com.wingedsheep.engine.core.ProliferatedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ScriedOrSurveiledEvent -> when (event) {
                is com.wingedsheep.engine.core.ScriedEvent ->
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
                is com.wingedsheep.engine.core.SurveiledEvent ->
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
                else -> false
            }
            is EventPattern.DiscoveredEvent -> {
                event is com.wingedsheep.engine.core.DiscoveredEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.EvidenceCollectedEvent -> {
                event is com.wingedsheep.engine.core.EvidenceCollectedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ForagedEvent -> {
                // The forager rides the event rather than being read off the source: a forage paid
                // as a cost belongs to whoever paid, which need not be the source's controller.
                event is com.wingedsheep.engine.core.ForagedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ForetoldEvent -> {
                event is com.wingedsheep.engine.core.ForetoldEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.InvestigatedEvent -> {
                event is com.wingedsheep.engine.core.InvestigatedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.firstTimeEachTurn || event.firstThisTurn)
            }
            is EventPattern.CaseSolvedEvent -> {
                // The solving player rides the event (the Case's controller when its "To solve"
                // trigger resolved), so a Case sacrificed by its own Solved ability still credits
                // the right player here.
                event is com.wingedsheep.engine.core.CaseSolvedEvent &&
                    matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)
            }
            is EventPattern.ExploredEvent -> matchesExploredEvent(trigger, event, sourceId, controllerId, state)
            is EventPattern.ConnivedEvent -> matchesConnivedEvent(trigger, event, sourceId, controllerId, state)
            is EventPattern.FoughtEvent -> {
                // Detection runs before state-based actions, so a fighter the fight's damage kills is
                // still on the battlefield here and the filter reads the live object. One that a later
                // step of the same resolution moved away ("fights, then …") is read off the battlefield.
                if (event !is com.wingedsheep.engine.core.CreatureFoughtEvent) return false
                if (binding == TriggerBinding.SELF && event.creatureId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.creatureId == sourceId) return false
                trigger.filter == GameObjectFilter.Any || predicateEvaluator.matches(
                    state, state.projectedState, event.creatureId, trigger.filter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                )
            }
            is EventPattern.ExploitedEvent -> {
                if (event !is com.wingedsheep.engine.core.ExploitedEvent) return false
                // SELF: the exploiter is this permanent (a creature's own "when it exploits" payoff —
                // though the DSL bakes those into the reflexive, so watchers are the common case).
                // OTHER: any exploiter but this permanent. ANY: no restriction.
                if (binding == TriggerBinding.SELF && event.exploiterId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.exploiterId == sourceId) return false
                // "a creature you control exploits ..." scopes on the EXPLOITER's controller.
                if (!matchesPlayer(state, trigger.player, event.exploiterControllerId, controllerId, sourceId)) return false
                // "exploits a NONTOKEN creature" (Skull Skaab): reject when the sacrificed
                // permanent was a token (last-known info captured before the zone change).
                if (trigger.requireNontokenExploited && event.sacrificedWasToken) return false
                true
            }
            is EventPattern.RandomChoiceEvent -> event is com.wingedsheep.engine.core.PlayerActionTakenEvent &&
                event.randomChoice && matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            is EventPattern.CoinFlippedEvent ->
                event is com.wingedsheep.engine.core.CoinFlipEvent && !event.ignored &&
                    (trigger.won == null || trigger.won == event.won) &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            is EventPattern.DieRolledEvent -> matchesDieRolledEvent(trigger, event, sourceId, controllerId, state)
            is EventPattern.KeywordCostPaidEvent -> matchesKeywordCostPaidEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.TrainedEvent -> {
                if (event !is com.wingedsheep.engine.core.TrainedEvent) return false
                // "When THIS creature trains" (Savior of Ollenbock): SELF binding restricts to the
                // ability's own source. OTHER would be "another creature you control trains"; ANY has
                // no restriction. The emit already gates on a counter actually landing (CR 702.149c),
                // so any TrainedEvent that reaches here is a genuine train.
                if (binding == TriggerBinding.SELF && event.trainedId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.trainedId == sourceId) return false
                true
            }
            is EventPattern.EvolvedEvent -> {
                if (event !is com.wingedsheep.engine.core.EvolvedEvent) return false
                // "Whenever THIS creature evolves" (Watchful Radstag): same binding rules as
                // TrainedEvent; the emit already gates on a counter actually landing (CR 702.100b).
                if (binding == TriggerBinding.SELF && event.evolvedId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.evolvedId == sourceId) return false
                true
            }
            is EventPattern.ChampionedEvent -> {
                if (event !is com.wingedsheep.engine.core.ChampionedEvent) return false
                // "When a Faerie is championed with THIS creature" (Mistbind Clique): SELF binding
                // restricts to the ability's own source — the *championing* permanent, not the one
                // that was exiled. OTHER would be "championed with another permanent you control";
                // ANY has no restriction. The emit already gates on a permanent actually reaching
                // exile (CR 702.72c), so any ChampionedEvent reaching here is a genuine champion.
                if (binding == TriggerBinding.SELF && event.championId != sourceId) return false
                if (binding == TriggerBinding.OTHER && event.championId == sourceId) return false
                true
            }
            is EventPattern.BendPerformedEvent -> {
                event is com.wingedsheep.engine.core.BendPerformedEvent &&
                    event.bendType in trigger.types &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ManifestedDreadEvent -> {
                event is com.wingedsheep.engine.core.ManifestedDreadEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.BecomesTargetEvent -> {
                // "One or more … become the target" fires once per targeting object, in
                // TriggerDetector.detectBecomesTargetBatchTriggers — never once per target here.
                !trigger.batch && event is BecomesTargetEvent &&
                    matchesBecomesTargetTrigger(trigger, binding, event, sourceId, controllerId, state)
            }
            is EventPattern.MutateEvent -> {
                if (event !is com.wingedsheep.engine.core.MutatedEvent) return false
                if (binding == TriggerBinding.SELF) return event.permanentId == sourceId
                if (binding == TriggerBinding.OTHER && event.permanentId == sourceId) return false
                // "a creature you control mutates" — the merge has already happened by detection
                // time, so the projected state holds the merged permanent's characteristics.
                trigger.filter == GameObjectFilter.Any || predicateEvaluator.matches(
                    state,
                    state.projectedState,
                    event.permanentId,
                    trigger.filter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                )
            }
            is EventPattern.TurnFaceUpEvent -> {
                event is TurnFaceUpEvent && (binding != TriggerBinding.SELF || event.entityId == sourceId)
            }
            is EventPattern.CreatureTurnedFaceUpEvent -> {
                if (event !is TurnFaceUpEvent) return false
                if (!matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)) return false
                // "a Detective you control is turned face up" — the filter reads the permanent's
                // post-flip characteristics, which is what the projected state already holds by
                // detection time (the flip has happened; the event is the notification).
                if (trigger.filter != GameObjectFilter.Any) {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = controllerId,
                        sourceId = sourceId
                    )
                    if (!predicateEvaluator.matches(
                            state,
                            state.projectedState,
                            event.entityId,
                            trigger.filter,
                            predicateContext
                        )
                    ) {
                        return false
                    }
                }
                true
            }
            is EventPattern.TransformEvent -> matchesTransformEvent(trigger, binding, event, sourceId, controllerId, state)
            // These are handled separately in their own detect* methods
            is EventPattern.ControlChangeEvent -> false
            // Phase/step triggers are handled separately
            is EventPattern.TurnBeginEvent -> false // replacement-only, before any turn begins
            is EventPattern.DestroyEvent -> false // replacement-only
            is EventPattern.StepEvent -> false
            // Creature-dealt-damage-by-source-dies triggers are handled separately
            is EventPattern.CreatureDealtDamageBySourceDiesEvent -> false
            is EventPattern.DamagePreventedEvent ->
                event is com.wingedsheep.engine.core.DamagePreventedEvent && event.prevented &&
                    event.amount > 0 && trigger.player?.let {
                        matchesPlayer(state, it, event.recipientId, controllerId, sourceId)
                    } == true
            is EventPattern.CardPlayedFromPermissionEvent -> false
            // Replacement-effect-only events never match as triggers
            is EventPattern.DamageEvent -> false
            is EventPattern.CounterPlacementEvent -> false
            // "Whenever you create a token" (Mirkwood Bats) — fires per token created (CR's
            // singular templating), matched against each token-creation ZoneChangeEvent.
            is EventPattern.TokenCreationEvent -> matchesTokenCreationTrigger(trigger, event, controllerId, state)
            is EventPattern.LifeLossEvent -> {
                // Batch ("one or more … lose [exactly N] life") triggers fire once per batch,
                // handled by detectLifeLossBatchTriggers — never once per event here.
                !trigger.batch &&
                event is LifeChangedEvent &&
                    event.reason != com.wingedsheep.engine.core.LifeChangeReason.LIFE_GAIN &&
                    event.oldLife > event.newLife &&
                    (!trigger.causedByYourEffectOnly || event.causeControllerId == controllerId) &&
                    (trigger.exactAmount == null || event.oldLife - event.newLife == trigger.exactAmount) &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (!trigger.firstTimeEachTurn || event.firstThisTurn)
            }
            // "Whenever you pay life" (Font of Agonies) — only the LifeChangedEvent a payment produces
            // (CR 119.4), never damage or a "loses N life" effect. A payment Ashiok replaced
            // with a library exile produced no such event, so it isn't a life payment and never fires.
            is EventPattern.LifePaymentEvent -> {
                event is LifeChangedEvent &&
                    event.reason == com.wingedsheep.engine.core.LifeChangeReason.PAYMENT &&
                    event.oldLife > event.newLife &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.PlayerLostGameEvent -> {
                event is com.wingedsheep.engine.core.PlayerLostEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                    (trigger.requiredCounter?.let { type ->
                        (state.getEntity(event.playerId)
                            ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
                            ?.getCount(type) ?: 0) > 0
                    } ?: true)
            }
            is EventPattern.DiscardEvent -> {
                // A SELF-bound discard trigger ("when you discard this card", Titanbones) belongs to
                // the discarded card itself and is detected by `detectSelfDiscardTriggers`. The same
                // card sitting on the battlefield wasn't discarded, so it must not fire off another
                // card's discard.
                binding != TriggerBinding.SELF &&
                    event is CardsDiscardedEvent &&
                    matchingDiscardedCards(trigger, event, sourceId, controllerId, state).isNotEmpty()
            }
            is EventPattern.SearchLibraryEvent -> {
                event is com.wingedsheep.engine.core.LibrarySearchedEvent &&
                    matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
            }
            is EventPattern.ShuffleLibraryEvent -> {
                // "a *spell or ability* causes a player to shuffle" — the game-rules shuffles
                // (game setup, mulligan) carry their own cause and must never fire this.
                event is com.wingedsheep.engine.core.LibraryShuffledEvent &&
                    event.cause == com.wingedsheep.engine.core.ShuffleCause.SPELL_OR_ABILITY &&
                    when (trigger.player) {
                        Player.ControllerOfCause -> event.playerId == event.causeControllerId
                        else -> matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId)
                    }
            }
            // ExtraTurnEvent is only used as a replacement effect filter, not a trigger
            is EventPattern.ExtraTurnEvent -> false
            // "Whenever a spell or ability [counterer] controls counters a spell" (Baral). A spell
            // that can't be countered, or one Guile exiles instead, emits no SpellCounteredEvent.
            is EventPattern.CounterSpellEvent -> {
                event is com.wingedsheep.engine.core.SpellCounteredEvent &&
                    event.countererId != null &&
                    matchesPlayer(state, trigger.counterer, event.countererId, controllerId, sourceId)
            }
            // Batching trigger — handled in detectLibraryToGraveyardBatchTriggers
            is EventPattern.CardsPutIntoGraveyardFromLibraryEvent -> false
            // Batching trigger handled separately by detectAnyToGraveyardBatchTriggers
            is EventPattern.CardsPutIntoGraveyardEvent -> false
            // Leave-graveyard batch triggers are handled by detectCardsLeftGraveyardBatchTriggers
            is EventPattern.CardsLeftYourGraveyardEvent -> false
            // Exile batch triggers are handled by detectCardsPutIntoExileBatchTriggers
            is EventPattern.CardsPutIntoExileEvent -> false
            // Sacrifice batch triggers are handled by detectSacrificeBatchTriggers
            is EventPattern.PermanentsSacrificedEvent -> false
            // Combat damage batch triggers are handled by detectCombatDamageBatchTriggers
            is EventPattern.OneOrMoreDealCombatDamageToPlayerEvent -> false
            is EventPattern.OneOrMoreDealCombatDamageToYouEvent -> false
            is EventPattern.OpponentsDealtCombatDamageEvent -> false
            // Leave battlefield without dying batch triggers are handled by detectLeaveBattlefieldWithoutDyingBatchTriggers
            is EventPattern.LeaveBattlefieldWithoutDyingEvent -> false
            // Creatures-you-control-die batch triggers are handled by detectCreaturesDiedBatchTriggers
            is EventPattern.CreaturesYouControlDiedEvent -> false
            // Enter battlefield batch triggers are handled by detectPermanentsEnteredBatchTriggers
            is EventPattern.PermanentsEnteredEvent -> false
            is EventPattern.CountersPlacedEvent -> {
                if (event !is CountersAddedEvent) return false
                // Batch ("one or more counters on one or more permanents") triggers fire once per
                // placement batch, handled by detectCountersPlacedBatchTriggers — never once per
                // event here.
                if (trigger.batch) return false
                matchesCountersPlacedAxes(trigger, event, binding, sourceId, controllerId, state)
            }
            is EventPattern.CountersRemovedEvent -> matchesCountersRemovedEvent(trigger, binding, event, sourceId, controllerId, state)
            is EventPattern.SagaChapterResolvedEvent -> {
                if (event !is SagaChapterResolvedEvent) return false
                // "of a Saga you control" — the resolving Saga's controller must match the
                // observer (Tom's controller). Player.You is the only meaningful selector here.
                if (!matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)) return false
                if (trigger.finalChapterOnly && !event.isFinalChapter) return false
                true
            }
        }
    }

    // Branches of [matchesTrigger], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    private fun matchesDrawEvent(
        trigger: EventPattern.DrawEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        return event is CardsDrawnEvent && matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
            trigger.cyclingOf.let { cyclingOf ->
                cyclingOf == null || event.cycledCardId?.let { cycled ->
                    predicateEvaluator.matches(
                        state, state.projectedState, cycled, cyclingOf,
                        com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
                    )
                } == true
            }
    }

    private fun matchesCreaturesAttackYourOpponentEvent(
        trigger: EventPattern.CreaturesAttackYourOpponentEvent,
        event: EngineGameEvent,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is AttackersDeclaredEvent) return false
        // Count attackers declared against an opponent *player* of the controller (not the
        // controller, and not a planeswalker — opponent ids are players). Party Dude L3.
        val opponents = state.getOpponents(controllerId).toSet()
        val attackingAnOpponent = event.attackers.count { attackerId ->
            val defenderId = state.getEntity(attackerId)
                ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
                ?.defenderId
            defenderId != null && defenderId in opponents
        }
        return attackingAnOpponent >= trigger.minAttackers
    }

    private fun matchesBlockEvent(
        trigger: EventPattern.BlockEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
        // "Whenever equipped creature blocks a creature" — the host is the blocker.
        val blockerId = when {
            binding == TriggerBinding.SELF -> sourceId
            binding == TriggerBinding.ATTACHED && trigger.attackerFilter != null ->
                state.getEntity(sourceId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId ?: return false
            else -> return true
        }
        // CR 509.3a-b: a creature put onto the battlefield blocking never "blocks".
        if (blockerId in event.enteredBlockers) return false
        val added = event.blockers[blockerId].orEmpty().size
        if (trigger.attackerFilter != null) return added > 0 &&
            (event.blockedCounts[blockerId] ?: 0) >= trigger.minBlockedAttackers
        val before = event.previousBlockedCounts[sourceId] ?: 0
        return if (trigger.minBlockedAttackers == 1) sourceId in event.newBlockers
        else before < trigger.minBlockedAttackers && (event.blockedCounts[sourceId] ?: 0) >= trigger.minBlockedAttackers
    }

    private fun matchesBecomesBlockedEvent(
        trigger: EventPattern.BecomesBlockedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
        if (binding != TriggerBinding.SELF && binding != TriggerBinding.ATTACHED) return true
        val combatCreatureId = if (binding == TriggerBinding.ATTACHED) {
            state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId ?: return false
        } else sourceId
        return if (trigger.filter == null) combatCreatureId in event.newlyBlockedAttackers
        else event.blockers.values.any { combatCreatureId in it }
    }

    private fun matchesBecomesUnblockedEvent(
        trigger: EventPattern.BecomesUnblockedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        // CR 509.3g: fires for an attacker with no creatures declared as blockers.
        // We piggyback on BlockersDeclaredEvent (emitted once at end of
        // declare-blockers): SELF matches when sourceId is an attacker this combat
        // AND is absent from every blocker's blocked-attackers list.
        if (event !is BlockersDeclaredEvent) return false
        // ANY / OTHER ("whenever a Rogue you control attacks and isn't blocked") match when
        // some unblocked attacker passes the filter; the detector fans out one trigger per
        // such attacker (unblockedAttackersMatching).
        if (binding == TriggerBinding.ANY || binding == TriggerBinding.OTHER) {
            return unblockedAttackersMatching(trigger, binding, event, sourceId, controllerId, state).isNotEmpty()
        }
        if (binding != TriggerBinding.SELF && binding != TriggerBinding.ATTACHED) return false
        // ATTACHED reads the combat relationships against the enchanted/equipped creature
        // (Farrel's Mantle); the trigger's source stays the Aura/Equipment.
        val combatCreatureId = if (binding == TriggerBinding.ATTACHED) {
            state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId ?: return false
        } else sourceId
        return isUnblockedBy(event, combatCreatureId, state)
    }

    private fun matchesBlocksOrBecomesBlockedByEvent(
        trigger: EventPattern.BlocksOrBecomesBlockedByEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        state: GameState,
    ): Boolean {
        // Basic match: it's a BlockersDeclaredEvent and the relevant creature is involved
        // in combat. Per-partner trigger creation happens in detectTriggersForEvent.
        // SELF: the source creature itself; ATTACHED: the source's equipped/enchanted
        // creature (Barrow-Blade). Other bindings don't apply.
        if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
        val combatCreatureId = when (binding) {
            TriggerBinding.SELF -> sourceId
            TriggerBinding.ATTACHED -> state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId ?: return false
            else -> return false
        }
        if (trigger.oncePerCombat && trigger.partnerFilter == null && combatCreatureId !in event.newBlockers &&
            combatCreatureId !in event.newlyBlockedAttackers) return false
        return (combatCreatureId in event.blockers.keys && combatCreatureId !in event.enteredBlockers) ||
            event.blockers.values.any { it.contains(combatCreatureId) }
    }

    private fun matchesDamageReceivedEvent(
        trigger: EventPattern.DamageReceivedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        // The recipient form ("is dealt damage") matches in the main loop; the per-source
        // form ("a source deals damage to this") is detectDamagedBySourceTriggers' alone.
        if (trigger.source != null) return false
        if (event !is DamageDealtEvent || !matchesDamageType(trigger.damageType, event)) return false
        if (binding == TriggerBinding.SELF) return event.targetId == sourceId
        if (binding == TriggerBinding.OTHER && event.targetId == sourceId) return false
        // Observer form: the damaged permanent must match the recipient filter. A player
        // recipient never matches an object filter.
        val recipient = trigger.recipient ?: return true
        return state.getEntity(event.targetId)?.get<CardComponent>() != null &&
            predicateEvaluator.matches(
                state, state.projectedState, event.targetId, recipient,
                com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
            )
    }

    private fun matchesSpellCastEvent(
        trigger: EventPattern.SpellCastEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        return event is SpellCastEvent &&
            matchesPlayer(state, trigger.player, event.casterId, controllerId, sourceId) &&
            matchesSpellFilter(trigger.spellFilter, event, state, sourceId, controllerId) &&
            trigger.requires.all { matchesSpellCastPredicate(it, event, state, sourceId, controllerId) }
    }

    private fun matchesNthSpellCastEvent(
        trigger: EventPattern.NthSpellCastEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        // Fires on SpellCastEvent when the casting player's per-turn spell count
        // reaches exactly the specified threshold (e.g., 2 for "second spell").
        if (event !is SpellCastEvent) return false
        if (!matchesPlayer(state, trigger.player, event.casterId, controllerId, sourceId)) return false
        val spellFilter = trigger.spellFilter
        val currentCount = if (spellFilter == null) {
            state.playerSpellsCastThisTurn[event.casterId] ?: 0
        } else {
            // "their first noncreature spell each turn" — the ordinal runs over matching
            // spells only, so count the caster's cast records instead of the flat total.
            // CastSpellHandler appends the spell being cast before triggers are detected,
            // so this count includes it and the `== nthSpell` comparison stays the same.
            val records = state.spellsCastThisTurnByPlayer[event.casterId] ?: emptyList()
            // The spell being cast must itself match: a creature spell cast after the first
            // noncreature one would otherwise see that count still at 1 and fire again.
            val thisCast = records.lastOrNull { it.sourceEntityId == event.spellEntityId }
            val context = PredicateContext(controllerId = event.casterId)
            if (thisCast == null || !predicateEvaluator.matchesFilter(thisCast, spellFilter, context, state)) return false
            records.take(records.indexOfLast { it === thisCast } + 1).count {
                predicateEvaluator.matchesFilter(it, spellFilter, context, state)
            }
        }
        return currentCount == trigger.nthSpell
    }

    private fun matchesExpendEvent(
        trigger: EventPattern.ExpendEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        // Expend triggers when cumulative mana spent on spells this turn
        // crosses the threshold. Fires on SpellCastEvent only.
        // Detects the "crossing": previous total < threshold <= new total.
        if (event !is SpellCastEvent) return false
        if (!matchesPlayer(state, trigger.player, event.casterId, controllerId, sourceId)) return false

        val playerEntity = state.getEntity(event.casterId) ?: return false
        val manaComponent = playerEntity.get<ManaSpentOnSpellsThisTurnComponent>()
            ?: return false
        val currentTotal = manaComponent.totalSpent
        val spentThisCast = event.totalManaSpent
        val previousTotal = currentTotal - spentThisCast
        // Trigger if we just crossed the threshold with this cast
        return previousTotal < trigger.threshold && currentTotal >= trigger.threshold
    }

    private fun matchesSpellOrAbilityOnStackEvent(
        trigger: EventPattern.SpellOrAbilityOnStackEvent,
        event: EngineGameEvent,
        state: GameState,
    ): Boolean {
        // Intervening-if: only trigger if the spell/ability has a single target
        val stackEntityId = when (event) {
            is SpellCastEvent -> event.spellEntityId
            is AbilityActivatedEvent -> event.abilityEntityId
            is AbilityTriggeredEvent -> event.abilityEntityId
            else -> null
        }
        if (stackEntityId == null) return false
        val targets = state.getEntity(stackEntityId)
            ?.get<TargetsComponent>()?.targets
        return targets != null && targets.size == 1
    }

    private fun matchesAbilityActivatedEvent(
        trigger: EventPattern.AbilityActivatedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is AbilityActivatedEvent) return false
        if (!matchesPlayer(state, trigger.player, event.controllerId, controllerId, sourceId)) return false
        if (!matchesActivationKind(state, trigger, event)) return false
        trigger.paidWithManaFrom?.let { if (it !in event.spentManaSubtypes) return false }
        // SELF: the ability's source must be this permanent. (ATTACHED abilities are
        // matched by AttachmentTriggerDetector against the host.)
        if (binding == TriggerBinding.SELF && event.sourceId != sourceId) return false
        // sourceFilter: the object whose ability was activated must match (e.g. an
        // artifact, an artifact an opponent controls, a card in your graveyard). A source
        // its own cost took out of the zone it was activated from (a fetch land, a Clue, a
        // graveyard card exiled for its own embalm) is matched as it last existed there
        // (CR 113.7a) — the live object has moved on, or is gone entirely as a token.
        val sourceFilter = trigger.sourceFilter
        if (sourceFilter != null) {
            val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId
            )
            val lastKnown = event.sourceLastKnown
            val matched = if (lastKnown != null) {
                predicateEvaluator.matchesSnapshot(
                    state, lastKnown, sourceFilter, predicateContext,
                    zone = event.sourceZone ?: com.wingedsheep.sdk.core.Zone.BATTLEFIELD
                )
            } else {
                predicateEvaluator.matches(
                    state, state.projectedState, event.sourceId, sourceFilter, predicateContext
                )
            }
            if (!matched) return false
        }
        val targetMatch = trigger.targetMatch
        return if (targetMatch != null) {
            // "...that targets a creature or player": the activated ability on the stack
            // must have at least one chosen target satisfying the constraint. A
            // non-targeting ability has no TargetsComponent and therefore never matches.
            matchesAbilityTargetConstraint(event.abilityEntityId, targetMatch, sourceId, controllerId, state)
        } else true
    }

    private fun matchesBecomesAttachedEvent(
        trigger: EventPattern.BecomesAttachedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.PermanentAttachedEvent) return false
        // SELF binding = "whenever THIS Equipment/Aura becomes attached" (the attachment
        // is the source, e.g. Assimilation Aegis).
        if (binding == TriggerBinding.SELF && event.attachmentId != sourceId) return false
        // The controller of the attachment (CR — "an Aura you control").
        if (!matchesPlayer(state, trigger.attachmentController, event.controllerId, controllerId, sourceId)) return false
        // The attachment must match the attachment filter (e.g. Aura, Equipment).
        val attachmentCtx = com.wingedsheep.engine.handlers.PredicateContext(
            controllerId = controllerId,
            sourceId = sourceId,
        )
        if (trigger.attachmentFilter != GameObjectFilter.Any &&
            !predicateEvaluator.matches(
                state, state.projectedState, event.attachmentId, trigger.attachmentFilter, attachmentCtx
            )
        ) return false
        // The attached-to permanent must match the attached-to filter, with the attachment
        // exposed as EffectTarget.TriggeringEntity so relative predicates (mana value at most
        // the Aura's mana value — Eriette) resolve against it.
        return if (trigger.attachedToFilter != GameObjectFilter.Any) {
            val attachedToCtx = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId,
                triggeringEntityId = event.attachmentId,
            )
            predicateEvaluator.matches(
                state, state.projectedState, event.attachedToId, trigger.attachedToFilter, attachedToCtx
            )
        } else true
    }

    private fun matchesBecomesUnattachedEvent(
        trigger: EventPattern.BecomesUnattachedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.PermanentUnattachedEvent) return false
        // SELF binding = "whenever THIS Equipment becomes unattached" (Stitcher's Graft).
        if (binding == TriggerBinding.SELF && event.attachmentId != sourceId) return false
        // The attachment's controller as of the unattach — carried on the event because the
        // leave-the-battlefield path has already stripped ControllerComponent by now.
        if (!matchesPlayer(state, trigger.attachmentController, event.controllerId, controllerId, sourceId)) return false
        val attachmentCtx = com.wingedsheep.engine.handlers.PredicateContext(
            controllerId = controllerId,
            sourceId = sourceId,
        )
        if (trigger.attachmentFilter != GameObjectFilter.Any &&
            !predicateEvaluator.matches(
                state, state.projectedState, event.attachmentId, trigger.attachmentFilter, attachmentCtx
            )
        ) return false
        // The former host, with the attachment exposed as EffectTarget.TriggeringEntity so
        // relative predicates resolve against it (mirrors BecomesAttachedEvent). A host that
        // left the battlefield can't satisfy a battlefield filter, so an unfiltered trigger
        // (Stitcher's Graft) is the shape that still fires in that case — matching the
        // ruling that the ability triggers but does nothing.
        return if (trigger.unattachedFromFilter != GameObjectFilter.Any) {
            val hostCtx = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId,
                triggeringEntityId = event.attachmentId,
            )
            predicateEvaluator.matches(
                state, state.projectedState, event.attachedToId, trigger.unattachedFromFilter, hostCtx
            )
        } else true
    }

    private fun matchesTapEvent(
        trigger: EventPattern.TapEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is TappedEvent) return false
        // Batch ("one or more become tapped") triggers fire once per tap batch, handled by
        // detectTapBatchTriggers — never once per event here.
        if (trigger.batch) return false
        if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
        // "… becomes tapped **to pay a teamwork cost**" / "…, **if it isn't being declared as
        // an attacker**" — the tap's classified cause against the pattern's cause axes. Null
        // axes ask for no particular cause and match every tap.
        if (!trigger.matchesCause(event.reason)) return false
        // "… if it's the **first time** that permanent has become tapped this turn" — the
        // per-permanent window, computed on the event by `tap()` before it stamped this tap.
        if (trigger.firstTimeEachTurn && !event.firstThisTurn) return false
        // "Whenever you tap …" — only a tap this trigger's controller caused counts.
        val tapper = trigger.tapper
        if (tapper != null) {
            val tappedById = event.tappedById ?: return false
            if (!matchesPlayer(state, tapper, tappedById, controllerId, sourceId)) return false
        }
        val filter = trigger.filter
        return if (filter != null) {
            val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId
            )
            predicateEvaluator.matches(
                state, state.projectedState, event.entityId, filter, predicateContext
            )
        } else true
    }

    private fun matchesExploredEvent(
        trigger: EventPattern.ExploredEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.PermanentExploredEvent) return false
        // Reveal-type gate (CR 701.44a): ANY always matches; LAND/NONLAND require the
        // matching reveal. Empty-library explore (wasLand == null) matches only ANY.
        when (trigger.revealedType) {
            ExploreReveal.ANY -> {}
            ExploreReveal.LAND -> if (event.revealedCardWasLand != true) return false
            ExploreReveal.NONLAND -> if (event.revealedCardWasLand != false) return false
        }
        // Subject gate: the exploring permanent must match the filter, resolving "you" to
        // the observing ability's controller. A null filter matches any permanent.
        val filter = trigger.filter ?: return true
        return predicateEvaluator.matches(
            state,
            state.projectedState,
            event.exploringPermanentId,
            filter,
            PredicateContext(controllerId = controllerId, sourceId = sourceId)
        )
    }

    private fun matchesConnivedEvent(
        trigger: EventPattern.ConnivedEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.PermanentConnivedEvent) return false
        // Subject gate: the conniving permanent must match the filter, resolving "you" to
        // the observing ability's controller. A null filter matches any permanent. One that
        // had already left as it connived is matched as it last existed (CR 701.50b).
        val filter = trigger.filter ?: return true
        val predicateContext = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        event.lastKnown?.let {
            return predicateEvaluator.matchesSnapshot(state, it, filter, predicateContext)
        }
        return predicateEvaluator.matches(
            state,
            state.projectedState,
            event.connivingPermanentId,
            filter,
            PredicateContext(controllerId = controllerId, sourceId = sourceId)
        )
    }

    private fun matchesDieRolledEvent(
        trigger: EventPattern.DieRolledEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        return if (trigger.batch) {
            event is com.wingedsheep.engine.core.DiceRolledEvent &&
                matchesPlayer(state, trigger.player, event.playerId, controllerId)
        } else {
            event is com.wingedsheep.engine.core.DieRolledEvent && !event.ignored &&
                matchesPlayer(state, trigger.player, event.playerId, controllerId, sourceId) &&
                (trigger.minimumResult?.let { event.result >= it } ?: true) &&
                (trigger.maximumResult?.let { event.result <= it } ?: true) &&
                (!trigger.highestNatural || event.natural == event.sides) &&
                (trigger.naturalResult?.let { event.natural == it } ?: true)
        }
    }

    private fun matchesKeywordCostPaidEvent(
        trigger: EventPattern.KeywordCostPaidEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        // "When this creature's echo cost is paid" (Shah of Naar Isle): the permanent is
        // still on the battlefield, so this matches in the regular battlefield trigger loop.
        if (event !is com.wingedsheep.engine.core.KeywordCostPaidEvent) return false
        if (event.keyword != trigger.keyword) return false
        if (binding == TriggerBinding.SELF && event.permanentId != sourceId) return false
        if (binding == TriggerBinding.OTHER && event.permanentId == sourceId) return false
        return trigger.filter == GameObjectFilter.Any || predicateEvaluator.matches(
            state, state.projectedState, event.permanentId, trigger.filter,
            com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
        )
    }

    private fun matchesTransformEvent(
        trigger: EventPattern.TransformEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is TransformedEvent) return false
        // SELF binding must match the transforming permanent; OTHER must not
        if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
        if (binding == TriggerBinding.OTHER && event.entityId == sourceId) return false
        // intoBackFace==null matches any transform; true/false filters by direction
        if (trigger.intoBackFace != null && trigger.intoBackFace != event.intoBackFace) return false
        // "a permanent you control transforms into a Phyrexian" — the turn-over has already
        // happened by detection time, so the projected state holds the new face.
        return trigger.filter == GameObjectFilter.Any || predicateEvaluator.matches(
            state,
            state.projectedState,
            event.entityId,
            trigger.filter,
            com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
        )
    }

    private fun matchesCountersRemovedEvent(
        trigger: EventPattern.CountersRemovedEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
    ): Boolean {
        if (event !is com.wingedsheep.engine.core.CountersRemovedEvent) return false
        // A removal of nothing is not a removal — it can't be "the last counter removed",
        // and a zero-amount event would otherwise fire every "counters removed" payoff.
        if (event.amount <= 0) return false
        if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
        if (binding == TriggerBinding.OTHER && event.entityId == sourceId) return false
        // A null counterType is the wildcard "counters of any type".
        if (trigger.counterType != null && trigger.counterType != event.counterType) return false
        // "…removed from this creature **this way**": only the removal a
        // PreventDamageByRemovingCounter replacement performed counts (Magma Pummeler).
        if (trigger.byDamagePrevention && !event.byDamagePrevention) return false
        // "When YOU remove the last counter": an unattributed removal (null) never matches.
        trigger.removedBy?.let { remover ->
            val removedBy = event.removedBy ?: return false
            if (!matchesPlayer(state, remover, removedBy, controllerId, sourceId)) return false
        }
        // "The last counter is removed": *this* removal must have emptied the permanent of
        // that counter type. Read the count the event recorded, not the live one — two
        // attackers damaging the same battle produce two removals in one batch, and by
        // detection time the live count is 0 for both of them.
        if (trigger.lastRemoved) {
            val remaining = event.remainingCount
                ?: remainingCounters(state, event.entityId, event.counterType)
            if (remaining > 0) return false
        }
        if (trigger.filter != GameObjectFilter.Any) {
            val projected = state.projectedState
            val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId
            )
            if (!predicateEvaluator.matches(state, projected, event.entityId, trigger.filter, predicateContext)) {
                return false
            }
        }
        return true
    }

    /**
     * Which defender an attacker must be aimed at to count, per [EventPattern.CreaturesAttackYouEvent.defenders]:
     * by default only the player themself, not a planeswalker they control (CR 508.3b / Orim's
     * Prayer ruling); "you and/or planeswalkers you control" (Tomik, Wielder of Law) adds the
     * controller's planeswalkers; "a planeswalker you control" (Oath of Kaya) counts only those.
     */
    private fun attacksYou(
        trigger: EventPattern.CreaturesAttackYouEvent,
        attackerId: EntityId,
        attackedPlayerId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        val defenderId = state.getEntity(attackerId)
            ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
            ?.defenderId
        if (defenderId == null) return false
        return when (trigger.defenders) {
            AttackedDefenders.YOU -> defenderId == attackedPlayerId
            AttackedDefenders.YOU_AND_PLANESWALKERS_YOU_CONTROL ->
                defenderId == attackedPlayerId || isPlaneswalkerControlledBy(defenderId, controllerId, state)
            AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL -> isPlaneswalkerControlledBy(defenderId, controllerId, state)
        }
    }

    private fun isPlaneswalkerControlledBy(entityId: EntityId, playerId: EntityId, state: GameState): Boolean {
        val projected = state.projectedState
        return projected.getController(entityId) == playerId && projected.isPlaneswalker(entityId)
    }

    /**
     * "Whenever an opponent attacks a planeswalker you control with one or more creatures" (Oath of
     * Kaya): each planeswalker the trigger's controller controls that at least
     * [EventPattern.CreaturesAttackYouEvent.minAttackers] declared attackers are aimed at, mapped to
     * those attackers, in declaration order. The detector fires once per entry (the card's ruling:
     * attacking several of your planeswalkers triggers once for each). Only declared attackers count
     * (CR 508.4), so a creature put onto the battlefield attacking a planeswalker never fires it.
     */
    fun attackedPlaneswalkersYouControl(
        trigger: EventPattern.CreaturesAttackYouEvent,
        event: EngineGameEvent,
        controllerId: EntityId,
        state: GameState
    ): Map<EntityId, List<EntityId>> {
        if (event !is AttackersDeclaredEvent) return emptyMap()
        return event.attackers
            .filter { attacksYou(trigger, it, controllerId, controllerId, state) }
            .groupBy {
                state.getEntity(it)!!.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()!!.defenderId
            }
            .filterValues { it.size >= trigger.minAttackers }
    }

    /**
     * The attackers behind a [EventPattern.CreaturesAttackYouEvent] firing: on the declare-attackers
     * event, the declared attackers aimed at the defenders [EventPattern.CreaturesAttackYouEvent.defenders]
     * names; for the `unblocked` form, the
     * attackers left unblocked once the controller's team has declared blockers.
     *
     * The detector stores them as the trigger's captured collection, so "that many" (Struggle for
     * Project Purity — "that player gets twice that many rad counters") is fixed at declaration:
     * an attacker removed from combat before the trigger resolves still counts, and a creature put
     * onto the battlefield attacking was never declared and never counts (CR 508.4).
     */
    fun attackersAgainstYou(
        trigger: EventPattern.CreaturesAttackYouEvent,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        // The player whose attack is watched: the controller, or the player the source Curse
        // enchants ("whenever enchanted player is attacked") — none while it enchants no player.
        val attackedPlayerId = when (trigger.attackedPlayer) {
            Player.EnchantedPlayer -> TargetResolutionUtils.enchantedPlayer(sourceId, state) ?: return emptyList()
            else -> controllerId
        }
        return when {
            trigger.unblocked -> unblockedAttackersAgainstYou(trigger, event, controllerId, state)
            event is AttackersDeclaredEvent -> event.attackers.filter { attacksYou(trigger, it, attackedPlayerId, controllerId, state) }
            else -> emptyList()
        }
    }

    /**
     * The declared attackers a [EventPattern.YouAttackEvent] counts — every creature in [event]
     * matching [EventPattern.YouAttackEvent.attackerFilter] (all of them when it is null). The
     * matcher compares their number with `minAttackers`; the detector freezes them as the firing's
     * captured collection, so "whenever you attack with one or more creatures, create **that
     * many** …" (Rabble Rousing) counts the creatures you attacked with even if some leave combat
     * before the trigger resolves. Only declared attackers count (CR 508.4).
     */
    fun youAttackAttackers(
        trigger: EventPattern.YouAttackEvent,
        event: AttackersDeclaredEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        val filter = trigger.attackerFilter ?: return event.attackers
        val projected = state.projectedState
        val predicateContext = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        return event.attackers.filter { predicateEvaluator.matches(state, projected, it, filter, predicateContext) }
    }

    /** One firing per attacked object. Capture the declared attackers before combat can change. */
    fun attackedPlayersFor(
        trigger: EventPattern.YouAttackEvent,
        event: AttackersDeclaredEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Map<EntityId, List<EntityId>> {
        val projected = state.projectedState
        val attacked = trigger.attackedPlayer ?: Player.Each
        val groups = linkedMapOf<EntityId, MutableList<EntityId>>()
        for (attacker in youAttackAttackers(trigger, event, sourceId, controllerId, state)) {
            val defender = state.getEntity(attacker)
                ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()?.defenderId ?: continue
            val player = when {
                defender in state.turnOrder -> defender
                trigger.includePlaneswalkers && projected.isPlaneswalker(defender) ->
                    projected.getController(defender) ?: continue
                else -> continue
            }
            if (matchesPlayer(state, attacked, player, controllerId, sourceId)) {
                groups.getOrPut(defender) { mutableListOf() }.add(attacker)
            }
        }
        return (state.turnOrder + groups.keys.filterNot { it in state.turnOrder })
            .mapNotNull { defender ->
                groups[defender]?.takeIf { it.size >= trigger.minAttackers }?.let { defender to it }
            }.toMap()
    }

    /**
     * The attackers behind "one or more creatures attack you and aren't blocked" (Coveted Jewel):
     * those attacking the trigger's controller with unblocked status (CR 509.1h). Empty unless
     * [event] is the block declaration that completes the controller's team — each defending
     * player declares in turn in multiplayer, so attackers aimed at you have no status yet while
     * another player is still declaring, and a later player's declaration must not re-fire it.
     */
    fun unblockedAttackersAgainstYou(
        trigger: EventPattern.CreaturesAttackYouEvent,
        event: EngineGameEvent,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        if (event !is BlockersDeclaredEvent) return emptyList()
        val team = state.sharedTurnTeam(controllerId)
        val blockingPlayer = event.blockingPlayerId
        if (blockingPlayer != null && blockingPlayer !in team) return emptyList()
        if (team.any { state.getEntity(it)?.has<com.wingedsheep.engine.state.components.combat.BlockersDeclaredThisCombatComponent>() != true }) {
            return emptyList()
        }
        return state.findEntitiesWith<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
            .map { it.first }
            .filter { attackerId ->
                attacksYou(trigger, attackerId, controllerId, controllerId, state) &&
                    state.getEntity(attackerId)?.let {
                        !com.wingedsheep.engine.mechanics.combat.CombatStatusQueries.isBlockedAttacker(state, attackerId, it)
                    } == true
            }
    }

    /**
     * Which of the discarded cards satisfy this discard trigger — one firing per card, in discard
     * order. Discarding N cards in one resolution fires "whenever ... discards a card" N times (one
     * per card); a [EventPattern.DiscardEvent.cardFilter] narrows that to the matching cards only.
     * Returns an empty list when the discarding player doesn't match the trigger's selector.
     *
     * The ids matter, not just the count: each firing binds its card as the trigger's triggering
     * entity, so "exile **it** from their graveyard" (Tinybones, Bauble Burglar) can find the card
     * the discard put there (CR 400.7e — a trigger can find the new object a card became in a
     * public zone).
     *
     * The filter is evaluated against post-discard state — the cards are already in the graveyard.
     * Safe for zone-independent predicates (type/subtype/color); a filter depending on hand-specific
     * state would read the wrong zone.
     *
     * [EventPattern.DiscardEvent.firstTimeEachTurn] empties the result when a matching card is
     * among the player's discards *before* this event — the history prefix the event's
     * `priorDiscardsThisTurn` stamp marks off.
     */
    fun matchingDiscardedCards(
        trigger: EventPattern.DiscardEvent,
        event: CardsDiscardedEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        if (!matchesPlayer(state, trigger.player, event.playerId, controllerId)) return emptyList()
        if (!discardCauseMatches(state, trigger.cause, event)) return emptyList()
        val filter = trigger.cardFilter
        val predicateContext = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val matching = if (filter == null) event.cardIds else event.cardIds.filter { cardId ->
            discardedCardMatches(state, cardId, cardId in event.undefinedCharacteristics, filter, predicateContext)
        }
        if (matching.isEmpty() || !trigger.firstTimeEachTurn) return matching
        val discards = state.getEntity(event.playerId)
            ?.get<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>()
            ?: return matching
        val matchedEarlier = discards.history.take(event.priorDiscardsThisTurn).any { cardId ->
            filter == null || discardedCardMatches(
                state, cardId, cardId in discards.undefinedCharacteristics, filter, predicateContext
            )
        }
        return if (matchedEarlier) emptyList() else matching
    }

    /**
     * Whether [event] was caused the way a discard trigger's [cause] asks — the trigger-side twin
     * of the replacement check in `ZoneMovementUtils`. An opponent's effect means a stamped cause
     * controller who is an opponent of the discarding player; costs and the cleanup discard carry none.
     */
    fun discardCauseMatches(state: GameState, cause: ZoneChangeCause, event: CardsDiscardedEvent): Boolean =
        com.wingedsheep.engine.handlers.effects.ZoneTransitionService
            .discardCauseMatches(state, cause, event.causeControllerId, event.playerId, event.asCyclingCost)

    /** A discarded card with undefined characteristics can satisfy only a filter's characteristic-free branches. */
    private fun discardedCardMatches(
        state: GameState,
        cardId: EntityId,
        undefinedCharacteristics: Boolean,
        filter: GameObjectFilter,
        predicateContext: PredicateContext
    ): Boolean {
        val knownFilter = if (undefinedCharacteristics) {
            com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.filterForUndefinedCharacteristics(filter)
                ?: return false
        } else filter
        return predicateEvaluator.matches(state, state.projectedState, cardId, knownFilter, predicateContext)
    }

    /**
     * Which milled cards satisfy this mill trigger, in mill order: those whose owner — the player
     * who milled them — matches [EventPattern.MillEvent.player] and that match its card filter,
     * read where the mill put them (CR 701.17c).
     */
    fun matchingMilledCards(
        trigger: EventPattern.MillEvent,
        event: com.wingedsheep.engine.core.CardsMilledEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        val byPlayer = event.cardIds.indices
            .filter { matchesPlayer(state, trigger.player, event.ownerIds[it], controllerId) }
            .map { event.cardIds[it] }
        val filter = trigger.cardFilter ?: return byPlayer
        val projected = state.projectedState
        val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
            controllerId = controllerId,
            sourceId = sourceId
        )
        return byPlayer.filter { predicateEvaluator.matches(state, projected, it, filter, predicateContext) }
    }

    /**
     * Whether [attackerId] "attacks and isn't blocked" as of this blocker declaration (CR 509.3g):
     * it is attacking the side that declared these blockers, and no declared blocker lists it.
     * Separate defending sides declare in turn (multiplayer), so an attacker aimed at another side
     * isn't judged by a declaration it took no part in.
     */
    fun isUnblockedBy(event: BlockersDeclaredEvent, attackerId: EntityId, state: GameState): Boolean {
        val attack = state.getEntity(attackerId)
            ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>() ?: return false
        val blockingPlayer = event.blockingPlayerId
        if (blockingPlayer != null) {
            val defendingPlayer = com.wingedsheep.engine.mechanics.combat.CombatDefenders
                .defendingPlayerOf(state, attack, state.projectedState)
            if (defendingPlayer != null && defendingPlayer !in state.sharedTurnTeam(blockingPlayer)) return false
        }
        return event.blockers.values.none { attackerId in it }
    }

    /**
     * The unblocked attackers an ANY / OTHER [EventPattern.BecomesUnblockedEvent] fires for — one
     * trigger each, with that attacker as the triggering entity. The filter (any creature when
     * null) is matched against projected state, from the trigger controller's point of view.
     */
    fun unblockedAttackersMatching(
        trigger: EventPattern.BecomesUnblockedEvent,
        binding: TriggerBinding,
        event: BlockersDeclaredEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        val filter = trigger.filter
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        return state.findEntitiesWith<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
            .map { it.first }
            .filter { attackerId ->
                (binding != TriggerBinding.OTHER || attackerId != sourceId) &&
                    isUnblockedBy(event, attackerId, state) &&
                    (filter == null || predicateEvaluator.matches(state, state.projectedState, attackerId, filter, context))
            }
    }

    /**
     * The attackers an ANY / OTHER attack-shaped trigger fans out over — one trigger each, that
     * attacker being the triggering entity (CR 603.2c): "whenever a [filter] attacks" on
     * [AttackersDeclaredEvent], "whenever a [filter] attacks and isn't blocked" on
     * [BlockersDeclaredEvent]. Null when [atom] isn't one of those shapes, so the caller stacks one
     * plain trigger. Shared by the graveyard / command-zone and global-grant scans.
     */
    fun perAttackerFanOut(
        atom: EventPattern,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId>? {
        if (binding != TriggerBinding.ANY && binding != TriggerBinding.OTHER) return null
        return when {
            atom is EventPattern.AttackEvent && event is AttackersDeclaredEvent ->
                matchingAttackers(atom, binding, event, sourceId, controllerId, state)
            atom is EventPattern.BecomesUnblockedEvent && event is BlockersDeclaredEvent ->
                unblockedAttackersMatching(atom, binding, event, sourceId, controllerId, state)
            else -> null
        }
    }

    /**
     * The attackers one [AttackersDeclaredEvent] gives an ANY / OTHER-bound
     * [EventPattern.AttackEvent] ("whenever a creature attacks", "whenever another Goblin you control
     * attacks", "whenever your commander attacks"): every declared attacker matching the trigger's
     * filter, minus the source for OTHER. One declaration with several attackers is several
     * occurrences of the trigger event (CR 603.2c), so the caller fires once per attacker, binding it
     * as the triggering entity. Shared by the battlefield pass and the graveyard / command-zone pass,
     * so a graveyard-active attack trigger (Vivi's Persistence) filters and fans out exactly like a
     * battlefield one.
     */
    fun matchingAttackers(
        trigger: EventPattern.AttackEvent,
        binding: TriggerBinding,
        event: AttackersDeclaredEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<EntityId> {
        val filter = trigger.filter
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        return event.attackers.filter { attackerId ->
            (binding != TriggerBinding.OTHER || attackerId != sourceId) &&
                (filter == null || predicateEvaluator.matches(state, state.projectedState, attackerId, filter, context)) &&
                trigger.requires.all { matchesAttackPredicate(it, event, attackerId, state) }
        }
    }

    /**
     * Whether [trigger]'s [AttackPredicate]s hold for this declaration. A `SELF` trigger gates on
     * its source. An `ANY`/`OTHER` trigger fans out per attacker ([matchingAttackers]), so a
     * per-attacker predicate ("whenever a creature you control attacks a player alone",
     * CR 506.6) is about the attacker it fires for, not the trigger's source: it holds when some
     * attacker the trigger fans out to — the same attacker passing the filter and every predicate —
     * exists. Whole-declaration predicates ([AttackPredicate.Alone], the attacker counts) read the
     * same either way.
     */
    private fun attackPredicatesHold(
        trigger: EventPattern.AttackEvent,
        binding: TriggerBinding,
        event: AttackersDeclaredEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        if (trigger.requires.isEmpty()) return true
        return when (binding) {
            TriggerBinding.ANY, TriggerBinding.OTHER ->
                matchingAttackers(trigger, binding, event, sourceId, controllerId, state).isNotEmpty()
            else -> trigger.requires.all { matchesAttackPredicate(it, event, sourceId, state) }
        }
    }

    /**
     * The trigger contexts one [com.wingedsheep.engine.core.CardsMilledEvent] gives a mill trigger:
     * one per matching card, bound as the triggering entity with its owner as the triggering
     * player ("whenever a player mills a nonland card", CR 603.2c — one event, several
     * occurrences); or, for [EventPattern.MillEvent.batch], a single firing for the whole mill
     * instruction carrying the matching cards as its captured collection ("whenever one or more
     * nonland cards are milled"). Empty when nothing matches.
     */
    fun millTriggerContexts(
        trigger: EventPattern.MillEvent,
        event: com.wingedsheep.engine.core.CardsMilledEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): List<TriggerContext> {
        val matching = matchingMilledCards(trigger, event, sourceId, controllerId, state)
        if (matching.isEmpty()) return emptyList()
        val ownerOf = event.cardIds.zip(event.ownerIds).toMap()
        if (trigger.batch) {
            return listOf(TriggerContext(
                triggeringPlayerId = matching.map { ownerOf.getValue(it) }.distinct().singleOrNull(),
                capturedEntityIds = matching
            ))
        }
        return matching.map { TriggerContext(triggeringEntityId = it, triggeringPlayerId = ownerOf.getValue(it)) }
    }

    /**
     * How many times this discard trigger fires — the size of [matchingDiscardedCards], so the
     * boolean "does it trigger?" question is just `matchingDiscardCount(...) > 0`.
     */
    fun matchingDiscardCount(
        trigger: EventPattern.DiscardEvent,
        event: CardsDiscardedEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Int = matchingDiscardedCards(trigger, event, sourceId, controllerId, state).size

    /**
     * How many times a [EventPattern.DrawEvent] trigger fires for one aggregate
     * [CardsDrawnEvent] (CR 121.2 — each drawn card is an individual draw, so the trigger fires
     * once per card). Returns 0 when the drawing player doesn't match the trigger's player scope.
     *
     * [EventPattern.DrawEvent.firstInDrawStep] singles out the first card the drawing player
     * draws in their *own* draw step (CR 504.1): [DrawStepFirstCard.EXCLUDED] subtracts it from the
     * count (Orcish Bowmasters), [DrawStepFirstCard.ONLY] fires for it alone (Wiretapping). That
     * card is the one drawn when the player's cards-drawn-this-turn count equals the
     * draw-step-start snapshot ([GameState.drawStepStartDrawCountByPlayer]); it's contained in this
     * batch iff `countBefore <= snapshot < countAfter`.
     *
     * [state] is the POST-execution state, so [CardsDrawnThisTurnComponent] already includes every
     * draw of the whole event batch. When one execution emitted several [CardsDrawnEvent]s for the
     * same player ("Draw a card" twice in one resolution), [samePlayerDrawsLaterInBatch] backs the
     * component count off to this event's own boundary so the exemption lands on the right card.
     */
    fun drawTriggerFiringCount(
        trigger: EventPattern.DrawEvent,
        event: CardsDrawnEvent,
        controllerId: EntityId,
        state: GameState,
        samePlayerDrawsLaterInBatch: Int = 0
    ): Int {
        if (!matchesPlayer(state, trigger.player, event.playerId, controllerId)) return 0
        val total = event.count
        if (trigger.firstInDrawStep == DrawStepFirstCard.INCLUDED || total == 0) return total

        val drawer = event.playerId
        // The singled-out card exists only in the drawing player's own draw step.
        val inOwnDrawStep = state.isActiveTurnFor(drawer) && state.step == Step.DRAW
        val firstInBatch = if (inOwnDrawStep) {
            val countAfter = (state.getEntity(drawer)?.get<CardsDrawnThisTurnComponent>()?.count ?: 0) -
                samePlayerDrawsLaterInBatch
            val countBefore = countAfter - total
            val snapshot = state.drawStepStartDrawCountByPlayer[drawer] ?: 0
            if (countBefore <= snapshot && snapshot < countAfter) 1 else 0
        } else 0
        return when (trigger.firstInDrawStep) {
            DrawStepFirstCard.INCLUDED -> total
            DrawStepFirstCard.EXCLUDED -> total - firstInBatch
            DrawStepFirstCard.ONLY -> firstInBatch
        }
    }

    /**
     * "Whenever you create a token" (Mirkwood Bats). A token is *created* when it enters the
     * battlefield from nowhere — its [ZoneChangeEvent] has `fromZone == null`. A token that's a
     * copy of a permanent spell enters from [Zone.STACK] instead and is explicitly **not** created
     * (CR 608.3f / 111.13), so the `fromZone == null` gate excludes it. One event is emitted per
     * token, so this fires once per token created (the singular "a token" templating), e.g. each
     * Soldier from Horn of Gondor's `{3},{T}` drains separately.
     */
    private fun matchesTokenCreationTrigger(
        trigger: EventPattern.TokenCreationEvent,
        event: EngineGameEvent,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        if (event !is ZoneChangeEvent) return false
        if (event.fromZone != null || event.toZone != Zone.BATTLEFIELD) return false
        val entity = state.getEntity(event.entityId) ?: return false
        if (!entity.has<com.wingedsheep.engine.state.components.identity.TokenComponent>()) return false

        // Controller of the freshly-created token (owner == controller at creation; prefer projected).
        val tokenController = state.projectedState.getController(event.entityId) ?: event.ownerId
        if (!matchesPlayer(state, trigger.controller, tokenController, controllerId)) return false

        if (trigger.firstTimeEachTurn) {
            // The first created token identifies exactly one entry even in a multi-token batch.
            // A permanent spell copy can enter as a token without ever being created.
            val entries = state.getEntity(tokenController)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>()
                ?.entries
            if (entries?.firstOrNull { it.isToken && !it.isSpellCopy }?.entityId != event.entityId) return false
        }

        val filter = trigger.tokenFilter
        if (filter != null && !predicateEvaluator.matches(
                state, state.projectedState, event.entityId, filter,
                PredicateContext(controllerId = controllerId)
            )
        ) {
            return false
        }
        return true
    }

    fun matchesZoneChangeTrigger(
        trigger: EventPattern.ZoneChangeEvent,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        if (event !is ZoneChangeEvent) return false

        // The partner is a second card arriving, not a second permanent leaving.
        if (event.meldedPermanent != null && trigger.from == Zone.BATTLEFIELD) return false

        // Match zones
        if (trigger.from != null && event.fromZone != trigger.from) return false
        if (trigger.to != null && event.toZone != trigger.to) return false
        if (trigger.excludeFrom != null && event.fromZone == trigger.excludeFrom) return false
        if (trigger.excludeTo != null && event.toZone == trigger.excludeTo) return false
        // "if it wasn't sacrificed" (Urza's Miter, CR 701.21) — reject sacrifice deaths.
        if (trigger.excludeSacrifice && event.wasSacrificed) return false
        if (trigger.destroyedByOpponent && event.destroyedBy?.let { state.areOpponents(controllerId, it) } != true) return false
        trigger.recordedAs?.let { key ->
            val source = when {
                event.entityId == sourceId -> event.oldObject
                sourceId in state.getBattlefield() -> state.objectRef(sourceId)
                // The source left in the same event and looks back (CR 603.10a): its records are
                // filed under the permanent it was.
                else -> state.objectIdentities[sourceId]?.previousGeneration
                    ?.let { com.wingedsheep.engine.state.ObjectRef(sourceId, it) }
            }
            val scope = com.wingedsheep.engine.handlers.effects.library.SourceObjectRecords.scopeKey(source ?: return false)
            val recorded = state.sourceObjectRecords[scope]?.slots?.get(key) ?: return false
            if (event.oldObject !in recorded) return false
        }
        // "while you're activating a craft ability" (Market Gnome, CR 702.167) — fire only when
        // this exile was a chosen craft material, not on any other exile.
        if (trigger.requireCraftMaterial && !event.craftMaterial) return false
        // "when you sacrifice this while casting a spell with emerge" (Foul Emissary, CR 702.119a)
        // — fire only on the sacrifice that paid an emerge cost.
        if (trigger.requireEmergeSacrifice && !event.emergeSacrifice) return false

        // Check binding
        when (binding) {
            TriggerBinding.SELF -> if (event.entityId != sourceId) return false
            TriggerBinding.OTHER -> if (event.entityId == sourceId) return false
            TriggerBinding.ANY -> { /* no entity restriction */ }
            TriggerBinding.ATTACHED -> return false // handled by AttachmentTriggerDetector
        }

        // Check filter
        if (trigger.filter != GameObjectFilter.Any) {
            val projected = state.projectedState
            // Check card predicates (creature type, subtype, etc.)
            // Note: entity may not exist in state if it was a token cleaned up by SBAs.
            // In that case, fall back to lastKnownTypeLine from the event.
            val entity = state.getEntity(event.entityId)
            val cardComponent = entity?.get<CardComponent>()
            // For permanents leaving the battlefield, prefer lastKnownTypeLine since it
            // captures the projected types/subtypes at the moment of leaving (e.g., a creature
            // that was a Food artifact only because of Ygra's continuous effect). The base
            // cardComponent.typeLine in the new zone has only the printed types.
            val typeLine = if (trigger.from == Zone.BATTLEFIELD && event.isBattlefieldDeparture && event.lastKnown?.typeLine != null) {
                event.lastKnown.typeLine
            } else {
                cardComponent?.typeLine ?: event.lastKnown?.typeLine
            }
            val isFaceDown = entity?.has<FaceDownComponent>() == true
            // A permanent still on the battlefield after entering is matched by its projected card
            // types, not its printed ones: an artifact animated by March of the Machines enters as
            // an artifact creature, so "whenever a creature you control enters" sees it. Empty when
            // the entrant has no projection entry (it already left again), which falls back to LKI.
            val liveEntryTypes = if (event.toZone == Zone.BATTLEFIELD) projected.getTypes(event.entityId) else emptySet()

            // LKI-aware predicate evaluation. Composites (Or/And/Not — e.g. the collapsed
            // `Artifact or Creature` union on Tarrian's Soulcleaver) must recurse through THIS
            // function, not fall through to the live-entity path: a token is swept by 704.5d
            // before the matcher runs, so the generic cardComponent-based path returns false for
            // every predicate inside the composite and the trigger silently misses token deaths.
            val lastKnownColors = event.lastKnown?.colors?.takeIf { event.isBattlefieldDeparture }

            fun matchesOnEntity(predicate: com.wingedsheep.sdk.scripting.predicates.CardPredicate): Boolean {
                if (cardComponent == null) return false
                return matchesCardPredicate(
                    predicate, cardComponent, projected, event.entityId, isFaceDown,
                    lastKnownPower = event.lastKnown?.power,
                    lastKnownToughness = event.lastKnown?.toughness,
                    lastKnownWasToken = event.lastKnown?.wasToken == true,
                    lastKnownBasePower = event.lastKnown?.basePower,
                    lastKnownBaseToughness = event.lastKnown?.baseToughness
                )
            }

            fun matchesLkiPredicate(predicate: com.wingedsheep.sdk.scripting.predicates.CardPredicate): Boolean {
                if (liveEntryTypes.isNotEmpty()) {
                    projectedCardTypeMatch(predicate, liveEntryTypes, isFaceDown)?.let { return it }
                }
                return when (predicate) {
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> {
                        // For dying creatures: use base state (they're already in graveyard)
                        // Face-down permanents are 2/2 creatures (Rule 708.2) and count.
                        isFaceDown || typeLine?.isCreature == true
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent -> {
                        // LKI-safe permanent check. Anything that left the battlefield was, by
                        // definition, a permanent — but a *token* is swept from the game by 704.5d
                        // before this matcher runs, so its live CardComponent is gone and the generic
                        // `else` branch below would return false. Read the last-known type line
                        // (captured on the event, like IsCreature/IsLand above) instead. Without this,
                        // "whenever another permanent you control leaves the battlefield" (Suki,
                        // Courageous Rescuer) silently misses a leaving token.
                        isFaceDown || typeLine?.isPermanent == true
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand ->
                        typeLine?.isLand == true
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsArtifact ->
                        typeLine?.isArtifact == true
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsEnchantment ->
                        typeLine?.isEnchantment == true
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype -> {
                        // For entering creatures: use projected state (they're on battlefield)
                        // For dying creatures: use base state (they're in graveyard, no projected subtypes)
                        if (event.toZone == Zone.BATTLEFIELD) {
                            projected.hasSubtype(event.entityId, predicate.subtype.value)
                        } else {
                            !isFaceDown && typeLine?.hasSubtype(predicate.subtype) == true
                        }
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasAnyOfSubtypes -> {
                        // Same LKI handling as HasSubtype, for the "any one of these subtypes"
                        // (OR) form used by the Outlaw subtype group. For dying/leaving creatures
                        // the entity (and its CardComponent) may already be gone, so read the
                        // last-known type line rather than the generic cardComponent path.
                        if (event.toZone == Zone.BATTLEFIELD) {
                            predicate.subtypes.any { projected.hasSubtype(event.entityId, it.value) }
                        } else {
                            !isFaceDown && typeLine != null && predicate.subtypes.any { typeLine.hasSubtype(it) }
                        }
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasKeyword -> {
                        // For entering creatures: use projected state (they're on battlefield)
                        // For dying/leaving creatures: use lastKnownKeywords from the event since
                        // the creature is no longer on the battlefield and projected state won't
                        // have its keywords (e.g., Jackdaw Savior: "whenever a creature you control
                        // with flying dies").
                        if (event.isBattlefieldDeparture && event.lastKnown?.keywords?.isNotEmpty() == true) {
                            event.lastKnown.keywords.containsKeyword(predicate.keyword)
                        } else {
                            projected.hasKeyword(event.entityId, predicate.keyword)
                        }
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NotKeyword -> {
                        // The mirror of HasKeyword: "whenever a creature you control without flying
                        // dies" (Luminous Broodmoth) must read the keywords it died with. The generic
                        // path below reads post-death projected state, where every keyword is gone,
                        // so a dying flyer would match.
                        if (event.isBattlefieldDeparture && event.lastKnown?.keywords?.isNotEmpty() == true) {
                            !event.lastKnown.keywords.containsKeyword(predicate.keyword)
                        } else {
                            !projected.hasKeyword(event.entityId, predicate.keyword)
                        }
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasChosenSubtype -> {
                        // Resolve the chosen subtype from the trigger source's CastChoicesComponent
                        // and check that the entering/leaving entity has that subtype.
                        val chosenType = state.getEntity(sourceId)
                            ?.chosenSubtype()
                            ?: return false
                        val hasSubtype = if (event.toZone == Zone.BATTLEFIELD) {
                            projected.hasSubtype(event.entityId, chosenType)
                        } else {
                            typeLine?.subtypes?.any { it.value.equals(chosenType, ignoreCase = true) } == true
                        }
                        val isChangelingCreatureType = cardComponent != null &&
                            Keyword.CHANGELING in cardComponent.baseKeywords &&
                            chosenType in Subtype.ALL_CREATURE_TYPES
                        hasSubtype || isChangelingCreatureType
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNontoken -> {
                        // Token-ness is intrinsic; LKI is required because 704.5d sweeps the
                        // token entity before the matcher runs on death triggers, and the
                        // entity may also be unreachable after a bounce/exile by the time
                        // we check. For enter-battlefield events the entity is still in state
                        // and lastKnownWasToken is not populated — read TokenComponent live.
                        val isToken = if (event.isBattlefieldDeparture) {
                            event.lastKnown?.wasToken == true
                        } else {
                            entity?.has<com.wingedsheep.engine.state.components.identity.TokenComponent>() == true
                        }
                        !isToken
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsToken -> {
                        if (event.isBattlefieldDeparture) {
                            event.lastKnown?.wasToken == true
                        } else {
                            entity?.has<com.wingedsheep.engine.state.components.identity.TokenComponent>() == true
                        }
                    }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.Or ->
                        predicate.predicates.any { matchesLkiPredicate(it) }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.And ->
                        predicate.predicates.all { matchesLkiPredicate(it) }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.Not ->
                        !matchesLkiPredicate(predicate.predicate)
                    // A permanent that left is matched by the colors it left with, frozen on the
                    // event (none while face down); in its new zone it has only its printed colors.
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasExactlyColors ->
                        lastKnownColors?.let { it.size == predicate.count } ?: matchesOnEntity(predicate)
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasColor ->
                        lastKnownColors?.let { predicate.color.name in it } ?: matchesOnEntity(predicate)
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NotColor ->
                        lastKnownColors?.let { predicate.color.name !in it } ?: matchesOnEntity(predicate)
                    else -> matchesOnEntity(predicate)
                }
            }

            // Control uses the last controller on departure, projected control on entry,
            // and ownership between other zones. Ownership always follows the card.
            fun matchesController(pred: ControllerPredicate): Boolean {
                val effectiveController = event.lastKnown?.controllerId
                    ?: projected.getController(event.entityId)
                    ?: event.ownerId
                return pred.evaluateWith { leaf ->
                    when (leaf) {
                        is ControllerPredicate.ControlledByYou -> effectiveController == controllerId
                        is ControllerPredicate.ControlledByOpponent -> state.areOpponents(effectiveController, controllerId)
                        is ControllerPredicate.OwnedByYou -> event.ownerId == controllerId
                        is ControllerPredicate.OwnedByOpponent -> state.areOpponents(event.ownerId, controllerId)
                        // "a creature enters under enchanted player's control" (Trespasser's Curse):
                        // the referenced player is resolved off the trigger's source (a Curse's
                        // enchanted player), then compared with the same effective controller.
                        is ControllerPredicate.ControlledByReferencedPlayer ->
                            predicateEvaluator.playerMatchesControlLeaf(
                                state, projected, effectiveController, leaf,
                                com.wingedsheep.engine.handlers.PredicateContext(
                                    controllerId = controllerId,
                                    sourceId = sourceId,
                                    triggeringEntityId = event.entityId,
                                ),
                            )
                        else -> null // leaf kinds this LKI site can't evaluate don't constrain
                    }
                }
            }

            return trigger.filter.matchesFilterTree { node ->
                val controller = node.controllerPredicate
                node.cardPredicates.all { matchesLkiPredicate(it) } &&
                    node.statePredicates.all { matchesStatePredicateForZoneChangeTrigger(it, state, event, sourceId) } &&
                    (controller == null || matchesController(controller))
            }
        }

        return true
    }

    /**
     * A card-type predicate read off a permanent's projected type set (layer 4), or null when
     * [predicate] isn't one. Supertypes share the projected set, so LEGENDARY / SNOW live here too.
     */
    private fun projectedCardTypeMatch(
        predicate: com.wingedsheep.sdk.scripting.predicates.CardPredicate,
        types: Set<String>,
        isFaceDown: Boolean
    ): Boolean? = when (predicate) {
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> "CREATURE" in types || isFaceDown
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand -> "LAND" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsArtifact -> "ARTIFACT" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsEnchantment -> "ENCHANTMENT" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPlaneswalker -> "PLANESWALKER" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsBattle -> "BATTLE" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsKindred -> "KINDRED" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent -> true
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonland -> "LAND" !in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNoncreature -> "CREATURE" !in types && !isFaceDown
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonenchantment -> "ENCHANTMENT" !in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonartifact -> "ARTIFACT" !in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLegendary -> "LEGENDARY" in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonlegendary -> "LEGENDARY" !in types
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsSnow -> "SNOW" in types
        else -> null
    }

    fun matchesCardPredicate(
        predicate: com.wingedsheep.sdk.scripting.predicates.CardPredicate,
        cardComponent: CardComponent,
        projected: ProjectedState,
        entityId: EntityId,
        isFaceDown: Boolean = false,
        lastKnownPower: Int? = null,
        lastKnownToughness: Int? = null,
        /**
         * Token-ness for zone-change triggers where the entity may already be gone
         * (CR 704.5s sweeps tokens out of non-battlefield zones). Pass [ZoneChangeEvent.lastKnown?.wasToken == true]
         * so `IsNontoken` / `IsToken` can still resolve. When `null`, the token bit is read
         * from the base state via the projected snapshot (entity must still exist).
         */
        lastKnownWasToken: Boolean? = null,
        /**
         * Last-known base power/toughness (layer 7b) for zone-change triggers whose entity has left
         * the battlefield — its projection entry is gone, so without these a base-P/T read would
         * fall back to the printed value and miss a copy or "base power is N" effect (CR 608.2h).
         */
        lastKnownBasePower: Int? = null,
        lastKnownBaseToughness: Int? = null
    ): Boolean {
        fun isToken(): Boolean {
            if (lastKnownWasToken != null) return lastKnownWasToken
            val entity = projected.getBaseState().getEntity(entityId) ?: return false
            return entity.has<com.wingedsheep.engine.state.components.identity.TokenComponent>()
        }
        // Projected colors (layer 5) while the entity has a projection entry, as PredicateEvaluator
        // reads them; printed colors for a card off the battlefield.
        fun colors(): Set<String> =
            projected.getProjectedValues(entityId)?.colors ?: projected.offBattlefieldColors(entityId)
                ?: cardComponent.colors.map { it.name }.toSet()
        // Off the battlefield (a spell on the stack, a card that just moved) a printed P/T is read
        // directly and a `*` is its characteristic-defining ability evaluated in place (CR 604.3).
        fun unprojectedStat(isPower: Boolean): Int? =
            predicateEvaluator.amounts.offBattlefieldStat(projected.getBaseState(), entityId, isPower, projected)
        return when (predicate) {
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> cardComponent.typeLine.isCreature
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand -> cardComponent.typeLine.isLand
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsArtifact -> cardComponent.typeLine.isArtifact
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsEnchantment -> cardComponent.typeLine.isEnchantment
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPlaneswalker -> com.wingedsheep.sdk.core.CardType.PLANESWALKER in cardComponent.typeLine.cardTypes
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsBattle -> cardComponent.typeLine.isBattle
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsKindred -> cardComponent.typeLine.isKindred
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsInstant -> cardComponent.typeLine.isInstant
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsSorcery -> cardComponent.typeLine.isSorcery
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsBasicLand -> cardComponent.typeLine.isLand && cardComponent.typeLine.supertypes.contains(com.wingedsheep.sdk.core.Supertype.BASIC)
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent -> cardComponent.typeLine.isPermanent
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonland -> !cardComponent.typeLine.isLand
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNoncreature -> !cardComponent.typeLine.isCreature
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonenchantment -> !cardComponent.typeLine.isEnchantment
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonartifact -> !cardComponent.typeLine.isArtifact
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLegendary -> cardComponent.typeLine.isLegendary
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsSnow -> cardComponent.typeLine.isSnow
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonlegendary -> !cardComponent.typeLine.isLegendary
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype ->
                cardComponent.typeLine.hasSubtype(predicate.subtype)
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasAnyOfSubtypes ->
                predicate.subtypes.any { cardComponent.typeLine.hasSubtype(it) }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NotSubtype ->
                !cardComponent.typeLine.hasSubtype(predicate.subtype)
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueAtLeast -> {
                val cmc = if (isFaceDown) 0 else ManaValues.of(projected.getBaseState(), entityId, cardComponent)
                cmc >= predicate.min
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueAtMost -> {
                val cmc = if (isFaceDown) 0 else ManaValues.of(projected.getBaseState(), entityId, cardComponent)
                cmc <= predicate.max
            }
            // Entity-relative — TriggerMatcher has no entity context; predicate doesn't apply here.
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueAtMostEntity -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueAtMostEntityManaSpent -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerGreaterThanEntity -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerAtMostEntity -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerLessThanEntity -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.CompareNumericProperty -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.SharesColorWithPermanentYouControl -> false
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueEquals -> {
                val cmc = if (isFaceDown) 0 else ManaValues.of(projected.getBaseState(), entityId, cardComponent)
                cmc == predicate.value
            }
            com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueIsEven -> {
                val cmc = if (isFaceDown) 0 else ManaValues.of(projected.getBaseState(), entityId, cardComponent)
                cmc % 2 == 0
            }
            com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaValueIsOdd -> {
                val cmc = if (isFaceDown) 0 else ManaValues.of(projected.getBaseState(), entityId, cardComponent)
                cmc % 2 != 0
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasManaSymbolInCost ->
                // Printed cost's symbols, not the computed CMC. Face-down has no mana cost.
                if (isFaceDown) false else cardComponent.manaCost.has(predicate.kind)
            com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasRepeatedManaSymbol ->
                if (isFaceDown) false else cardComponent.manaCost.hasRepeatedSymbol
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ManaCostIs ->
                if (isFaceDown) false else cardComponent.manaCost == predicate.manaCost
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ColoredManaSymbolsAtLeast ->
                // "a noncreature spell with one or more blue mana symbols in its mana cost"
                // (Namor the Sub-Mariner). Printed cost, shared counting rule (CR 107.4e/f);
                // face-down objects have no mana cost (CR 708.2).
                if (isFaceDown) false
                else cardComponent.manaCost.coloredSymbolCount(predicate.colors.toSet()) >= predicate.min
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerAtLeast -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                power >= predicate.min
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerAtMost -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                power <= predicate.max
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerEquals -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                power == predicate.value
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ToughnessAtLeast -> {
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                toughness >= predicate.min
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ToughnessAtMost -> {
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                toughness <= predicate.max
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ToughnessEquals -> {
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                toughness == predicate.value
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerOrToughnessAtLeast -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                power >= predicate.min || toughness >= predicate.min
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerOrToughnessAtMost -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                power <= predicate.max || toughness <= predicate.max
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.TotalPowerAndToughnessAtMost -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                (power + toughness) <= predicate.max
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.ToughnessGreaterThanPower -> {
                val power = if (isFaceDown) 2
                    else lastKnownPower ?: projected.getPower(entityId) ?: unprojectedStat(isPower = true) ?: 0
                val toughness = if (isFaceDown) 2
                    else lastKnownToughness ?: projected.getToughness(entityId) ?: unprojectedStat(isPower = false) ?: 0
                toughness > power
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.BasePowerEquals -> {
                // Face-down: a 2/2 set by CR 708.2a, so its base power is 2.
                val basePower = if (isFaceDown) 2
                    else lastKnownBasePower ?: projected.getBasePower(entityId) ?: unprojectedStat(isPower = true)
                basePower == predicate.value
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.BaseToughnessEquals -> {
                val baseToughness = if (isFaceDown) 2
                    else lastKnownBaseToughness ?: projected.getBaseToughness(entityId) ?: unprojectedStat(isPower = false)
                baseToughness == predicate.value
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.PowerGreaterThanBase -> {
                // Self-relative: last-known/projected power at event time vs the object's own
                // effective (layer-7b) base power, printed base once it has no projection entry.
                // Face-down (base 2/2, power 2) never exceeds its base.
                if (isFaceDown) false
                else {
                    val basePower = lastKnownBasePower ?: projected.getBasePower(entityId) ?: cardComponent.baseStats?.basePower
                    val power = lastKnownPower ?: projected.getPower(entityId) ?: basePower
                    basePower != null && power != null && power > basePower
                }
            }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasKeyword ->
                projected.hasKeyword(entityId, predicate.keyword)
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NotKeyword ->
                !projected.hasKeyword(entityId, predicate.keyword)
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsToken -> isToken()
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNontoken -> !isToken()
            // Face-down permanents are colorless (CR 708.2).
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasExactlyColors ->
                (if (isFaceDown) 0 else colors().size) == predicate.count
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasColor ->
                !isFaceDown && predicate.color.name in colors()
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NotColor ->
                isFaceDown || predicate.color.name !in colors()
            // Static whole-card layout characteristic, so it is read off the card component and is
            // unaffected by face-down status or by which face is currently up.
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsDoubleFaced ->
                cardComponent.isDoubleFaced
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.Or ->
                predicate.predicates.any { matchesCardPredicate(it, cardComponent, projected, entityId, isFaceDown, lastKnownPower, lastKnownToughness, lastKnownWasToken, lastKnownBasePower, lastKnownBaseToughness) }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.And ->
                predicate.predicates.all { matchesCardPredicate(it, cardComponent, projected, entityId, isFaceDown, lastKnownPower, lastKnownToughness, lastKnownWasToken, lastKnownBasePower, lastKnownBaseToughness) }
            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.Not ->
                !matchesCardPredicate(predicate.predicate, cardComponent, projected, entityId, isFaceDown, lastKnownPower, lastKnownToughness, lastKnownWasToken, lastKnownBasePower, lastKnownBaseToughness)
            else -> error(
                "TriggerMatcher.matchesCardPredicate has no branch for ${predicate::class.simpleName}. " +
                "Add an explicit branch — silent pass-through hid the IsNontoken bug for months."
            )
        }
    }

    /**
     * The atom of [trigger] that [event] matched: the first matching constituent of an
     * [EventPattern.AnyOf] (recursively), or [trigger] itself when it isn't a disjunction. The
     * per-object expansions in [TriggerDetector] key on the atom's shape, so a `Triggers.or` trigger
     * fires per attacker / blocker exactly like its bare atom. Call only after [matchesTrigger]
     * returned true.
     */
    fun matchedAtom(
        trigger: EventPattern,
        binding: TriggerBinding,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): EventPattern = when (trigger) {
        is EventPattern.AnyOf -> trigger.events.indices
            .firstOrNull { matchesTrigger(trigger.events[it], trigger.bindingAt(it, binding), event, sourceId, controllerId, state) }
            ?.let { matchedAtom(trigger.events[it], trigger.bindingAt(it, binding), event, sourceId, controllerId, state) }
            ?: trigger
        else -> trigger
    }

    /**
     * The battlefield-exit atoms of [trigger]: the trigger itself when it is a
     * [EventPattern.ZoneChangeEvent] from the battlefield, or every such member of an
     * [EventPattern.AnyOf] (`Triggers.or(self.transforms(), self.dies())`). The look-back detectors
     * classify a departed permanent's abilities by these, so a disjunction that names a dies / leaves
     * atom is seen exactly like the bare atom would be.
     */
    fun battlefieldExitAtoms(trigger: EventPattern): List<EventPattern.ZoneChangeEvent> =
        com.wingedsheep.engine.event.battlefieldExitAtoms(trigger)

    /**
     * Check if a trigger is a death trigger (ZoneChangeEvent from battlefield to graveyard), or a
     * disjunction with such an atom.
     */
    fun isDeathTrigger(trigger: EventPattern): Boolean =
        battlefieldExitAtoms(trigger).any { it.to == Zone.GRAVEYARD }

    /**
     * Check if a trigger matches a leaves-battlefield pattern (ZoneChangeEvent from battlefield,
     * to=null), or is a disjunction with such an atom.
     */
    fun isLeavesBattlefieldTrigger(trigger: EventPattern): Boolean =
        battlefieldExitAtoms(trigger).any { it.to == null }

    /**
     * Check if a trigger fires for a specific battlefield-exit destination
     * (e.g., "When this is exiled from the battlefield" → trigger.to = EXILE), directly or through
     * a disjunction member.
     *
     * Excludes [Zone.GRAVEYARD] — death triggers are handled by [isDeathTrigger]
     * and [DeathAndLeaveTriggerDetector.detectDeathTriggers], so matching here
     * would double-fire. Generic "leaves the battlefield" triggers (to = null)
     * are matched by [isLeavesBattlefieldTrigger] instead.
     */
    fun isLeavesBattlefieldToZoneTrigger(trigger: EventPattern, eventToZone: Zone): Boolean {
        if (eventToZone == Zone.GRAVEYARD) return false
        return battlefieldExitAtoms(trigger).any { it.to == eventToZone }
    }

    /**
     * Check binding for AttackEvent: SELF means sourceId must be in attackers.
     */
    fun checkBinding(binding: TriggerBinding, sourceId: EntityId, entityIds: List<EntityId>): Boolean {
        return when (binding) {
            TriggerBinding.SELF -> sourceId in entityIds
            TriggerBinding.OTHER -> entityIds.any { it != sourceId }  // "whenever another creature attacks"
            TriggerBinding.ANY -> true
            TriggerBinding.ATTACHED -> false // handled by AttachmentTriggerDetector
        }
    }

    /**
     * [EventPattern.PermanentTappedForMana.permanentFilter] against the tapped permanent, relative to the trigger's
     * source and controller. Shared by the main path and the ATTACHED path
     * ([AttachmentTriggerDetector]) so the two can't disagree about which permanents count.
     */
    fun matchesPermanentFilter(
        state: GameState,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        permanentId: EntityId,
        sourceId: EntityId,
        controllerId: EntityId,
    ): Boolean = predicateEvaluator.matches(
        state, state.projectedState, permanentId, filter,
        com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = sourceId)
    )

    /**
     * Check if a Player filter matches the event's player. `EachOpponent` is a real opponent test
     * ([GameState.isOpponentOf]) — in a team game the controller's teammate is not "an opponent",
     * so "whenever an opponent gains life" must not fire off your own partner (CR 102.3).
     *
     * The source-recorded references need the observing ability's [sourceId]:
     * [Player.EnchantedPlayer] is the player the source Aura is attached to ("whenever enchanted
     * player casts a spell", Curse of Silence), [Player.ChosenOpponent] / [Player.ChosenPlayer] the
     * player chosen as the source entered — and a source that names nobody matches nobody, as
     * [matchesPlayerForStep] does. Callers that don't pass a source keep the permissive fallback the
     * other unresolved references use.
     */
    fun matchesPlayer(
        state: GameState,
        player: Player,
        eventPlayerId: EntityId,
        controllerId: EntityId,
        sourceId: EntityId? = null,
    ): Boolean {
        return when (player) {
            Player.EachDefendingPlayer -> eventPlayerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
            Player.EachAttackedPlayer -> eventPlayerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
            Player.You -> eventPlayerId == controllerId
            Player.Each -> true
            Player.EachOpponent -> state.isOpponentOf(eventPlayerId, controllerId)
            Player.EachOtherPlayer -> eventPlayerId != controllerId && eventPlayerId in state.activePlayers
            Player.EachTeammate -> eventPlayerId in state.getTeammates(controllerId)
            Player.EnchantedPlayer ->
                sourceId == null || TargetResolutionUtils.enchantedPlayer(sourceId, state) == eventPlayerId
            Player.ChosenOpponent ->
                sourceId == null || state.getEntity(sourceId)?.chosenOpponent() == eventPlayerId
            Player.ChosenPlayer ->
                sourceId == null || state.getEntity(sourceId)?.chosenPlayer() == eventPlayerId
            else -> true
        }
    }

    /**
     * Check if a BecomesTargetEvent matches a BecomesTargetEvent trigger.
     * Validates binding (SELF = targeted entity is this permanent) and
     * checks the targetFilter against the targeted entity.
     */
    fun matchesBecomesTargetTrigger(
        trigger: EventPattern.BecomesTargetEvent,
        binding: TriggerBinding,
        event: BecomesTargetEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        // Check binding: SELF means this permanent was targeted
        when (binding) {
            TriggerBinding.SELF -> if (event.targetEntityId != sourceId) return false
            TriggerBinding.OTHER -> if (event.targetEntityId == sourceId) return false
            TriggerBinding.ANY -> { /* no entity restriction */ }
            TriggerBinding.ATTACHED -> return false // handled by AttachmentTriggerDetector
        }

        // A player-only trigger ("whenever you become the target …" — Amulet of Safekeeping) has no
        // object half: a targeted permanent or spell never wakes it.
        if (!event.targetIsPlayer && !trigger.includeObjectTargets) return false

        // Spell targets fire only for triggers that opted in ("... or a creature spell you control",
        // e.g. Surrak). Permanent-only wording ("a creature you control" — Pawpatch Recruit, Daru
        // Spiritualist) must not react to a creature spell on the stack being targeted.
        if (event.targetIsSpell && !trigger.includeSpellTargets) return false

        // Same opt-in for player targets, narrowed to the players the trigger names: "a player or
        // permanent" (Loki, God of Mischief — `Player.Any`), "you or another permanent you control"
        // (Valkmira, Protector's Shield — `Player.You`). Every other becomes-target wording in the
        // pool is about objects (null), so a targeted player must not wake them.
        if (event.targetIsPlayer) {
            val matches = when (val players = trigger.playerTargets) {
                null -> false
                Player.Any, Player.Each -> true
                Player.You, Player.EachOpponent ->
                    matchesPlayer(state, players, event.targetEntityId, controllerId, sourceId)
                // Fail closed: `matchesPlayer`'s permissive fallback would fire on every player.
                else -> false
            }
            if (!matches) return false
        }

        // "Becomes the target of a spell" (King of the Oathbreakers) ignores abilities;
        // "becomes the target of an ability" (Loki, God of Mischief) ignores spells. Both read the
        // same `sourceIsSpell` axis stamped by StackResolver.emitBecomesTarget.
        if (trigger.spellsOnly && !event.sourceIsSpell) return false
        if (trigger.abilitiesOnly && event.sourceIsSpell) return false

        // "becomes the target of a **backup** ability" (Mirror-Shield Hoplite). An ability on the
        // stack has no card data for `sourceFilter` to read; what kind of ability it is travels on
        // its stack component instead (TriggeredAbility.isBackup).
        if (trigger.backupAbilitiesOnly) {
            if (event.sourceIsSpell) return false
            val onStack = state.getEntity(event.sourceEntityId)?.get<TriggeredAbilityOnStackComponent>()
            if (onStack?.isBackup != true) return false
        }

        // "… an ability that targets only it" (Agrus Kos): every chosen target of the targeting
        // object is the matched one — players included, so an ability aimed at this creature and a
        // player doesn't qualify. Mirrors SpellCastPredicate.TargetsOnlySource; reads the raw list
        // the stack object went on with, so several slots all pointed here still match.
        if (trigger.targetsOnlyIt) {
            val chosen = state.getEntity(event.sourceEntityId)
                ?.get<TargetsComponent>()
                ?.targets
                ?: return false
            if (chosen.isEmpty() || chosen.any { it.entityId() != event.targetEntityId }) return false
        }

        // "becomes the target of an **Aura** spell" (Brine Comber) — narrow by the targeting
        // object's own card data. A spell is read off the stack; an ability on the stack has no
        // card data, so it is read through the permanent whose ability it is — "an ability of a
        // land you control named Labyrinth of Skophos" (Skophos Maze-Warden). That permanent is
        // read live (projected types), or — when its own cost sacrificed it — as it last existed
        // (CR 113.7a). A source with no card data left to read fails closed.
        val sourceFilter = trigger.sourceFilter
        if (sourceFilter != null) {
            val sourcePredicateContext = PredicateContext(controllerId = controllerId, sourceId = sourceId)
            if (!matchesTargetingSource(state, event, sourceFilter, sourcePredicateContext)) return false
        }

        // Valiant: check if the targeting spell/ability is controlled by "you" (the trigger's controller)
        if (trigger.byYou && event.controllerId != controllerId) return false

        // "a spell or ability an opponent controls" (ward included): a teammate's doesn't count.
        if (trigger.byOpponent && !state.areOpponents(event.controllerId, controllerId)) return false

        // "for the first time each turn". With a controller restriction (Valiant — "a spell or
        // ability you control") the window is that controller's: an opponent targeting it first
        // doesn't close it. Unrestricted (Angelic Cub) it is any spell or ability's.
        if (trigger.firstTimeEachTurn) {
            val first = if (trigger.byYou || trigger.byOpponent) event.firstTimeByThisController
            else event.firstTimeThisTurn
            if (!first) return false
        }

        // Check targetFilter against the targeted entity. The target is live (a battlefield
        // permanent, or a spell on the stack for includeSpellTargets), so evaluate the whole
        // filter through PredicateEvaluator: card predicates read projected types when the
        // entity has a battlefield projection — an animated land IS "a creature you control"
        // while the effect lasts — and fall back to base card data for stack objects; the
        // controller predicate likewise falls back to the spell's caster (Surrak, Elusive
        // Hunter). Targeted abilities on the stack carry no card data and never match. A targeted
        // player was already matched against `playerTargets` above — the object filter narrows
        // only the object half.
        if (!event.targetIsPlayer && trigger.targetFilter != GameObjectFilter.Any) {
            val targetContainer = state.getEntity(event.targetEntityId) ?: return false
            if (!targetContainer.has<CardComponent>()) return false
            val predicateContext = PredicateContext(controllerId = controllerId, sourceId = sourceId)
            if (!predicateEvaluator.matches(
                    state, state.projectedState, event.targetEntityId, trigger.targetFilter, predicateContext
                )) return false
        }

        return true
    }

    /**
     * [EventPattern.BecomesTargetEvent.sourceFilter] against what did the targeting: the spell
     * itself, or the source permanent of the ability on the stack.
     */
    private fun matchesTargetingSource(
        state: GameState,
        event: BecomesTargetEvent,
        sourceFilter: GameObjectFilter,
        context: PredicateContext
    ): Boolean {
        val targeting = state.getEntity(event.sourceEntityId) ?: return false
        val activated = targeting.get<ActivatedAbilityOnStackComponent>()
        val abilitySourceId = activated?.sourceId
            ?: targeting.get<TriggeredAbilityOnStackComponent>()?.sourceId
        if (abilitySourceId == null) {
            if (!targeting.has<CardComponent>()) return false
            return predicateEvaluator.matches(state, state.projectedState, event.sourceEntityId, sourceFilter, context)
        }
        if (abilitySourceId in state.getBattlefield()) {
            return predicateEvaluator.matches(state, state.projectedState, abilitySourceId, sourceFilter, context)
        }
        val lastKnown = activated?.sacrificedPermanents?.firstOrNull { it.entityId == abilitySourceId } ?: return false
        return predicateEvaluator.matchesSnapshot(state, lastKnown, sourceFilter, context, zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD)
    }

    /** Combat/noncombat gate for a damage trigger; [DamageType.Any] matches both. */
    fun matchesDamageType(damageType: DamageType, event: DamageDealtEvent): Boolean =
        damageType == DamageType.Any ||
            (damageType == DamageType.Combat && event.isCombatDamage) ||
            (damageType == DamageType.NonCombat && !event.isCombatDamage)

    fun matchesDealsDamageTrigger(
        trigger: EventPattern.DealsDamageEvent,
        event: DamageDealtEvent,
        state: GameState,
        controllerId: EntityId,
        /**
         * The permanent bearing the observing ability — what the recipient's source-relative
         * readings (`Recipient.EnchantedPlayer`, `Recipient.Self`, an `attachedToBySource()`
         * filter) are relative to. Null when there is none, and those readings then fail closed.
         */
        abilitySourceId: EntityId? = null
    ): Boolean {
        val combatMatches = matchesDamageType(trigger.damageType, event)
        // The recipient is read as it was when the damage was dealt when it has since left the
        // battlefield — a creature destroyed by this very damage is still "a creature an opponent
        // controls" (CR 603.10), even a token already swept out of existence.
        val recipientMatches = predicateEvaluator.matchesRecipient(
            state, state.projectedState, event.targetId, trigger.recipient,
            PredicateContext(controllerId = controllerId, sourceId = abilitySourceId),
            lastKnown = event.targetLastKnown,
        )
        // Check sourceFilter (e.g., "creature you control" for Gossip's Talent)
        val sourceMatches = matchesDamageSourceFilter(trigger.sourceFilter, event, state, controllerId, abilitySourceId)
        // "Excess damage" triggers (Fall of Cair Andros) fire only when the recipient took
        // damage past lethal — CR 120.4a. Non-creature targets and at-or-below-lethal hits leave
        // event.excessAmount at 0 and silently fail this gate.
        if (trigger.exactAmount != null && event.amount != trigger.exactAmount) return false
        val excessMatches = !trigger.requireExcess || event.excessAmount > 0
        val requirementsMatch = trigger.requires.all { requirement ->
            when (requirement) {
                DamagePredicate.RecipientInChosenPair -> abilitySourceId != null &&
                    otherChosenPlayer(state, abilitySourceId, event.targetId) != null
                DamagePredicate.SourceHadToAttackThisCombat -> event.sourceLastKnown?.hadToAttack
                    ?: (event.sourceId?.let { state.getEntity(it) }
                        ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()?.hadToAttack == true)
                DamagePredicate.SourceSoleTargetIsRecipient -> {
                    event.sourceTargetIdsAtDamage?.singleOrNull() == event.targetId
                }
            }
        }
        return combatMatches && recipientMatches && sourceMatches && excessMatches && requirementsMatch
    }

    /**
     * Whether the *source* of [event] matches [sourceFilter], evaluated relative to [controllerId]
     * so controller-relative predicates ("a source you control" / "an opponent controls") read from
     * the observing permanent's controller. A null filter matches every source — "whenever you're
     * dealt damage" names no source at all (Sun Droplet), and a source-blind trigger must not be
     * narrowed to creatures.
     *
     * Shared by [matchesDealsDamageTrigger] and the damage-to-you observer path in
     * [DamageTriggerDetector.detectDamageToControllerTriggers], which reaches the same triggers
     * through a different index and must apply the same gate.
     *
     * [abilitySourceId] is the permanent bearing the observing ability, so a source-relative filter
     * reads against it — "another source you control" is `Any.youControl().notSourceItself()`
     * (Ghyrson Starn, Kelermorph; Talon of Pain).
     */
    fun matchesDamageSourceFilter(
        sourceFilter: GameObjectFilter?,
        event: DamageDealtEvent,
        state: GameState,
        controllerId: EntityId?,
        abilitySourceId: EntityId? = null
    ): Boolean {
        if (sourceFilter == null || event.sourceId == null) return true
        val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
            controllerId = controllerId ?: EntityId(""),
            sourceId = abilitySourceId
        )
        // A source that died to the very damage it dealt (a creature trading in combat) has left
        // the battlefield by the time detection runs — a token has ceased to exist outright. It
        // still dealt the damage, so read it as it last existed (CR 603.10): a stolen creature is
        // still "you control", an animated land still a creature. The combat-damage batch triggers
        // do the same. So does any other source that has since changed zones and become a new
        // object (CR 400.7): a recolored creature sacrificed for its own damage ability, or one half
        // of a split card, whose graveyard card has both halves' colors. A source that is still the
        // object that dealt the damage is read live.
        val lastKnown = event.sourceLastKnown
        val departed = state.getEntity(event.sourceId) == null ||
            (event.isCombatDamage && event.sourceId !in state.getBattlefield()) ||
            lastKnown?.objectRef?.let { !state.isCurrentObject(it) } == true
        if (departed && lastKnown != null) {
            return predicateEvaluator.matchesSnapshot(
                state, lastKnown, sourceFilter, predicateContext,
                // Only a permanent carries an entry timestamp; any other zone isn't recorded.
                zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD.takeIf { lastKnown.battlefieldEntryTimestamp != null }
            )
        }
        return predicateEvaluator.matches(
            state, state.projectedState, event.sourceId, sourceFilter, predicateContext
        )
    }

    fun matchesStepTrigger(
        trigger: EventPattern,
        step: Step,
        controllerId: EntityId,
        state: GameState,
        sourceId: EntityId? = null
    ): Boolean {
        if (trigger is EventPattern.AnyOf) {
            return trigger.events.any { matchesStepTrigger(it, step, controllerId, state, sourceId) }
        }
        if (trigger !is EventPattern.StepEvent) return false
        if (step != trigger.step) return false
        // beginUpkeep rotates the active team's snapshots before trigger detection. An empty
        // previous board still counts as an upkeep, while a skipped upkeep never rotates it.
        if (trigger.firstUpkeepOfGame) {
            val active = state.activePlayerId ?: return false
            if (state.controlAtUpkeepStart[active]?.previous != null) return false
        }
        return matchesPlayerForStep(trigger.player, controllerId, state, sourceId)
    }

    /**
     * Whether a step trigger owned by [controllerId] fires this step. "Your" step is the *team's*
     * step in Two-Headed Giant (CR 805.4d): every member of the active team sees their own "at the
     * beginning of your upkeep/draw/end step" trigger fire, and a nonactive player's "each opponent's
     * step" trigger fires while the opposing team is active. In a non-team game this reduces to the
     * ordinary active-player comparison. (The 805.4d per-opponent *multiplicity* nuance — firing once
     * per opposing teammate — is not yet modelled; the trigger fires once.)
     *
     * [Player.ChosenOpponent] keys the step to the opponent stored on the source permanent when
     * it entered (`ChoiceSlot.OPPONENT`, via [com.wingedsheep.sdk.scripting.EntersWithChoice]) —
     * The Rack: "at the beginning of the chosen player's upkeep". The trigger fires only on that
     * player's step; without [sourceId] (or before a choice is recorded) it can't resolve and
     * doesn't fire, rather than firing on every player's step. [Player.EnchantedPlayer] keys it to
     * the player the source Aura enchants, the same way.
     */
    fun matchesPlayerForStep(
        player: Player,
        controllerId: EntityId,
        state: GameState,
        sourceId: EntityId? = null
    ): Boolean {
        return when (player) {
            Player.EachDefendingPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state).any { state.isActiveTurnFor(it) }
            Player.EachAttackedPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state).any { state.isActiveTurnFor(it) }
            Player.You -> state.isActiveTurnFor(controllerId)
            Player.Each -> true
            Player.EachOpponent -> !state.isActiveTurnFor(controllerId)
            // A shared team turn (CR 805) is your turn too, so it is not "another player's" step.
            Player.EachOtherPlayer -> !state.isActiveTurnFor(controllerId)
            Player.EachTeammate -> state.getTeammates(controllerId).any { state.isActiveTurnFor(it) }
            Player.ChosenOpponent -> {
                val chosen = sourceId?.let { state.getEntity(it)?.chosenOpponent() } ?: return false
                state.isActiveTurnFor(chosen)
            }
            // "At the beginning of that player's upkeep" on a permanent that recorded a player as
            // it entered (Takklemaggot as a non-Aura enchantment).
            Player.ChosenPlayer -> {
                val chosen = sourceId?.let { state.getEntity(it)?.chosenPlayer() } ?: return false
                state.isActiveTurnFor(chosen)
            }
            // "At the beginning of enchanted player's [step]" (Shadow of the Second Sun) — the
            // player this Aura is attached to. Not attached to a player: the trigger can't fire.
            Player.EnchantedPlayer -> {
                val enchanted = sourceId
                    ?.let { state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId }
                    ?.takeIf { it in state.turnOrder }
                    ?: return false
                state.isActiveTurnFor(enchanted)
            }
            else -> true
        }
    }

    fun matchesSpellFilter(
        spellFilter: GameObjectFilter,
        event: SpellCastEvent,
        state: GameState,
        triggerSourceId: EntityId?,
        observerId: EntityId
    ): Boolean = matchesSpellFilter(spellFilter, event.spellEntityId, event.casterId, state, triggerSourceId, observerId)

    /** [matchesSpellFilter] over a spell on the stack by id — a cast spell or a copy alike. */
    fun matchesSpellFilter(
        spellFilter: GameObjectFilter,
        spellEntityId: EntityId,
        spellControllerId: EntityId,
        state: GameState,
        triggerSourceId: EntityId?,
        observerId: EntityId
    ): Boolean {
        if (spellFilter == GameObjectFilter.Any) return true

        // A spell cast face down is judged as the 2/2 creature it is (CR 708.2), by the evaluator.
        // A spell filter reads the caster's zones (Dragonlord Kolaghan). Only a predicate
        // about what the spell targets uses the observing ability's controller (Reparations).
        val context = PredicateContext(
            controllerId = spellControllerId,
            sourceId = triggerSourceId,
            spellTargetObserverId = observerId
        )
        return predicateEvaluator.matches(state, state.projectedState, spellEntityId, spellFilter, context)
    }

    /**
     * Check whether the spell was cast from the zone required by the trigger
     * (e.g., HAND for "Whenever you cast a spell from your hand"). When the
     * trigger doesn't specify a zone, every cast matches.
     */
    /**
     * Resolve one [SpellCastPredicate] against the runtime [SpellCastEvent].
     *
     * Add a new branch here when extending [SpellCastPredicate] with a new
     * cast-time fact. The matcher is conjunctive — every predicate the
     * trigger declares must hold.
     *
     * [SpellCastPredicate.PaidWithManaFromSubtype] matches against
     * [SpellCastEvent.spentManaSubtypes] (any producing-source subtype, snapshotted at production);
     * [SpellCastPredicate.PaidWithManaFromSource] matches the trigger's own source against
     * [SpellCastEvent.spentManaSourceIds]. See [ManaPoolComponent.manaBySubtype].
     */
    /**
     * "Whenever you activate an ability that targets [a creature or player]" — true when the
     * activated ability on the stack ([abilityEntityId]) has at least one chosen target satisfying
     * [match]. The ability's chosen targets live on its [TargetsComponent]; a non-targeting ability
     * has no such component, so this returns false (the trigger doesn't fire).
     */
    private fun matchesAbilityTargetConstraint(
        abilityEntityId: EntityId?,
        match: Recipient,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        if (abilityEntityId == null) return false
        val targets = state.getEntity(abilityEntityId)?.get<TargetsComponent>()?.targets ?: return false
        return targets.any { target -> matchesAbilityTarget(target, match, sourceId, controllerId, state) }
    }

    /** True if a single chosen target — a player or an object — is the [match] recipient. */
    private fun matchesAbilityTarget(
        target: ChosenTarget,
        match: Recipient,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        val targetId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Card -> target.cardId
            is ChosenTarget.Spell -> target.spellEntityId
            is ChosenTarget.Player -> target.playerId
        }
        return predicateEvaluator.matchesRecipient(
            state, state.projectedState, targetId, match,
            PredicateContext(controllerId = controllerId, sourceId = sourceId)
        )
    }

    /**
     * Resolve one [AttackPredicate] against the runtime [AttackersDeclaredEvent].
     *
     * Add a new branch here when extending [AttackPredicate] with a new
     * attack-time fact. The matcher is conjunctive — every predicate the
     * trigger declares must hold.
     *
     * [state] is threaded for predicates that must read **projected** creature stats across the
     * attacking band (Training's [AttackPredicate.AttackedAlongsideGreaterPower], pack tactics'
     * [AttackPredicate.AttackersTotalPowerAtLeast]); count-only and
     * stamped-set predicates ignore it.
     */
    internal fun matchesAttackPredicate(
        predicate: AttackPredicate,
        event: AttackersDeclaredEvent,
        boundEntityId: EntityId,
        state: GameState
    ): Boolean = when (predicate) {
        AttackPredicate.Goaded -> predicateEvaluator.cardRegistry?.let {
            com.wingedsheep.engine.mechanics.combat.GoadRules(state, it, predicateEvaluator).isGoaded(boundEntityId)
        } ?: false
        AttackPredicate.Alone -> event.attackers.size == 1
        is AttackPredicate.AttackerCountAtLeast -> event.attackers.size >= predicate.n
        // Pack tactics: the declared attackers' total PROJECTED power, read at declaration (the
        // matcher runs when the trigger is detected, before any priority window).
        is AttackPredicate.AttackersTotalPowerAtLeast -> {
            val projected = state.projectedState
            event.attackers.sumOf { projected.getPower(it) ?: 0 } >= predicate.n
        }
        // Per-attacker: the trigger's own source (SELF / the attached creature) is among the
        // creatures attacking for the first time this turn. Stamped on the event at declaration
        // (post-declaration state can't tell, since the per-turn attacker set already includes it).
        AttackPredicate.FirstTimeEachTurn -> boundEntityId in event.firstTimeAttackers
        // Per-attacker: the trigger's own source was declared as attacking a player (not a
        // planeswalker or battle). Stamped on the event at declaration (CR 508.1 defender kind).
        AttackPredicate.DefenderIsPlayer -> boundEntityId in event.attackersAgainstPlayer
        // The attacked player must hold the designation at declaration. Attacking a planeswalker
        // they control or a battle they protect never qualifies (CR 508.1).
        is AttackPredicate.DefenderHasDesignation -> {
            val holder = when (predicate.designation) {
                com.wingedsheep.sdk.core.PlayerDesignation.MONARCH -> state.monarch
                com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE -> state.initiative
            }
            holder != null && boundEntityId in event.attackersAgainstPlayer &&
                state.getEntity(boundEntityId)
                    ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()?.defenderId == holder
        }
        // Per-attacker: the trigger's own source was declared as attacking a battle.
        AttackPredicate.DefenderIsBattle -> boundEntityId in event.attackersAgainstBattle
        // Per-attacker: the trigger's own source is the only creature declared as attacking its
        // player (CR 506.6). Needs every attacker's defender, so it's stamped at declaration.
        AttackPredicate.AloneAgainstPlayer -> boundEntityId in event.attackersAloneAgainstPlayer
        // Training (CR 702.149a): the source attacked, and at least one *other* declared attacker
        // has strictly greater PROJECTED power (Rule 613 layers — so an anthem/aura on the other
        // attacker counts). Read every power through the cached projected state, never raw
        // CreatureStatsComponent, per the projected-state load-bearing rule.
        AttackPredicate.AttackedAlongsideGreaterPower -> {
            if (boundEntityId !in event.attackers) {
                false
            } else {
                val projected = state.projectedState
                val myPower = projected.getPower(boundEntityId) ?: 0
                event.attackers.any { other ->
                    other != boundEntityId && (projected.getPower(other) ?: 0) > myPower
                }
            }
        }
    }

    private fun matchesSpellCastPredicate(
        predicate: SpellCastPredicate,
        event: SpellCastEvent,
        state: GameState,
        sourceId: com.wingedsheep.sdk.model.EntityId,
        controllerId: com.wingedsheep.sdk.model.EntityId
    ): Boolean = when (predicate) {
        is SpellCastPredicate.CastFromZone -> {
            val spellComponent = state.getEntity(event.spellEntityId)?.get<SpellOnStackComponent>()
            spellComponent?.castFromZone == predicate.zone
        }
        is SpellCastPredicate.CastFromZoneOtherThan -> {
            val spellComponent = state.getEntity(event.spellEntityId)?.get<SpellOnStackComponent>()
            val from = spellComponent?.castFromZone
            from != null && from != predicate.zone
        }
        // "a kicked spell" is specifically the kicker mechanic — a spell that declared some other
        // optional additional cost on the same rail (bargain, CR 702.166c) does not qualify.
        SpellCastPredicate.UsedTeamwork -> event.declaredCostSlot == ChoiceSlot.TEAMWORK
        SpellCastPredicate.WasKicked -> event.declaredCostSlot == ChoiceSlot.KICKED
        is SpellCastPredicate.PaidWithManaFromSubtype -> predicate.subtype in event.spentManaSubtypes
        is SpellCastPredicate.PaidWithManaFromSource -> sourceId in event.spentManaSourceIds
        is SpellCastPredicate.PaidWithManaFromCardType ->
            ManaSpentReader.cardTypeSpent(state, event.spellEntityId, predicate.cardType) >= predicate.atLeast
        // Snow mana is mana from a snow source (CR 107.4h); the spell's colors are read wherever it is.
        SpellCastPredicate.PaidWithSnowManaOfItsColors ->
            ManaSpentReader.snowColorsSpent(state, event.spellEntityId)
                .any { it in state.projectedState.colorSetOf(event.spellEntityId) }
        SpellCastPredicate.IsModal -> event.chosenModesCount > 0
        // "casts an instant or sorcery *card*": a cast copy of a card (CR 707.12) is a stack-style
        // copy — `CopyOfComponent` with no pre-copy snapshot — or a prepare-spell copy; neither
        // is a card (CR 707.10a sweeps them out of every non-stack zone for that reason).
        SpellCastPredicate.IsCard -> {
            val spell = state.getEntity(event.spellEntityId)
            spell != null && !spell.isCopyOfSpell()
        }
        SpellCastPredicate.HasXInCost ->
            state.getEntity(event.spellEntityId)?.get<CardComponent>()?.manaCost?.hasX == true
        SpellCastPredicate.TargetsSource -> castTargetEntities(event, state).contains(sourceId)
        // "targets only this" (Zada, Hedron Grinder; Mirrorwing Dragon). Every instance of the word
        // "target" on the spell must point at the source, so this reads the raw chosen-target list
        // rather than castTargetEntities — that helper drops player targets, and a spell aimed at
        // both this creature and a player targets more than only this creature.
        SpellCastPredicate.TargetsOnlySource -> {
            val chosen = state.getEntity(event.spellEntityId)
                ?.get<TargetsComponent>()
                ?.targets
                ?: emptyList()
            chosen.isNotEmpty() && chosen.all {
                it is com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent &&
                    it.entityId == sourceId
            }
        }
        // The trigger-time half of an intervening "if" (CR 603.4) over the copy effect's CR 707.10d
        // candidate set (Beamsplitter Mage) — the same computation the effect repeats on resolution.
        is SpellCastPredicate.CouldTargetOther ->
            com.wingedsheep.engine.handlers.effects.stack.CopyForOtherPossibleTargetsExecutor.otherPossibleTargets(
                state, targetFinder, predicateEvaluator, event.spellEntityId, predicate.filter,
                copierId = controllerId, filterSourceId = sourceId, differentController = predicate.differentController
            ).isNotEmpty()
        is SpellCastPredicate.TargetsMatching ->
            (!predicate.only || targetsSingleObject(event, state)) &&
                matchingCastTargets(predicate.filter, event, state, sourceId, controllerId).isNotEmpty()
        // Cast as an Adventure (CR 715.3): an ADVENTURE-layout card declares exactly one face —
        // the Adventure — so a recorded faceIndex on an adventurer card means the alternative
        // characteristics were used. Casting the same card as its creature half leaves faceIndex
        // null and does not match.
        SpellCastPredicate.CastAsAdventure -> {
            val spellComponent = state.getEntity(event.spellEntityId)?.get<SpellOnStackComponent>()
            val hasAdventure = state.getEntity(event.spellEntityId)
                ?.get<CardComponent>()?.hasAdventure == true
            hasAdventure && spellComponent?.faceIndex != null
        }
        // Cast as a prepare spell (CR 722.3c): the only way to cast a prepare spell is to cast the
        // copy a prepared permanent keeps in exile, and that copy carries the link back to its
        // source. The preparation card cast from hand as a creature carries no such link.
        SpellCastPredicate.CastAsPrepareSpell ->
            state.getEntity(event.spellEntityId)
                ?.has<com.wingedsheep.engine.state.components.battlefield.PreparedSpellCopyComponent>() == true
        // "a spell they don't own" — owner vs. the player who *cast* it, not vs. the trigger's
        // controller. The two coincide for the "whenever you cast a spell you don't own" wording
        // (Nita, Vaan), where `matchesPlayer(state, Player.You, …)` has already pinned casterId ==
        // controllerId; they diverge for "whenever *a player* casts a spell they don't own"
        // (Gonti, Night Minister), which observes every seat.
        SpellCastPredicate.NotOwnedByController -> {
            // Ownership lives on OwnerComponent for cards minted into a zone, but a card that has
            // only ever been library/exile content carries it on CardComponent — read both, or a
            // spell cast out of an opponent's exile reads as owner-less and never triggers.
            val spellEntity = state.getEntity(event.spellEntityId)
            val ownerId = spellEntity
                ?.get<OwnerComponent>()?.playerId
                ?: spellEntity?.get<CardComponent>()?.ownerId
            ownerId != null && ownerId != event.casterId
        }
        SpellCastPredicate.TargetsOpponent ->
            state.getEntity(event.spellEntityId)
                ?.get<TargetsComponent>()
                ?.targets
                .orEmpty()
                .any {
                    it is com.wingedsheep.engine.state.components.stack.ChosenTarget.Player &&
                        state.isOpponentOf(it.playerId, controllerId)
                }
        is SpellCastPredicate.SpellMatches -> matchesSpellFilter(predicate.filter, event, state, sourceId, controllerId)
        is SpellCastPredicate.AnyOf ->
            predicate.options.any { matchesSpellCastPredicate(it, event, state, sourceId, controllerId) }
    }

    /**
     * The just-cast spell's chosen targets that match [filter] — the list behind
     * [SpellCastPredicate.TargetsMatching], and the same list a "…, those creatures …" payoff acts
     * on. Deduplicated, so a spell with two instances of the word "target" both aimed at the same
     * creature yields it once (CR 601.2c); order follows the spell's target list.
     *
     * Read at *trigger detection* time, which is what makes it usable as a snapshot: the trigger
     * exists on the stack independently of the spell that caused it (CR 113.7a), so countering or
     * retargeting that spell in response to the trigger must not change what "those creatures" are.
     *
     * @return the matching target ids; empty when nothing matches (i.e. the predicate is false).
     */
    fun matchingCastTargets(
        filter: GameObjectFilter,
        event: SpellCastEvent,
        state: GameState,
        sourceId: EntityId,
        controllerId: EntityId
    ): List<EntityId> {
        val predicateContext = PredicateContext(
            controllerId = controllerId,
            sourceId = sourceId
        )
        return castTargetEntities(event, state).distinct().filter { targetId ->
            predicateEvaluator.matchesChosenTarget(
                state, state.projectedState, targetId, filter, predicateContext
            )
        }
    }

    /**
     * The targets a [EventPattern.SpellCastEvent] trigger captures for its payoff, or `null` when
     * the trigger says nothing about targets. One entry per
     * [SpellCastPredicate.TargetsMatching] filter the trigger gates on, intersected — the gate and
     * the capture are the same computation, so "which targets made it trigger" and "which targets
     * the payoff acts on" cannot drift.
     *
     * Narrowed to permanents on the battlefield when the ability triggered, because "…, **those
     * creatures** …" is about permanents. The gate already reads zone-less filters as battlefield
     * permanents (CR 109.2, [PredicateEvaluator.matchesChosenTarget]); the narrowing still matters
     * for a filter that names another zone. Capturing a spell would be worse than useless — a
     * permanent spell keeps its entity id as it resolves (`StackResolver.resolvePermanentSpell`)
     * and `GrantKeywordExecutor` accepts a stack target, so the payoff would land on the permanent
     * the spell became.
     */
    fun capturedCastTargets(
        trigger: EventPattern,
        event: SpellCastEvent,
        state: GameState,
        sourceId: EntityId,
        controllerId: EntityId
    ): List<EntityId>? {
        if (trigger !is EventPattern.SpellCastEvent) return null
        val filters = trigger.requires.filterIsInstance<SpellCastPredicate.TargetsMatching>()
        if (filters.isEmpty()) return null
        val battlefield = state.getBattlefield().toSet()
        return filters
            .map { matchingCastTargets(it.filter, event, state, sourceId, controllerId).toSet() }
            .reduce { a, b -> a intersect b }
            .filter { it in battlefield }
            .takeIf { it.isNotEmpty() }
    }

    /**
     * "targets only a single …" ([SpellCastPredicate.TargetsMatching.only]): every chosen target is
     * the same object. Reads the raw list, like [SpellCastPredicate.TargetsOnlySource], because
     * [castTargetEntities] drops player and card targets — and a spell aimed at a creature *and* a
     * player targets more than a single creature.
     */
    private fun targetsSingleObject(event: SpellCastEvent, state: GameState): Boolean {
        val chosen = state.getEntity(event.spellEntityId)
            ?.get<TargetsComponent>()
            ?.targets
            .orEmpty()
        val objects = castTargetEntities(event, state)
        return chosen.isNotEmpty() && objects.size == chosen.size && objects.distinct().size == 1
    }

    /** Permanent/spell entity ids chosen as targets by the just-cast spell. */
    private fun castTargetEntities(
        event: SpellCastEvent,
        state: GameState
    ): List<com.wingedsheep.sdk.model.EntityId> {
        val targets = state.getEntity(event.spellEntityId)
            ?.get<TargetsComponent>()
            ?.targets ?: return emptyList()
        return targets.mapNotNull { t ->
            when (t) {
                is com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent -> t.entityId
                is com.wingedsheep.engine.state.components.stack.ChosenTarget.Spell -> t.spellEntityId
                else -> null
            }
        }
    }

    /**
     * The **first** of the two checks a triggered ability's condition can get: drop every trigger
     * whose condition is false at the moment the trigger event occurs, so the ability never goes on
     * the stack (CR 603.2 for a restriction, CR 603.4's first half for an intervening-"if").
     *
     * Both kinds are filtered here, which is what
     * [com.wingedsheep.sdk.scripting.TriggeredAbility.triggerCondition] derives. They part company
     * afterwards: only the intervening-"if" travels onto the stack object and gets CR 603.4's
     * second check in
     * [com.wingedsheep.engine.mechanics.stack.StackResolver]; a `triggerRestriction` is spent here.
     */
    fun filterByTriggerCondition(
        state: GameState,
        triggers: List<PendingTrigger>
    ): List<PendingTrigger> {
        return triggers.filter { trigger ->
            val condition = trigger.ability.triggerCondition ?: return@filter true
            val context = EffectContext(
                sourceId = trigger.sourceId,
                controllerId = trigger.controllerId,
                triggeringEntityId = trigger.triggerContext.triggeringEntityId,
                triggeringPlayerId = trigger.triggerContext.triggeringPlayerId,
                triggerContext = trigger.triggerContext,
                // The ability itself, so an off-battlefield ability's intervening "if" reads its
                // source where it functions — "if Darigaaz is exiled with an egg counter on it"
                // counts the counters it has in exile, not its battlefield-exit snapshot.
                resolvingTriggeredAbility = trigger.rulesText,
                // A source the event itself removed answers as it last existed, as on resolution.
                lastKnownSourceSnapshot = trigger.lastKnownSourceSnapshot,
                // Per-kind last-known counters, so an intervening "if" can name the counter it
                // cares about ("if it had a revival counter on it" — Nine-Lives Familiar) instead
                // of settling for the +1/+1-only or sum-of-all-kinds scalars above.
                // A batch trigger's captured members, under the same pipeline collection name the
                // resolving ability sees (StackResolver seeds it from the stack component). Without
                // this, a batch-scoped condition — "if one or more of them entered from exile",
                // "if none of them were cast" — reads an empty capture as an intervening-"if" and
                // can only be used as a resolution-time gate. That distinction is load-bearing for
                // a `oncePerTurn` ability: CR 603.4 says an ability whose intervening-"if" is false
                // never triggers, so it must not consume the turn's single firing.
                pipeline = trigger.triggerContext.capturedEntityIds
                    ?.takeIf { it.isNotEmpty() }
                    ?.let {
                        PipelineState(
                            storedCollections = mapOf(PipelineState.TRIGGER_CAPTURED_COLLECTION to it)
                        )
                    }
                    ?: PipelineState.EMPTY
            )
            conditionEvaluator.evaluate(state, condition, context)
        }
    }

    /**
     * Sort triggers by APNAP order.
     * Active player's triggers go on the stack first (resolve last),
     * then non-active players in turn order.
     */
    fun sortByApnapOrder(
        state: GameState,
        triggers: List<PendingTrigger>
    ): List<PendingTrigger> {
        val activePlayerId = state.activePlayerId ?: return triggers

        // Group by controller
        val byController = triggers.groupBy { it.controllerId }

        // Get player order starting from active player
        val playerOrder = state.turnOrder.let { players ->
            val activeIndex = players.indexOf(activePlayerId)
            if (activeIndex == -1) players
            else players.drop(activeIndex) + players.take(activeIndex)
        }

        // Build result in APNAP order
        // Active player's triggers first (they go on stack first = resolve last)
        return playerOrder.flatMap { playerId ->
            byController[playerId] ?: emptyList()
        }
    }

    /**
     * Evaluate a [StatePredicate] in the zone-change trigger gating path, with last-known
     * info taken from the event so the dying / leaving entity can still be evaluated after
     * it has left the battlefield. Falls back to [matchesStatePredicateForTrigger] for
     * predicates that don't need event-side LKI.
     */
    private fun matchesStatePredicateForZoneChangeTrigger(
        predicate: com.wingedsheep.sdk.scripting.predicates.StatePredicate,
        state: GameState,
        event: ZoneChangeEvent,
        /** The permanent whose triggered ability is being gated — the "source" of `createdBySource()`. */
        sourceId: EntityId
    ): Boolean = when (predicate) {
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSource -> event.entityId == sourceId
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttachedToBySource -> {
            // A departing host has already lost its live links by the time triggers are checked.
            val attachments = if (event.isBattlefieldDeparture) event.lastKnown?.attachmentIds
                else state.getEntity(event.entityId)?.get<AttachmentsComponent>()?.attachedIds
            sourceId in attachments.orEmpty()
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.SharesNameWithSpellCastThisTurn -> {
            if (event.isBattlefieldDeparture)
                com.wingedsheep.engine.handlers.predicates.sharesNameWithSpellCastThisTurn(state, event.lastKnown?.name)
            else matchesStatePredicateForTrigger(predicate, state, event.entityId)
        }

        // "the token" — this source's own token, not any token (Dance of Many, Tetravus). A token is
        // swept out of existence before this gate runs (CR 704.5d), so the creator stamp is read
        // from the event's last-known info, with a live read for a permanent that is still around
        // (a nontoken permanent minted by an effect, or a non-battlefield zone change).
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource -> {
            val stamped = event.lastKnown?.createdBy
                ?: state.getEntity(event.entityId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CreatedByComponent>()
                    ?.creatorId
            stamped == sourceId
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasGreatestPower -> {
            // For permanents leaving the battlefield we need the dying entity's power +
            // controller from the event's last-known info (the entity is no longer on the
            // battlefield by the time the trigger gates). For ETB triggers (to=BATTLEFIELD)
            // the entity is live and the projected path applies.
            val leavingBattlefield = event.isBattlefieldDeparture
            if (leavingBattlefield) {
                val dyingPower = event.lastKnown?.power
                val dyingController = event.lastKnown?.controllerId ?: event.ownerId
                if (dyingPower == null) false
                else {
                    val projected = state.projectedState
                    val maxSurvivorPower = state.getBattlefield()
                        .filter { id ->
                            projected.getController(id) == dyingController && projected.isCreature(id)
                        }
                        .maxOfOrNull { projected.getPower(it) ?: Int.MIN_VALUE }
                    // Singleton case (no survivors under same controller): the dying
                    // creature is trivially its own maximum and qualifies.
                    maxSurvivorPower == null || dyingPower >= maxSurvivorPower
                }
            } else {
                matchesStatePredicateForTrigger(predicate, state, event.entityId)
            }
        }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasCounter -> {
            // The dying / leaving entity is no longer on the battlefield, so its live counters are
            // gone; gate against the counters captured on the event (LKI). For non-leave triggers
            // (e.g. ETB, to=BATTLEFIELD) the entity is live, so read its current counters.
            if (event.isBattlefieldDeparture) {
                (event.lastKnown?.counters?.get(predicate.counterType) ?: 0) >= predicate.minCount
            } else {
                val counters = state.getEntity(event.entityId)?.get<CountersComponent>()
                (counters?.getCount(predicate.counterType) ?: 0) >= predicate.minCount
            }
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasAnyCounter -> {
            if (event.isBattlefieldDeparture) {
                (event.lastKnown?.totalCounters ?: 0) > 0
            } else {
                val counters = state.getEntity(event.entityId)?.get<CountersComponent>()
                counters?.counters?.values?.any { it > 0 } ?: false
            }
        }
        // "Modified" (a counter, an Equipment, or an Aura its controller controls — CR 700.9) on
        // a permanent that has left the battlefield reads last-known info: the live counters and
        // attachment links are gone by trigger-gating time, so ZoneTransitionService freezes the
        // answer as `wasModified` before exit cleanup. For non-leave triggers (ETB) the entity is live.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsModified -> {
            if (event.isBattlefieldDeparture) {
                event.lastKnown?.wasModified == true
            } else {
                isModified(state, event.entityId) { state.projectedState.getController(it) }
            }
        }
        // Face down (CR 708) on a permanent that has left the battlefield reads last-known
        // information: a card put into a graveyard is turned face up (CR 708.4) and the
        // battlefield entity is gone by gating time, so the live `FaceDownComponent` the
        // projected path would read no longer exists. "Whenever a face-down creature you control
        // dies" (Yarus, Roar of the Old Gods) is only answerable from the snapshot (CR 608.2h).
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsFaceDown -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasFaceDown == true
            else matchesStatePredicateForTrigger(predicate, state, event.entityId)
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsFaceUp -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasFaceDown == false
            else matchesStatePredicateForTrigger(predicate, state, event.entityId)
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEquipped -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasEquipped == true
            else hasAttachmentOfKind(state, event.entityId, equipment = true)
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEnchanted -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasEnchanted == true
            else hasAttachmentOfKind(state, event.entityId, equipment = false)
        }
        // "Whenever an *attacking* creature is put into your graveyard from the battlefield"
        // (Kithkin Mourncaller) is only answerable from the snapshot: the permanent is removed
        // from combat as it leaves (CR 506.4), so its `AttackingComponent` is gone by gating time.
        // `PredicateEvaluator` already falls back to `wasAttacking` for the resolution-time reading
        // (Garna, Bloodfist of Keld); without this arm the trigger path would fail open and fire
        // for every matching creature that dies, attacking or not.
        // Any other zone change — an arrival in particular — reads the live combat state: a
        // permanent put onto the battlefield "tapped and attacking" carries its
        // `AttackingComponent` from the moment it enters (CR 508.4), so "whenever a creature you
        // control enters attacking" (Arni Metalbrow) gates exactly instead of failing open for
        // every creature that enters.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttacking -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasAttacking == true
            else state.getEntity(event.entityId)
                ?.has<com.wingedsheep.engine.state.components.combat.AttackingComponent>() == true
        }
        // The blocking half of IsAttacking, and the source-relative pairings over it: "whenever a
        // creature blocking this creature dies" (Baneclaw Marauder). Damage that kills a blocker
        // tears down its BlockingComponent before triggers gate, so a departure reads the snapshot's
        // frozen pairing (CR 603.10) — a blocker's pairings are exactly the attackers it blocked, an
        // attacker's exactly its blockers. Without these arms the gate failed open and fired for
        // every matching creature that died. Any other zone change reads live combat state.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackingOrBlockingAlone ->
            if (event.isBattlefieldDeparture) event.lastKnown?.wasAttackingOrBlockingAlone == true
            else com.wingedsheep.engine.state.components.stack.attackingOrBlockingAlone(state, event.entityId)
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlocking -> {
            if (event.isBattlefieldDeparture) event.lastKnown?.wasBlocking == true
            else state.getEntity(event.entityId)
                ?.has<com.wingedsheep.engine.state.components.combat.BlockingComponent>() == true
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockingSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockedBySource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsCombatPairedWithSource ->
            combatPairedWithSourceForZoneChange(predicate, state, event, sourceId)
        // "Whenever a permanent you control enters tapped" (Amulet of Vigor): an arrival is matched
        // by how it *entered*, not by its tap state at detection — one that enters untapped and is
        // tapped in the same resolution didn't enter tapped, and one that entered tapped and was
        // untapped since did. A departure ("whenever a tapped creature dies") reads the snapshot
        // frozen as it left; any other move reads the live state (nothing off the battlefield is
        // tapped). Without these arms the gate failed open and every entrant matched.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTapped,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsUntapped -> {
            val tapped = if (event.isBattlefieldDeparture) {
                event.lastKnown?.wasTapped == true
            } else {
                val container = state.getEntity(event.entityId)
                when {
                    container == null -> false
                    event.toZone == Zone.BATTLEFIELD ->
                        com.wingedsheep.engine.core.enteredBattlefieldTapped(container)
                    else -> container.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>()
                }
            }
            if (predicate == com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTapped) tapped else !tapped
        }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.Or ->
            predicate.predicates.any { matchesStatePredicateForZoneChangeTrigger(it, state, event, sourceId) }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.And ->
            predicate.predicates.all { matchesStatePredicateForZoneChangeTrigger(it, state, event, sourceId) }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.Not ->
            !matchesStatePredicateForZoneChangeTrigger(predicate.predicate, state, event, sourceId)
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsGoaded ->
            if (event.isBattlefieldDeparture) event.lastKnown?.wasGoaded == true
            else matchesStatePredicateForTrigger(predicate, state, event.entityId)
        else -> matchesStatePredicateForTrigger(predicate, state, event.entityId)
    }

    /**
     * [StatePredicate.IsBlockingSource] / `IsBlockedBySource` / `IsCombatPairedWithSource` for a
     * zone-change trigger: whether the moving entity blocked, was blocked by, or was paired in
     * combat with [sourceId] (CR 509). A battlefield departure answers from the frozen pairing on
     * its snapshot — or, when the source left first in the same batch, on the source's; anything
     * else reads the live blocking components.
     */
    private fun combatPairedWithSourceForZoneChange(
        predicate: com.wingedsheep.sdk.scripting.predicates.StatePredicate,
        state: GameState,
        event: ZoneChangeEvent,
        sourceId: EntityId
    ): Boolean {
        val blocking: Boolean
        val attacking: Boolean
        val paired: Boolean
        if (event.isBattlefieldDeparture) {
            val lki = event.lastKnown ?: return false
            // Simultaneous deaths move one at a time: a source that left first was already
            // stripped out of this creature's combat components, so its own frozen pairing is the
            // other half of the answer (the look-back of CR 603.10a — they died blocking each other).
            val sourceLki = state.getEntity(sourceId)
                ?.takeIf { sourceId !in state.getBattlefield() }
                ?.get<com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent>()
                ?.snapshot
                ?.takeIf { event.entityId in it.blockingOrBlockedByIds }
            if (sourceId in lki.blockingOrBlockedByIds) {
                blocking = lki.wasBlocking
                attacking = lki.wasAttacking
                paired = true
            } else if (sourceLki != null) {
                blocking = sourceLki.wasAttacking
                attacking = sourceLki.wasBlocking
                paired = true
            } else return false
        } else {
            val entity = state.getEntity(event.entityId) ?: return false
            val blocked = entity.get<com.wingedsheep.engine.state.components.combat.BlockingComponent>()
                ?.blockedAttackerIds.orEmpty()
            val blockers = entity.get<com.wingedsheep.engine.state.components.combat.BlockedComponent>()
                ?.blockerIds.orEmpty()
            blocking = sourceId in blocked
            attacking = sourceId in blockers
            paired = blocking || attacking
        }
        return paired && when (predicate) {
            com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockingSource -> blocking
            com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockedBySource -> attacking
            else -> true
        }
    }

    private fun matchesStatePredicateForTrigger(
        predicate: com.wingedsheep.sdk.scripting.predicates.StatePredicate,
        state: GameState,
        entityId: EntityId
    ): Boolean = when (predicate) {
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.SharesNameWithSpellCastThisTurn ->
            com.wingedsheep.engine.handlers.predicates.sharesNameWithSpellCastThisTurn(
                state, state.getEntity(entityId)?.let {
                    com.wingedsheep.engine.mechanics.ObjectNames.of(it, state.projectedState.getName(entityId))
                }
            )

        com.wingedsheep.sdk.scripting.predicates.StatePredicate.StartedTurnUntapped ->
            com.wingedsheep.engine.core.ControlHistory.startedTurnUntapped(state, entityId)

        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.ControlledContinuouslySince ->
            com.wingedsheep.engine.core.ControlHistory.controlledSince(state, state.projectedState, entityId, predicate.since)

        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsFaceDown -> {
            val entity = state.getEntity(entityId) ?: return false
            entity.has<FaceDownComponent>()
        }
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasManaAbility,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasActivatedAbilities ->
            predicateEvaluator.matchesStatePredicate(state, entityId, predicate, projected = state.projectedState)
        // The commander designation stays on the card across zone changes (CR 903.3), so a live
        // read is right even after the permanent has left the battlefield.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsCommander ->
            state.getEntity(entityId)
                ?.has<com.wingedsheep.engine.state.components.identity.CommanderComponent>() == true
        // Transformed permanent (CR 701.27g) — the same live read as PredicateEvaluator: back face
        // up and on the battlefield (a projection entry; a back-face-up spell has none).
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTransformed ->
            state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.identity.DoubleFacedComponent>()?.isBack == true &&
                state.projectedState.getProjectedValues(entityId) != null
        // Relative to a referenced entity a trigger filter has no context to resolve; no trigger
        // uses it, so fail closed rather than matching every creature.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockPairedWithEntity -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockPairedWithMatchingThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockingEntity -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsPairedWith -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.InStoredCollection -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEntity -> false
        // Suspected (CR 701.60a) reads off the floating-effect list, which is available here, so a
        // "whenever a suspected creature …" trigger filter gates exactly instead of failing open.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsGoaded ->
            predicateEvaluator.cardRegistry?.let {
                com.wingedsheep.engine.mechanics.combat.GoadRules(state, it, predicateEvaluator).isGoaded(entityId)
            } == true
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSuspected ->
            com.wingedsheep.engine.handlers.predicates.isSuspected(state, entityId)
        // Solved (CR 719.3b) — a plain component marker, evaluable here, so the "Solved —" trigger
        // gate (CR 702.169c) and any "whenever a solved Case …" filter gate exactly rather than
        // failing open. Failing open would let a Case's solved trigger fire while it is unsolved.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSolved ->
            state.getEntity(entityId)
                ?.has<com.wingedsheep.engine.state.components.battlefield.SolvedComponent>() == true
        // Renowned (CR 702.112b) — plain per-entity state, evaluable here, so a "renowned"
        // filter on a trigger's event pattern is answered exactly.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsRenowned ->
            state.getEntity(entityId)
                ?.has<com.wingedsheep.engine.state.components.battlefield.RenownedComponent>() == true
        // Monstrous (CR 701.37b) — plain per-entity state, evaluable here like renowned.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsMonstrous ->
            state.getEntity(entityId)
                ?.has<com.wingedsheep.engine.state.components.battlefield.MonstrousComponent>() == true
        // Embalmed (CR 702.128b) — token provenance, plain per-entity state.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEmbalmed ->
            state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.identity.EmbalmedComponent>() == true
        // Soulbond pairing (CR 702.95b) — plain per-entity state, evaluable here, so a
        // "whenever a paired creature …" trigger filter gates correctly instead of failing open.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsPaired ->
            com.wingedsheep.engine.mechanics.SoulbondPairing.isPaired(state, entityId)
        // Counter history is plain per-entity state, evaluable here, so a "whenever a creature you
        // put a +1/+1 counter on this turn …" trigger filter gates exactly instead of failing open.
        // The zone-change path above falls through to here rather than reading the event's LKI, so a
        // permanent already gone from the battlefield answers from whatever marker its entity still
        // carries, and fails closed if it carries none — the same conservative direction the counter
        // predicates take there. No card needs the LKI reading yet; add it to
        // matchesStatePredicateForZoneChangeTrigger when one does.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.ReceivedCounterThisTurn -> {
            val container = state.getEntity(entityId)
            container != null &&
                com.wingedsheep.engine.handlers.predicates.receivedCounterThisTurn(container, predicate)
        }
        // Damage history is likewise plain per-entity state, evaluable here, so a "whenever a creature
        // that dealt damage this turn …" trigger filter gates exactly instead of failing open. Like the
        // counter predicates, an entity already gone from the battlefield answers from whatever marker
        // it still carries and fails closed if it carries none.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasDealtDamage -> {
            val container = state.getEntity(entityId)
            container != null &&
                com.wingedsheep.engine.handlers.predicates.hasDealtDamage(
                    container, state.turnNumber, predicate
                )
        }
        // Tap history — the same per-entity read, so a trigger filter naming "the first time it has
        // become tapped this turn" gates exactly here too. Note this is the *state* half of Captain
        // America's clause; the tap *event* half is `TapEvent.firstTimeEachTurn`, matched above.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.BecameTappedOnlyOnceThisTurn -> {
            val container = state.getEntity(entityId)
            container != null &&
                com.wingedsheep.engine.handlers.predicates.becameTappedOnlyOnceThisTurn(
                    container, state.turnNumber
                )
        }
        // Graveyard-zone-only predicates; trigger gating never sees a stamped entity here.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.PutIntoGraveyardThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.PutIntoGraveyardFromLibraryThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.MilledThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.DiscardedThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.PutIntoGraveyardThisCombat -> false
        // Hand-zone-only predicate; trigger gating reads battlefield entities.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.DrawnThisTurn -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn -> false
        // No controller context here to resolve the protector predicate's "you"/"that player"; fail
        // closed rather than matching every battle.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsProtectedBy -> false
        // No granter context in trigger gating — granter-relative exclusion is resolution-time only.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsGrantingPermanent -> false
        // The trigger is still being matched, so it has no triggering entity yet.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTriggeringEntity -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.Or ->
            predicate.predicates.any { matchesStatePredicateForTrigger(it, state, entityId) }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.And ->
            predicate.predicates.all { matchesStatePredicateForTrigger(it, state, entityId) }
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.Not ->
            !matchesStatePredicateForTrigger(predicate.predicate, state, entityId)
        // This relational predicate is a targeting/gathering constraint. Trigger matching has no
        // ability-controller context with which to evaluate an arbitrary candidate filter.
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasLeastManaValueAmong -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingDefenderOf -> false
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingPlayer -> false
        // Trigger-matching predicates beyond IsFaceDown are not currently used as
        // *trigger-gating* filters (those evaluate the triggering entity, not the source
        // state). Returning true preserves the prior "don't gate" behavior, but listing
        // every variant forces a compile-time choice when a new predicate is added.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsOnBattlefield,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.InZone,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasLockedDoor,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTapped,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsUntapped,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsPrepared,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttacking,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingAlone,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackingOrBlockingAlone,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingAnOpponentOrTheirPlaneswalkers,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingAnOpponent,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingABattle,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingYouOrYourPlaneswalkers,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttackingEnchantedPlayer,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlocking,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlocked,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsUnblocked,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.InSameBandAsSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockingSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockedBySource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsCombatPairedWithSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlockingIterationEntity,
        // CreatedBySource stays in the fail-open bucket only for the paths that reach here without a
        // source: the zone-change gate — the one path any card uses it from — intercepts it above
        // and answers exactly.
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.EnteredThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.EnteredSinceYourLastTurnEnded,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.ActivatedThisTurn,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasDealtDamageThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.DealtCombatDamageToSourceControllerThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.ControllerDealtCombatDamageBySourceThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasDealtDamageBySourceThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.DealtDamageToSourceThisTurn,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasDealtDamageThisTurnBy,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.DealtDamageToSourceControllerThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedYouThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedABattleThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.CouldNotHaveAttackedThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.FoughtThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.TurnedFaceUpThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.SurveilledThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedLastTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedThisCombat,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockedThisCombat,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockedOrWasBlockedSinceLastUpkeep,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockedThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsFaceUp,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasMorphAbility, com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasDoctorsCompanion,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasDisguiseAbility,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsRingBearer,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasGreatestPower,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasLeastPowerAmongAllCreatures,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasGreatestManaValueAmongAllCreatures,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasLeastPower,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEquipped,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEnchanted,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsModified,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSaddled,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.CrewedOrSaddledSourceThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.CrewedOrSaddledBySourceThisTurn,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsWarpExiled,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsForetold,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSuspended,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.NotTargetedByAbilityFromSameNamedSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttachedToBySource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttachedToSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.ExiledWithSource,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.ExiledByYou,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasCastForWarp,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasCast,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasSingleTarget,
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttachedToCardType -> true
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttachedTo -> true
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasAttached -> true
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.ControllerMeets -> true
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEnchantedByAura -> true
        // Counter predicates require last-known-info to evaluate a creature that has already left
        // the battlefield; the zone-change path ([matchesStatePredicateForZoneChangeTrigger])
        // handles them against the event's captured counters. This entity-only fallback has no LKI,
        // so it fails closed rather than fail-open (which would create tokens for counter-less deaths).
        is com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasCounter,
        com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasAnyCounter -> false
    }

    /**
     * Does [event] satisfy every axis of a [EventPattern.CountersPlacedEvent] pattern *other than*
     * its multiplicity — the counter type, the "first counters this turn" window, the placer, the
     * recipient filter, and the ability's [TriggerBinding]?
     *
     * The single narrowing rule for both multiplicities. The per-permanent path calls it once for
     * the one event it is considering; the batched path
     * (`TriggerDetector.detectCountersPlacedBatchTriggers`) calls it per event to narrow a batch to
     * its matching placements. Sharing it is what keeps a batch trigger and its per-permanent twin
     * from disagreeing about what "+1/+1" means or which placements count — the same shape
     * `DamageTriggerDetector.detectDamageObserverBatchTriggers` gets from
     * [matchesDealsDamageTrigger]. [sourceId] and [controllerId] are the observing ability's, so
     * SELF/OTHER and "you put" resolve relative to the observer either way.
     */
    fun matchesCountersPlacedAxes(
        trigger: EventPattern.CountersPlacedEvent,
        event: CountersAddedEvent,
        binding: TriggerBinding,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): Boolean {
        // A placement of nothing is not a placement, so it can't fire a "one or more counters"
        // payoff — the mirror of the CountersRemovedEvent guard. Reachable: a replacement effect
        // (Solemnity-style modifiers via ReplacementEffectUtils.applyCounterPlacementModifiers) can
        // reduce a placement to 0 and the executors still emit the event.
        if (event.amount <= 0) return false
        // SELF binding: only counters landing on this permanent ("counters on Aragorn"
        // / "whenever you put counters on ~"). OTHER restricts to any *other* permanent.
        if (binding == TriggerBinding.SELF && event.entityId != sourceId) return false
        if (binding == TriggerBinding.OTHER && event.entityId == sourceId) return false
        // A null counterType is the wildcard "counters of any type".
        if (trigger.counterType != null && trigger.counterType != event.counterType) return false
        // "First time counters this turn" intervening-if. The window is scoped like the trigger:
        // any kind for "counters" (Stalwart Successor), that kind for "+1/+1 counters" (Botanical
        // Brawler) — an earlier counter of another kind doesn't close it.
        if (trigger.firstTimeEachTurn) {
            val first = if (trigger.counterType != null) event.firstOfTypeThisTurn else event.firstThisTurn
            if (!first) return false
        }
        // Ordinal "when the Nth counter is put on": this placement must take the count from below
        // N to N or more. Read the count the event recorded; the live one is only exact when this
        // was the resolution's sole placement on the recipient.
        trigger.nth?.let { nth ->
            val countAfter = event.totalCount
                ?: state.getEntity(event.entityId)?.get<CountersComponent>()?.getCount(event.counterType)
                ?: return false
            val countBefore = countAfter - event.amount
            if (!(countBefore < nth && nth <= countAfter)) return false
        }
        // Placer restriction (CR 122.6 / 122.6a): "Whenever YOU put counters ...". A placement the
        // engine didn't attribute to a placer (null) never satisfies a non-null selector.
        trigger.placedBy?.let { placer ->
            val placedBy = event.placedBy ?: return false
            if (placer == Player.ControllerOfTriggeringEntity) {
                if (state.projectedState.getController(event.entityId) != placedBy) return false
            } else if (!matchesPlayer(state, placer, placedBy, controllerId)) return false
        }
        val recipientIsPlayer = state.getEntity(event.entityId)?.has<LifeTotalComponent>() == true
        // "Whenever YOU get one or more {E}": only a player recipient, and only the named one.
        trigger.recipient?.let { recipient ->
            return recipientIsPlayer && matchesPlayer(state, recipient, event.entityId, controllerId)
        }
        // A player recipient (poison from toxic, a proliferated player) satisfies only the "on a
        // permanent or player" template, and [filter] — the permanent half — doesn't apply to it.
        // Without the flag a player is never a recipient, even for an unfiltered pattern.
        if (recipientIsPlayer) {
            return trigger.includePlayers
        }
        // Check filter: the permanent receiving counters must match. Battlefield recipients are read
        // through projected state, so a Hero by virtue of a type-changing effect counts.
        if (trigger.filter != GameObjectFilter.Any) {
            val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = controllerId,
                sourceId = sourceId
            )
            if (!predicateEvaluator.matches(
                    state, state.projectedState, event.entityId, trigger.filter, predicateContext
                )
            ) {
                return false
            }
        }
        return true
    }

    /**
     * How many counters of [counterType] [entityId] still has — the "did that removal take the
     * last one?" half of [EventPattern.CountersRemovedEvent.lastRemoved]. A missing entity counts as
     * zero: a permanent that has already left has none.
     */
    private fun remainingCounters(state: GameState, entityId: EntityId, counterType: CounterType): Int =
        state.getEntity(entityId)?.get<CountersComponent>()?.getCount(counterType) ?: 0

    /**
     * Live check for whether [entityId] has an Equipment (or, when [equipment] is false, an Aura)
     * attached — the last-known-info counterpart is the `wasEquipped`/`wasEnchanted` flag on the
     * [ZoneChangeEvent]'s snapshot. Used only for the non-leave (ETB) branch of an
     * `IsEquipped`/`IsEnchanted` zone-change gate.
     */
    private fun hasAttachmentOfKind(state: GameState, entityId: EntityId, equipment: Boolean): Boolean {
        val attachments = state.getEntity(entityId)?.get<AttachmentsComponent>() ?: return false
        return attachments.attachedIds.any { attachId ->
            val typeLine = state.getEntity(attachId)?.get<CardComponent>()?.typeLine
            if (equipment) typeLine?.isEquipment == true else typeLine?.isAura == true
        }
    }
}

/**
 * The leaves-the-battlefield atoms of [trigger] — a zone change from the battlefield, or such an
 * atom inside a disjunction. Empty for every other trigger.
 */
internal fun battlefieldExitAtoms(trigger: EventPattern): List<EventPattern.ZoneChangeEvent> = when (trigger) {
    is EventPattern.ZoneChangeEvent ->
        if (trigger.from == Zone.BATTLEFIELD) listOf(trigger) else emptyList()
    is EventPattern.AnyOf -> trigger.events.flatMap(::battlefieldExitAtoms)
    else -> emptyList()
}
