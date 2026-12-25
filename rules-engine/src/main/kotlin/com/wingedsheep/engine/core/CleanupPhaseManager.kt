package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.effects.copy.expireCopyLayers
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.inAffectedPlayersTurn
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.PhaseInLock
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent
import com.wingedsheep.engine.state.components.battlefield.SaddledComponent
import com.wingedsheep.engine.state.components.battlefield.AbilityResolutionCountThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.DamageDealtByPlayersThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamageDealtToCreaturesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamagedBySourcesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DealtCombatDamageToPlayersThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.WasDealtDamageThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.TargetedByControllerThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.ReceivedCountersThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.TriggeredAbilityEffectAppliedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.TriggeredAbilityFiredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.GraveyardPlayPermissionUsedComponent
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.state.components.battlefield.TokenReplacementOfferedThisTurnComponent
import com.wingedsheep.engine.state.components.combat.AttackersDeclaredThisTurnComponent
import com.wingedsheep.engine.state.components.combat.CanAttackDespiteDefenderThisTurnComponent
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.state.components.combat.MustAttackThisTurnComponent
import com.wingedsheep.engine.state.components.combat.MustAttackDefendersThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackedThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersLastTurnComponent
import com.wingedsheep.engine.state.components.combat.BlockedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.ExertedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamageUnpreventableThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtEndOfTurnComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtNextEndStepComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyAtYourNextTurnComponent
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.player.SkippingCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.PlayerCountersRemovedThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlusOneCountersPutOnYourCreaturesThisTurnComponent
import com.wingedsheep.engine.state.components.player.InAdditionalCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.InAdditionalBeginningPhaseComponent
import com.wingedsheep.engine.state.components.player.InsertedPhasesResumeComponent
import com.wingedsheep.engine.state.components.player.CombatPhaseEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.AnchoredAdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.MainPhasesEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.AdditionalEndStepsComponent
import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsAfterStepComponent
import com.wingedsheep.engine.state.components.player.UpkeepStepEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.InAdditionalEndStepComponent
import com.wingedsheep.engine.state.components.player.CantActivateLoyaltyAbilitiesComponent
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.engine.state.components.player.CantSearchLibrariesComponent
import com.wingedsheep.engine.state.components.player.CantPlayLandsComponent
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.engine.state.components.player.CantCastFromNonHandZonesComponent
import com.wingedsheep.engine.state.components.player.CantGainLifeComponent
import com.wingedsheep.engine.state.components.player.CantGetCountersComponent
import com.wingedsheep.engine.state.components.player.CantLoseLifeComponent
import com.wingedsheep.engine.state.components.player.DamageBonusComponent
import com.wingedsheep.engine.state.components.player.DamageReceivedFromArtifactsThisTurnComponent
import com.wingedsheep.engine.state.components.player.FlippedCoinsThisTurnComponent
import com.wingedsheep.engine.state.components.player.DamageReceivedThisTurnComponent
import com.wingedsheep.engine.state.components.player.RetainUnspentManaComponent
import com.wingedsheep.engine.state.components.player.FlashGrantsComponent
import com.wingedsheep.engine.state.components.player.PlayerCantPlayFromHandComponent
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.engine.state.components.player.CardsLeftGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsPutIntoHandFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureCardsPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent
import com.wingedsheep.engine.state.components.player.LifeGainedAmountThisTurnComponent
import com.wingedsheep.engine.state.components.player.InvestigatedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LifeGainedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LifeLostAmountThisTurnComponent
import com.wingedsheep.engine.state.components.player.LifeLostThisTurnComponent
import com.wingedsheep.engine.state.components.player.PutCounterOnCreatureThisTurnComponent
import com.wingedsheep.engine.state.components.player.CountersLockedThisTurnComponent
import com.wingedsheep.engine.state.components.player.CountersPutOnYourPermanentsThisTurnComponent
import com.wingedsheep.engine.state.components.player.CountersRemovedFromYourPermanentsThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsWithCountersPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardTypesReturnedToHandFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.ScriedOrSurveiledThisTurnComponent
import com.wingedsheep.engine.state.components.player.SurveiledThisTurnComponent
import com.wingedsheep.engine.state.components.player.CombatDamageReceivedThisTurnComponent
import com.wingedsheep.engine.state.components.player.DamageReceivedSourcesThisTurnComponent
import com.wingedsheep.engine.state.components.player.WasDealtCombatDamageThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.ArtifactsDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreaturesDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.NonTokenCreaturesDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentLeftBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsSacrificedThisTurnComponent
import com.wingedsheep.engine.state.components.player.RedNoncombatDamageDealtThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentEnteredFaceDownThisTurnComponent
import com.wingedsheep.engine.state.components.player.TurnedPermanentFaceUpThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlayerDescendedThisTurnComponent
import com.wingedsheep.engine.state.components.player.OpponentCreaturesExiledThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlayerEffectRemoval
import com.wingedsheep.engine.state.components.player.PlayerNoMaximumHandSizeComponent
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.state.components.player.PlayerHexproofComponent
import com.wingedsheep.engine.state.components.player.PlayerHexproofFromComponent
import com.wingedsheep.engine.state.components.player.PlayerShroudComponent
import com.wingedsheep.engine.state.components.player.SpellsCantBeCounteredComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.player.SkippedTurnPartsComponent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.DamagePersistsThroughCleanup
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.PreventManaPoolEmptying
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.battlefield.ExileEntryTurnComponent
import com.wingedsheep.engine.state.components.battlefield.MayCastFromGraveyardUsedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.MayCastFromLinkedExileUsedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.MayCastWithoutPayingCostUsedThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackedPlayersThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureLeftBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition

/**
 * Handles all end-of-turn cleanup: discard to hand size, damage removal,
 * expiration of temporary effects, and per-turn tracker resets.
 */
class CleanupPhaseManager(
    private val cardRegistry: CardRegistry,
    private val decisionHandler: DecisionHandler,
    private val conditionEvaluator: ConditionEvaluator
) {

    // Stateless evaluators (default projection) used to read SetMaximumHandSize abilities and
    // their ConditionalStaticAbility gates at cleanup time (delegated to [MaximumHandSize]).
    private val dynamicAmountEvaluator = conditionEvaluator.amounts

    /**
     * Perform cleanup step actions.
     * - Discard down to maximum hand size (7)
     * - Remove damage from creatures
     * - Remove "until end of turn" effects
     */
    fun performCleanupStep(state: GameState): ExecutionResult {
        val activePlayer = state.activePlayerId
            ?: return ExecutionResult.error(state, "No active player")

        var newState = state
        val events = mutableListOf<GameEvent>()

        // Check if player needs to discard
        val handKey = ZoneKey(activePlayer, Zone.HAND)
        val hand = newState.getZone(handKey)
        val maxHandSize = MaximumHandSize.effective(
            newState, activePlayer, cardRegistry, conditionEvaluator, dynamicAmountEvaluator
        )
        val cardsToDiscard = if (maxHandSize == null) 0 else hand.size - maxHandSize

        if (cardsToDiscard > 0) {
            // Player needs to discard - create a decision
            events.add(DiscardRequiredEvent(activePlayer, cardsToDiscard))

            // Create the card selection decision
            val decisionResult = decisionHandler.createCardSelectionDecision(
                state = newState,
                playerId = activePlayer,
                sourceId = null,
                sourceName = null,
                prompt = "Discard down to $maxHandSize cards (choose $cardsToDiscard to discard)",
                options = hand,
                minSelections = cardsToDiscard,
                maxSelections = cardsToDiscard,
                ordered = false,
                phase = DecisionPhase.STATE_BASED,
                answer = HandSizeDiscardContinuation(
                    playerId = activePlayer
                ),
            )

            // Push continuation to handle the response


            return ExecutionResult.propagatePause(
                decisionResult.state,
                events + decisionResult.events
            )
        }

        // CR 514.2 turn-based actions: remove marked damage and end the per-turn markers that
        // expire with the cleanup step. The hand-size discard (CR 514.1) above early-returns
        // *before* this point; its continuation re-runs the same actions via
        // [applyCleanupTurnBasedActions], so this block must stay side-effect-equivalent there.
        newState = applyCleanupTurnBasedActions(newState, cardRegistry)

        // No priority during cleanup (normally)
        newState = newState.copy(priorityPlayerId = null)

        return ExecutionResult.success(newState, events)
    }

    /**
     * Expire UntilYourNextTurn floating effects after the untap step of the
     * controller's next turn. The effect needs to be active during the untap
     * step (to prevent untapping), then removed afterward.
     *
     * Temporary copies tagged [RevertCopyAtYourNextTurnComponent] wear off on the same hook —
     * "until your next turn, this becomes a copy of …" (Absorbing Man, Taskmaster). Same revert
     * mechanism as the end-of-turn and next-end-step markers, keyed to the copy effect's
     * controller rather than to a step of any player's turn.
     */
    fun expireUntilYourNextTurnEffects(state: GameState, activePlayer: EntityId): GameState {
        // "Your next turn" is the next turn of the player's *team* in a shared team turn (CR
        // 805.4): both heads' "until your next turn" effects wear off on the team's untap. Outside
        // shared team turns this set is just [activePlayer].
        val activeTeam = state.sharedTurnTeam(activePlayer).toHashSet()
        // Event-based delayed triggers scoped "until your next turn" (Tamiyo, Field Researcher's
        // +1). Keyed to the delayed trigger's own controller, so an opponent's rider is untouched
        // by this player's untap step.
        val remainingDelayed = state.delayedTriggers.filter { delayed ->
            !(delayed.expiry is DelayedTriggerExpiry.UntilControllersNextTurn &&
                delayed.controllerId in activeTeam)
        }
        val remainingFloating = state.floatingEffects.filter { floatingEffect ->
            !(floatingEffect.duration is Duration.UntilYourNextTurn &&
                floatingEffect.controllerId in activeTeam) &&
                // "Until its owner's next turn": keyed to the affected object's owner.
                !(floatingEffect.duration is Duration.UntilAffectedOwnersNextTurn &&
                    floatingEffect.effect.affectedEntities.any { affected ->
                        state.getEntity(affected)?.get<CardComponent>()?.ownerId in activeTeam
                    })
        }
        val remainingGlobal = state.globalGrantedTriggeredAbilities.filter { grant ->
            !(grant.duration is Duration.UntilYourNextTurn &&
                grant.controllerId in activeTeam)
        }
        // Granted *activated* abilities with UntilYourNextTurn duration (Hydro-Man's temporary
        // "{T}: Add {U}"). The record carries no expiry-player, so key the expiry to the granted
        // entity's current controller — correct for the self-grant case (a permanent granting
        // itself an ability "until your next turn").
        val remainingGrantedActivated = state.grantedActivatedAbilities.filter { grant ->
            !(grant.duration is Duration.UntilYourNextTurn &&
                state.getEntity(grant.entityId)
                    ?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()
                    ?.playerId in activeTeam)
        }
        // Granted *static* abilities (Nahiri, the Unforgiving's "attacks a player each combat if
        // able") are keyed to the granting effect's controller, which may not control the grantee.
        val remainingGrantedStatic = state.grantedStaticAbilities.filter { grant ->
            !(grant.duration is Duration.UntilYourNextTurn && grant.controllerId in activeTeam)
        }
        // "Until your next turn, … spells you cast cost {N} less" (Ral, Leyline Prodigy's +1) and
        // "… your opponents' spells cost {2} more" (Elspeth Conquers Death) — keyed to the player
        // who installed it, not the player it taxes.
        val remainingCostReductions = state.spellCostModifiers.filter { reduction ->
            !(reduction.duration is Duration.UntilYourNextTurn && reduction.durationOwnerId in activeTeam)
        }
        // Granted replacement effects keyed to the granting player ("until your next turn, each
        // creature you control enters with an additional +1/+1 counter" — Arlinn, the Pack's Hope).
        val remainingGrantedReplacements = state.grantedReplacementEffects.filter { grant ->
            !(grant.duration is Duration.UntilYourNextTurn && grant.controllerId in activeTeam)
        }
        val floatingChanged = remainingFloating.size != state.floatingEffects.size
        val grantedReplacementsChanged = remainingGrantedReplacements.size != state.grantedReplacementEffects.size
        val costReductionsChanged = remainingCostReductions.size != state.spellCostModifiers.size
        val grantedStaticChanged = remainingGrantedStatic.size != state.grantedStaticAbilities.size
        val globalChanged = remainingGlobal.size != state.globalGrantedTriggeredAbilities.size
        val grantedActivatedChanged = remainingGrantedActivated.size != state.grantedActivatedAbilities.size
        val delayedChanged = remainingDelayed.size != state.delayedTriggers.size
        var result = if (floatingChanged || globalChanged || grantedActivatedChanged || delayedChanged ||
            grantedStaticChanged || costReductionsChanged || grantedReplacementsChanged
        ) {
            state.copy(
                floatingEffects = if (floatingChanged) remainingFloating else state.floatingEffects,
                globalGrantedTriggeredAbilities = if (globalChanged) remainingGlobal else state.globalGrantedTriggeredAbilities,
                grantedActivatedAbilities = if (grantedActivatedChanged) remainingGrantedActivated else state.grantedActivatedAbilities,
                grantedStaticAbilities = if (grantedStaticChanged) remainingGrantedStatic else state.grantedStaticAbilities,
                delayedTriggers = if (delayedChanged) remainingDelayed else state.delayedTriggers,
                spellCostModifiers = if (costReductionsChanged) remainingCostReductions else state.spellCostModifiers,
                grantedReplacementEffects = if (grantedReplacementsChanged) remainingGrantedReplacements else state.grantedReplacementEffects
            )
        } else {
            state
        }
        // Player-component "until your next turn" effects (The One Ring's protection) expire on
        // the same post-untap hook as floating UntilYourNextTurn effects.
        for (member in activeTeam) {
            val protection = result.getEntity(member)?.get<PlayerProtectionComponent>()
            if (protection != null && protection.grants.any { it.removeOn == PlayerEffectRemoval.UntilYourNextTurn }) {
                val lasting = protection.expire(PlayerEffectRemoval.UntilYourNextTurn)
                result = result.updateEntity(member) {
                    if (lasting == null) it.without<PlayerProtectionComponent>() else it.with(lasting)
                }
            }
            val cantGainLife = result.getEntity(member)?.get<CantGainLifeComponent>()
            if (cantGainLife?.removeOn == PlayerEffectRemoval.UntilYourNextTurn) {
                result = result.updateEntity(member) { it.without<CantGainLifeComponent>() }
            }
            val cantLoseLife = result.getEntity(member)?.get<CantLoseLifeComponent>()
            if (cantLoseLife?.removeOn == PlayerEffectRemoval.UntilYourNextTurn) {
                result = result.updateEntity(member) { it.without<CantLoseLifeComponent>() }
            }
        }
        // "You have no maximum hand size until your next turn" (Deep Space Scan) lapses on the same
        // post-untap hook, keyed off the effect's controller rather than the affected player.
        for (playerId in result.turnOrder) {
            val noMax = result.getEntity(playerId)?.get<PlayerNoMaximumHandSizeComponent>() ?: continue
            if (noMax.removeOn != PlayerEffectRemoval.UntilYourNextTurn) continue
            if ((noMax.expiresForPlayerId ?: playerId) in activeTeam) {
                result = result.updateEntity(playerId) { it.without<PlayerNoMaximumHandSizeComponent>() }
            }
        }
        // Memory Vessel's "they can't play cards from their hand until your next turn" expires on
        // the same post-untap hook. The window keys off the *activating* player (every affected
        // player's restriction lifts on that player's next turn), so scan every player and remove
        // the component when [activePlayer] matches its expiry player — the explicit
        // [PlayerCantPlayFromHandComponent.expiresForPlayerId] when set, else the component owner.
        for (playerId in result.turnOrder) {
            val cantPlay = result.getEntity(playerId)?.get<PlayerCantPlayFromHandComponent>() ?: continue
            if (cantPlay.removeOn != PlayerEffectRemoval.UntilYourNextTurn) continue
            val expiryPlayer = cantPlay.expiresForPlayerId ?: playerId
            if (expiryPlayer in activeTeam) {
                result = result.updateEntity(playerId) { it.without<PlayerCantPlayFromHandComponent>() }
            }
        }
        // Avatar's Wrath's "your opponents can't cast spells from anywhere other than their hands
        // until your next turn" expires on the same post-untap hook, keyed off the *casting*
        // player (every affected opponent's restriction lifts on the caster's next turn).
        for (playerId in result.turnOrder) {
            val restricted = result.getEntity(playerId)?.get<CantCastFromNonHandZonesComponent>() ?: continue
            if (restricted.removeOn != PlayerEffectRemoval.UntilYourNextTurn) continue
            val expiryPlayer = restricted.expiresForPlayerId ?: playerId
            if (expiryPlayer in activeTeam) {
                result = result.updateEntity(playerId) { it.without<CantCastFromNonHandZonesComponent>() }
            }
        }
        // Living Breakthrough's "your opponents can't cast spells … until your next turn" lapses on
        // the same post-untap hook, keyed off the ban's controller rather than the banned player.
        for (playerId in result.turnOrder) {
            val bans = result.getEntity(playerId)?.get<CantCastSpellsComponent>() ?: continue
            val remaining = bans.restrictions.filterNot {
                it.removeOn == PlayerEffectRemoval.UntilYourNextTurn && (it.controllerId ?: playerId) in activeTeam
            }
            if (remaining.size == bans.restrictions.size) continue
            result = result.updateEntity(playerId) {
                if (remaining.isEmpty()) it.without<CantCastSpellsComponent>() else it.with(CantCastSpellsComponent(remaining))
            }
        }
        // Teferi, Time Raveler's "until your next turn, you may cast sorcery spells as though they
        // had flash" lapses on the same post-untap hook, keyed off the granting player.
        for (playerId in result.turnOrder) {
            val flashGrants = result.getEntity(playerId)?.get<FlashGrantsComponent>() ?: continue
            val remaining = flashGrants.grants.filterNot {
                it.removeOn == PlayerEffectRemoval.UntilYourNextTurn && (it.expiresForPlayerId ?: playerId) in activeTeam
            }
            if (remaining.size == flashGrants.grants.size) continue
            result = result.updateEntity(playerId) {
                if (remaining.isEmpty()) it.without<FlashGrantsComponent>() else it.with(FlashGrantsComponent(remaining))
            }
        }
        // "Until your next turn, this becomes a copy of …" (Absorbing Man, Taskmaster): restore the
        // pre-copy CardComponent snapshot for every permanent whose copy was keyed to this player's
        // next turn, and drop both the marker and the copy tag. Reverting here — after untap, before
        // the upkeep and main-phase triggers — is what lets a permanent whose copy trigger is its
        // own printed ability re-copy every turn: while the copy is up that ability is gone, and it
        // is back in time to trigger again.
        for ((entityId, container) in result.entities) {
            val marker = container.get<RevertCopyAtYourNextTurnComponent>() ?: continue
            if (marker.playerId !in activeTeam && container.get<com.wingedsheep.engine.state.components.identity.CopyHistoryComponent>()
                    ?.layers?.none { it.duration == Duration.UntilYourNextTurn && it.controllerId in activeTeam } != false) continue
            result = result.updateEntity(entityId) { c ->
                c.expireCopyLayers(cardRegistry) { it.duration == Duration.UntilYourNextTurn && it.controllerId in activeTeam }
                    .let { updated ->
                        val next = updated.get<com.wingedsheep.engine.state.components.identity.CopyHistoryComponent>()
                            ?.layers?.lastOrNull { it.duration == Duration.UntilYourNextTurn }
                        if (next?.controllerId == null) updated.without<RevertCopyAtYourNextTurnComponent>()
                        else updated.with(RevertCopyAtYourNextTurnComponent(next.controllerId))
                    }
            }
        }
        // Card-scoped hand restrictions "until that player's next turn" (Firestorm Phoenix's
        // revealed, can't-be-played card) lapse on the same hook, keyed to their expiry player.
        result = com.wingedsheep.engine.mechanics.HandObjectRestrictions.expireAtTurnStart(result, activeTeam)
        return result
    }

    /**
     * Expire UntilYourNextUpkeep floating effects (and globally-granted triggered abilities) at the
     * beginning of the controller's next upkeep step. Mirrors [expireUntilYourNextTurnEffects] but is
     * keyed to the upkeep step rather than post-untap, and is invoked when the upkeep step begins
     * (TurnManager Step.UPKEEP). Used by e.g. Xenic Poltergeist ("Until your next upkeep, target
     * noncreature artifact becomes an artifact creature …") and Erhnam Djinn's granted forestwalk.
     *
     * Note: a card that *re-applies* the effect every upkeep (Erhnam Djinn) does so via its own
     * upkeep-triggered ability, which resolves after this expiry; the freshly granted effect then
     * carries the new turn's timestamp and survives this same-step expiry on the following turn.
     */
    /**
     * End the may-play windows keyed to the *beginning* of [step] — "until your next end step"
     * (MayPlayPermission.expiresAtStep, and its paired PlayWithoutPayingCostComponent waiver).
     * Invoked by TurnManager as each step is entered, before the step's triggers are detected, so
     * Rocco, Street Chef's old cards stop being playable as the end step begins and only the cards
     * its new trigger exiles are offered. The window uses the same floor plus active-player guard
     * as cleanup (a skipped step still ends at that turn's cleanup).
     */
    fun expireStepKeyedPermissions(state: GameState, step: Step): GameState {
        fun due(atStep: Step?, floor: Int?, player: EntityId): Boolean =
            atStep == step && floor != null && state.turnNumber >= floor && state.isActiveTurnFor(player)

        // A step-keyed waiver is only ever granted alongside a step-keyed permission.
        if (state.mayPlayPermissions.none { it.expiresAtStep == step }) return state
        var newState = state.copy(
            mayPlayPermissions = state.mayPlayPermissions.filterNot { permission ->
                !permission.permanent && due(
                    permission.expiresAtStep, permission.expiresAfterTurn,
                    permission.expiryControllerId ?: permission.controllerId
                )
            }
        )
        for ((entityId, container) in state.entities) {
            val waiver = container.get<PlayWithoutPayingCostComponent>() ?: continue
            if (!waiver.permanent &&
                due(waiver.expiresAtStep, waiver.expiresAfterTurn, waiver.expiryControllerId ?: waiver.controllerId)
            ) {
                newState = newState.updateEntity(entityId) { it.without<PlayWithoutPayingCostComponent>() }
            }
        }
        return newState
    }

    fun expireUntilYourNextUpkeepEffects(state: GameState, activePlayer: EntityId): GameState {
        // The team's upkeep is each head's upkeep in a shared team turn (CR 805.4).
        val activeTeam = state.sharedTurnTeam(activePlayer).toHashSet()
        val remainingFloating = state.floatingEffects.filter { floatingEffect ->
            !(floatingEffect.duration is Duration.UntilYourNextUpkeep &&
                floatingEffect.controllerId in activeTeam)
        }
        val remainingGlobal = state.globalGrantedTriggeredAbilities.filter { grant ->
            !(grant.duration is Duration.UntilYourNextUpkeep &&
                grant.controllerId in activeTeam)
        }
        val remainingReplacements = state.grantedReplacementEffects.filterNot { grant ->
            grant.duration is Duration.UntilYourNextUpkeep && grant.controllerId in activeTeam
        }
        val floatingChanged = remainingFloating.size != state.floatingEffects.size
        val globalChanged = remainingGlobal.size != state.globalGrantedTriggeredAbilities.size
        val replacementsChanged = remainingReplacements.size != state.grantedReplacementEffects.size
        return if (floatingChanged || globalChanged || replacementsChanged) {
            state.copy(
                grantedReplacementEffects = if (replacementsChanged) remainingReplacements else state.grantedReplacementEffects,
                floatingEffects = if (floatingChanged) remainingFloating else state.floatingEffects,
                globalGrantedTriggeredAbilities = if (globalChanged) remainingGlobal else state.globalGrantedTriggeredAbilities
            )
        } else {
            state
        }
    }

    /**
     * Expire everything keyed to "the next end step", invoked on entry to the end step (TurnManager
     * Step.END) — one step earlier than end-of-turn cleanup. Two things wear off here:
     *
     *  - floating effects with [Duration.UntilNextEndStep], and
     *  - temporary copies tagged [RevertCopyAtNextEndStepComponent] (Niko, Light of Hope's "Shards
     *    you control become copies of it until the next end step"), restored from their
     *    [CopyOfComponent.originalCardComponent] snapshot — the same revert mechanism cleanup uses
     *    for [RevertCopyAtEndOfTurnComponent], just fired at the start of the step.
     *
     * Not player-keyed: "the next end step" is the next one of any player's turn. Because this runs
     * on *entry* to the end step, an effect created later in that same end step is not present yet,
     * so it correctly survives to the following end step — matching the paired delayed
     * "at the beginning of the next end step" trigger.
     */
    fun performNextEndStepExpiry(state: GameState): GameState {
        var result = state

        val remainingFloating = result.floatingEffects.filter { it.duration !is Duration.UntilNextEndStep }
        if (remainingFloating.size != result.floatingEffects.size) {
            result = result.copy(floatingEffects = remainingFloating)
        }

        for ((entityId, container) in result.entities) {
            if (!container.has<RevertCopyAtNextEndStepComponent>()) continue
            result = result.updateEntity(entityId) { c ->
                c.expireCopyLayers(cardRegistry) { it.duration == Duration.UntilNextEndStep }
                    .without<RevertCopyAtNextEndStepComponent>()
            }
        }

        return result
    }

    /**
     * Expire goaded designations (CR 701.15a) for which [activePlayer] is a goader.
     * Runs alongside [expireUntilYourNextTurnEffects] so all "until your next turn"
     * semantics share the same hook (post-untap of the goader's next turn). Removes
     * [activePlayer] from each [GoadedComponent.goaderIds] set on the battlefield,
     * dropping the component entirely when the set empties, and emits a
     * [CreatureNoLongerGoadedEvent] per affected creature.
     */
    fun expireGoadedDesignationFor(
        state: GameState,
        activePlayer: EntityId
    ): Pair<GameState, List<GameEvent>> {
        var newState = state
        val events = mutableListOf<GameEvent>()
        // CR 701.15a "until the next turn of the controller" — in a shared team turn (CR 805.4)
        // that turn belongs to both heads, so a goad by either one lapses here.
        val activeTeam = newState.sharedTurnTeam(activePlayer).toHashSet()
        for (entityId in newState.getBattlefield()) {
            val goaded = newState.getEntity(entityId)?.get<GoadedComponent>() ?: continue
            val remaining = goaded.goaderIds - (activeTeam - goaded.permanentGoaders)
            if (remaining == goaded.goaderIds) continue
            newState = newState.updateEntity(entityId) { container ->
                if (remaining.isEmpty()) container.without<GoadedComponent>()
                else container.with(goaded.copy(goaderIds = remaining))
            }
            val creatureName = newState.getEntity(entityId)?.get<CardComponent>()?.name ?: "Creature"
            events += CreatureNoLongerGoadedEvent(
                creatureId = entityId,
                creatureName = creatureName,
                expiredGoaderId = activePlayer,
                stillGoadedByPlayerIds = remaining
            )
        }
        return newState to events
    }

    /**
     * Expire [Duration.EndOfYourNextUpkeep] floating effects as an upkeep step of [activePlayer]'s
     * turn ends (TurnManager, on leaving Step.UPKEEP). The floor (`expiresAfterTurn`, the turn
     * after creation) keeps the upkeep the effect was created in from counting; the active-team
     * guard keys it to the controller's own upkeep, as for [Duration.EndOfYourNextTurn].
     */
    fun expireEndOfYourNextUpkeepEffects(state: GameState, activePlayer: EntityId): GameState {
        // The team's upkeep is each head's upkeep in a shared team turn (CR 805.4).
        val activeTeam = state.sharedTurnTeam(activePlayer).toHashSet()
        val remaining = state.floatingEffects.filterNot { floatingEffect ->
            floatingEffect.duration is Duration.EndOfYourNextUpkeep &&
                floatingEffect.controllerId in activeTeam &&
                // No floor: assembled outside createFloatingEffect — fail closed and expire.
                (floatingEffect.expiresAfterTurn ?: 0) <= state.turnNumber
        }
        return if (remaining.size != state.floatingEffects.size) state.copy(floatingEffects = remaining) else state
    }

    /**
     * Expire UntilAfterAffectedControllersNextUntap floating effects after the untap step.
     * These expire when any of the affected entities are controlled by the active player,
     * meaning the affected creature's controller just had their untap step. A multi-step effect
     * (`count > 1`) counts that step off instead: it stays, one step shorter.
     */
    fun expireAffectedControllersNextUntapEffects(
        state: GameState,
        activePlayer: EntityId,
        skippedUntapStep: Set<EntityId> = emptySet(),
        beforeUntap: Boolean = false
    ): GameState {
        val projected = state.projectedState
        // Both heads untap on the team's turn (CR 805.4), so either head counts as "the
        // affected creature's controller just had their untap step" — unless that head skipped
        // it (CR 614.10a: the effect waits for the first untap step that isn't skipped).
        val activeTeam = state.sharedTurnTeam(activePlayer).toHashSet() - skippedUntapStep
        // An affected entity controlled by the active team: its controller just untapped.
        fun controllerJustUntapped(floatingEffect: ActiveFloatingEffect) =
            floatingEffect.effect.affectedEntities.any { entityId ->
                projected.getController(entityId) in activeTeam
            }
        var changed = false
        val remaining = state.floatingEffects.mapNotNull { floatingEffect ->
            when (val duration = floatingEffect.duration) {
                is Duration.UntilAfterAffectedControllersNextUntap ->
                    if (duration.beforeUntap != beforeUntap || !controllerJustUntapped(floatingEffect)) floatingEffect
                    else {
                        changed = true
                        if (duration.count == 1) null
                        else floatingEffect.copy(duration = duration.copy(count = duration.count - 1))
                    }
                else -> floatingEffect
            }
        }
        return if (changed) state.copy(floatingEffects = remaining) else state
    }

    /**
     * Remove WhileSourceTapped floating effects whose source is no longer tapped.
     * Called during untap step to prevent stale effects from accumulating.
     *
     * Also handles [Duration.WhileSourceTappedAndAffectedPowerAtMostSource] (Old Man of
     * the Sea); the power-comparison half is gated per-frame by [StateProjector], so
     * cleanup here only enforces the source-tapped half — same rule as [Duration.WhileSourceTapped].
     */
    fun cleanupWhileSourceTappedEffects(state: GameState): GameState {
        val remaining = state.floatingEffects.filter { floatingEffect ->
            when (floatingEffect.duration) {
                is Duration.WhileSourceTapped,
                is Duration.WhileSourceTappedAndAffectedPowerAtMostSource,
                is Duration.WhileYouControlSourceAndSourceTapped ->
                    GrantDurationGate.sourceTapped(state, floatingEffect)
                else -> true
            }
        }
        return if (remaining.size != state.floatingEffects.size) {
            state.copy(floatingEffects = remaining)
        } else {
            state
        }
    }

    /**
     * Empty every player's unspent mana as a step or phase ends (CR 500.5 / 703.4q — a turn-based
     * action that doesn't use the stack). This is the single mana-emptying primitive, called at
     * every step/phase transition ([com.wingedsheep.engine.core.TurnManager.advanceStep]) and again
     * as the cleanup step ends (end of turn). It applies the per-player mana-loss statics:
     *  - Upwelling ([PreventManaPoolEmptying]) — no one loses mana at all (whole action skipped).
     *  - [com.wingedsheep.sdk.scripting.ConvertEmptyingMana] (Ozai, the Phoenix King; Omnath, Locus
     *    of All) — the controller's would-be-lost mana becomes that colour instead (CR 614.1a).
     *  - The Last Agni Kai ([RetainUnspentManaComponent]) — the named colours are kept.
     * Firebending (END_OF_COMBAT) mana is preserved by [ManaPoolComponent.emptyAtBoundary] and
     * handled instead by `CombatManager.endCombat`, since it lasts until end of combat, not step end.
     * KEPT_UNTIL_END_OF_TURN mana (Brazen Collector) is preserved too, until [cleanupEndOfTurn]
     * downgrades it.
     */
    fun emptyManaPools(state: GameState, events: MutableList<GameEvent> = mutableListOf()): GameState {
        // Runs on every step/phase boundary; almost always every pool is already empty (no mana
        // floated), so skip the battlefield scans below in that common case.
        if (state.turnOrder.all { state.getEntity(it)?.get<ManaPoolComponent>()?.isEmpty != false }) return state
        if (isManaPoolEmptyingPrevented(state)) return state
        var newState = state
        val conversions = emptyingManaConversions(state, cardRegistry)
        for (playerId in state.turnOrder) {
            newState = newState.updateEntity(playerId) { container ->
                val manaPool = container.get<ManaPoolComponent>()
                if (manaPool != null && !manaPool.isEmpty) {
                    // Turn-scoped retention (The Last Agni Kai) unioned with the durable
                    // per-colour static (Electro, Assaulting Battery: "you don't lose unspent red
                    // mana as steps and phases end").
                    val retained = (container.get<RetainUnspentManaComponent>()?.colors ?: emptySet()) +
                        retainedColorsFromStatics(state, cardRegistry, playerId)
                    container.with(
                        manaPool.emptyAtBoundary(
                            convertTo = conversions[playerId],
                            retain = retained
                        )
                    )
                } else {
                    container
                }
            }
        }
        return applyManaLoss(state, newState, cardRegistry, dynamicAmountEvaluator.predicates, events)
    }

    /**
     * Check if any permanent on the battlefield has the PreventManaPoolEmptying static ability.
     * Used for cards like Upwelling: "Players don't lose unspent mana as steps and phases end."
     */
    private fun isManaPoolEmptyingPrevented(state: GameState): Boolean {
        val registry = cardRegistry
        for (entityId in state.getBattlefield()) {
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(registry) ?: continue
            if (cardDef.script.staticAbilities.any { it is PreventManaPoolEmptying }) {
                return true
            }
        }
        return false
    }

    private fun expireFloatingEffectsAtCleanup(state: GameState): GameState {
        // Read only by EndOfAffectedControllersNextTurn — lazy so ordinary cleanups don't project.
        val activeTeam by lazy {
            state.activePlayerId?.let { state.sharedTurnTeam(it).toHashSet() }.orEmpty()
        }
        val projectedForCleanup by lazy { state.projectedState }
        fun projectedController(entityId: EntityId) = projectedForCleanup.getController(entityId)
        val remainingEffects = state.floatingEffects.filter { floatingEffect ->
            when (floatingEffect.duration) {
                is Duration.EndOfTurn -> false  // Remove it
                is Duration.NextUse -> false  // Consumed on use or expired at end of turn
                // Swept when the combat phase ends (CR 511.2, CombatManager.endCombat). Kept here
                // as a safety net for an effect created after the last combat phase of the turn.
                is Duration.EndOfCombat -> false
                is Duration.UntilYourNextTurn -> true  // Keep until that player's next turn
                is Duration.UntilAffectedOwnersNextTurn -> true  // Keep until the owner's next turn
                is Duration.EndOfYourNextTurn -> {
                    // Ends at the cleanup of the controller's next turn (CR 514.2) — see the
                    // Duration.EndOfYourNextTurn KDoc for why the window is a turn-number floor
                    // plus a controller guard rather than an exact turn.
                    when (val floor = floatingEffect.expiresAfterTurn) {
                        // No floor means the effect was assembled without going through
                        // `createFloatingEffect`. Fail closed: expire it here like an "until end of
                        // turn" effect rather than stranding a control change permanently.
                        null -> false
                        else -> !(state.turnNumber >= floor &&
                            state.isActiveTurnFor(floatingEffect.controllerId))
                    }
                }
                // The next turn's cleanup, whoever's turn it is. No floor: fail closed, as above.
                is Duration.EndOfNextTurn -> floatingEffect.expiresAfterTurn?.let { state.turnNumber < it } ?: false
                is Duration.UntilYourNextUpkeep -> true  // Keep until upkeep
                // Normally expired as that upkeep step ends (expireEndOfYourNextUpkeepEffects).
                // Backstop: a turn that ended mid-upkeep (CR 724, "end the turn") never left its
                // upkeep step normally, so drop it at that turn's cleanup instead.
                is Duration.EndOfYourNextUpkeep -> !(
                    state.isActiveTurnFor(floatingEffect.controllerId) &&
                        (floatingEffect.expiresAfterTurn ?: 0) <= state.turnNumber
                    )
                is Duration.EndOfAffectedControllersNextTurn -> {
                    // Ends at the cleanup of the affected entity's controller's next turn: the
                    // floor excludes the creating turn, the projected-controller guard keys it to
                    // the affected object's controller (as UntilAfterAffectedControllersNextUntap).
                    when (val floor = floatingEffect.expiresAfterTurn) {
                        null -> false  // Fail closed, as for EndOfYourNextTurn
                        else -> !(state.turnNumber >= floor &&
                            floatingEffect.effect.affectedEntities.any { projectedController(it) in activeTeam })
                    }
                }
                // Dormant until the recorded player's next turn (StateProjector skips it until
                // then) and dropped at that turn's cleanup. One recorded without a player never
                // applies, so it fails closed like an "until end of turn" effect.
                is Duration.DuringAffectedPlayersNextTurn ->
                    floatingEffect.duringTurnOf != null && !floatingEffect.inAffectedPlayersTurn(state)
                is Duration.UntilNextEndStep -> true  // Expired on entry to the next end step (performNextEndStepExpiry)
                is Duration.UntilTurnedFaceDown -> true  // Copy-only: the copy ends in TurnFaceDownExecutor; no floating effect carries it
                is Duration.Permanent -> true  // Never expires
                // Event-bounded ("until this card is cast from exile"): never a turn boundary. Only
                // the activated-ability grant store reads the ending event today (SpellCaster).
                is Duration.UntilSourceCastFromExile -> true
                // Cipher's encoding (CR 702.99c) is never a turn boundary; only the triggered-ability
                // grant store uses it, gated and latched by GrantDurationGate.
                is Duration.WhileSourceEncodedOnAffected -> true
                is Duration.WhileSourceOnBattlefield -> {
                    // Keep if source is still on battlefield
                    val sourceId = floatingEffect.sourceId
                    sourceId != null && state.getBattlefield().contains(sourceId)
                }
                is Duration.WhileYouControlSource -> {
                    // Keep if source is still on battlefield. The source-controller half is gated
                    // per-frame by StateProjector and physically latched by EndedDurationExpiryCheck,
                    // so end-of-turn cleanup only enforces the battlefield half here.
                    val sourceId = floatingEffect.sourceId
                    sourceId != null && state.getBattlefield().contains(sourceId)
                }
                is Duration.WhileSourceTapped,
                is Duration.WhileSourceTappedAndAffectedPowerAtMostSource,
                is Duration.WhileYouControlSourceAndSourceTapped -> {
                    // Keep if source is still on battlefield AND tapped. The power-comparison half
                    // of WhileSourceTappedAndAffectedPowerAtMostSource and the source-controller
                    // half of WhileYouControlSourceAndSourceTapped are gated per-frame by
                    // StateProjector, so cleanup only enforces the source-tapped condition.
                    GrantDurationGate.sourceTapped(state, floatingEffect)
                }
                Duration.WhileSourceAttachedToAffected -> {
                    // Keep if the source (Aura/Equipment) is still on the battlefield. The
                    // per-affected "still attached to it" half is gated per-frame by StateProjector
                    // and latched off by EndedDurationExpiryCheck; cleanup only drops it once the
                    // source itself has left.
                    val sourceId = floatingEffect.sourceId
                    sourceId != null && state.getBattlefield().contains(sourceId)
                }
                Duration.WhileSourceAttached -> {
                    // Keep while the source is on the battlefield and attached to something. Only
                    // copy effects use this duration today; they live in CopyHistoryComponent and
                    // are moved/ended by AttachedCopyExpiryCheck, not as floating effects.
                    val sourceId = floatingEffect.sourceId
                    sourceId != null && state.getBattlefield().contains(sourceId) &&
                        state.getEntity(sourceId)?.has<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>() == true
                }
                Duration.WhileAffectedAttachedToSource -> {
                    // Keep while the host (the source) is on the battlefield; the per-affected
                    // "still attached to it" half is gated per-frame by StateProjector and latched
                    // off by EndedDurationExpiryCheck.
                    val sourceId = floatingEffect.sourceId
                    sourceId != null && state.getBattlefield().contains(sourceId)
                }
                is Duration.WhileControlledByController -> true  // Gated at projection by controller; cleared on leaving play
                is Duration.WhileAffectedHasCounter -> true  // Gated per-frame by StateProjector (counter present); latched off by EndedDurationExpiryCheck when the counter leaves
                is Duration.WhileAffectedTapped -> true  // Gated per-frame by StateProjector / activation-legality checks; latched off by EndedDurationExpiryCheck when the permanent untaps
                is Duration.WhileAffectedEnchanted -> true  // Gated per-frame by StateProjector; latched off by EndedDurationExpiryCheck when its last Aura leaves
                is Duration.UntilAfterAffectedControllersNextUntap -> true  // Expires after affected entity's controller's untap
                is Duration.WhilePlayerHasDesignation -> true  // Ended by DesignationDurations when the title passes on
            }
        }
        return state.copy(floatingEffects = remainingEffects)
    }

    /**
     * Clean up end-of-turn effects.
     *
     * This is called at the end of each turn and handles:
     * 1. Expiring "until end of turn" floating effects (Giant Growth, etc.)
     * 2. Emptying mana pools
     * 3. Resetting per-turn trackers (land drops)
     */
    fun cleanupEndOfTurn(state: GameState, events: MutableList<GameEvent> = mutableListOf()): GameState {
        var newState = expireFloatingEffectsAtCleanup(state)

        // 1a. Expire "yield until end of turn" preferences (backlog §C). Whole-game yields and
        // auto-answers persist; only the per-turn auto-pass opt-in is cleared here at cleanup
        // (CR 514), keeping the lifecycle replay-deterministic alongside the other end-of-turn resets.
        newState = newState.clearUntilEndOfTurnYields()

        // 1b. Expire temporary counter-placement modifiers (GrantCounterPlacementModifierEffect,
        // e.g. Prairie Dog) whose duration ends at end of turn / end of combat. Longer durations
        // (UntilYourNextTurn, Permanent, …) are kept and handled by their own expiry path.
        val remainingCounterModifiers = newState.activeCounterPlacementModifiers.filter { modifier ->
            when (modifier.duration) {
                is Duration.EndOfTurn -> false
                is Duration.EndOfCombat -> false
                else -> true
            }
        }
        if (remainingCounterModifiers.size != newState.activeCounterPlacementModifiers.size) {
            newState = newState.copy(activeCounterPlacementModifiers = remainingCounterModifiers)
        }

        // 2. Empty mana pools as this (cleanup) step ends — one of the per-step/phase emptyings
        // (CR 500.5 / 703.4q; if cleanup grants priority, advanceStep empties once more, idempotently).
        // The RetainUnspentManaComponent marker (The Last Agni Kai) still keeps its colours here; the
        // marker itself is cleared in step 4 below. "Until end of turn, you don't lose this mana"
        // (Brazen Collector) ends first (CR 514.2), so that mana empties here with the rest.
        for (playerId in newState.turnOrder) {
            val pool = newState.getEntity(playerId)?.get<ManaPoolComponent>() ?: continue
            val expired = pool.expireTurnKeptMana()
            if (expired !== pool) newState = newState.updateEntity(playerId) { it.with(expired) }
        }
        newState = emptyManaPools(newState, events)
        if (newState.barredFromMonarchThisTurn.isNotEmpty()) newState = newState.copy(barredFromMonarchThisTurn = emptySet())
        if (newState.notedExileManaValues.isNotEmpty()) newState = newState.copy(notedExileManaValues = emptyMap())

        // 3. Reset per-turn trackers (land drops reset at start of turn, but clean up here too)
        for (playerId in newState.turnOrder) {
            newState = newState.updateEntity(playerId) { container ->
                val landDrops = container.get<LandDropsComponent>()
                if (landDrops != null) {
                    container.with(landDrops.reset())
                } else {
                    container
                }
            }
        }

        // 4. Remove any unconsumed additional combat phase components, temporary player shroud, and damage tracking
        for (playerId in newState.turnOrder) {
            newState = newState.updateEntity(playerId) { container ->
                var result = container
                if (result.has<AdditionalPhasesComponent>()) {
                    result = result.without<AdditionalPhasesComponent>()
                }
                if (result.has<InAdditionalCombatPhaseComponent>()) {
                    result = result.without<InAdditionalCombatPhaseComponent>()
                }
                if (result.has<InAdditionalBeginningPhaseComponent>()) {
                    result = result.without<InAdditionalBeginningPhaseComponent>()
                }
                result = result
                    .without<InsertedPhasesResumeComponent>()
                    .without<CombatPhaseEndedThisTurnComponent>()
                    .without<MainPhasesEndedThisTurnComponent>()
                    .without<AnchoredAdditionalPhasesComponent>()
                // Clear any leftover additional-end-step state. The count is normally drained by the
                // TurnManager, but a turn could end with the marker still set (it persists across the
                // extra end steps so IsFirstEndStepOfTurn keeps reading false); reset both so the next
                // turn's first end step is genuinely "first" again.
                if (result.has<AdditionalEndStepsComponent>()) {
                    result = result.without<AdditionalEndStepsComponent>()
                }
                if (result.has<InAdditionalEndStepComponent>()) {
                    result = result.without<InAdditionalEndStepComponent>()
                }
                // Turn-scoped upkeep bookkeeping: the next turn's first upkeep is "first" again
                // (IsFirstUpkeepStepOfTurn), and an after-this-step count can't outlive its turn.
                if (result.has<UpkeepStepEndedThisTurnComponent>()) {
                    result = result.without<UpkeepStepEndedThisTurnComponent>()
                }
                if (result.has<AdditionalUpkeepStepsAfterStepComponent>()) {
                    result = result.without<AdditionalUpkeepStepsAfterStepComponent>()
                }
                // "Skips each instance of the chosen step or phase this turn" (Fatespinner) is
                // turn-scoped, so the marker is dropped here rather than being consumed by the
                // first occurrence it skips.
                if (result.has<SkippedTurnPartsComponent>()) {
                    result = result.without<SkippedTurnPartsComponent>()
                }
                if (result.has<SkippingCombatPhaseComponent>()) {
                    result = result.without<SkippingCombatPhaseComponent>()
                }
                // Drop a Mindslaver-style hijack at end of the controlled turn (ACTIVE state).
                // Scheduled hijacks (SCHEDULED) survive cleanup so they fire on the player's
                // actual next turn, even if intervening turns are skipped.
                val hijack = result.get<PlayerTurnHijackedComponent>()
                if (hijack != null && hijack.state == PlayerTurnHijackedComponent.HijackState.ACTIVE) {
                    result = result.without<PlayerTurnHijackedComponent>()
                }
                val shroud = result.get<PlayerShroudComponent>()
                if (shroud?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<PlayerShroudComponent>()
                }
                val hexproof = result.get<PlayerHexproofComponent>()
                if (hexproof?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<PlayerHexproofComponent>()
                }
                val hexproofFrom = result.get<PlayerHexproofFromComponent>()
                if (hexproofFrom != null && hexproofFrom.grants.any { it.removeOn == PlayerEffectRemoval.EndOfTurn }) {
                    val lasting = hexproofFrom.grants.filter { it.removeOn != PlayerEffectRemoval.EndOfTurn }
                    result = if (lasting.isEmpty()) result.without<PlayerHexproofFromComponent>()
                        else result.with(PlayerHexproofFromComponent(lasting))
                }
                val protection = result.get<PlayerProtectionComponent>()
                if (protection != null && protection.grants.any { it.removeOn == PlayerEffectRemoval.EndOfTurn }) {
                    val lasting = protection.expire(PlayerEffectRemoval.EndOfTurn)
                    result = if (lasting == null) result.without<PlayerProtectionComponent>() else result.with(lasting)
                }
                val cantPlayFromHand = result.get<PlayerCantPlayFromHandComponent>()
                if (cantPlayFromHand?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<PlayerCantPlayFromHandComponent>()
                }
                val cantCast = result.get<CantCastSpellsComponent>()
                if (cantCast != null) {
                    val remaining = cantCast.restrictions.filter { ban ->
                        when (ban.removeOn) {
                            PlayerEffectRemoval.EndOfTurn -> false
                            // "Until the end of your next turn" (Single Combat): ends at the cleanup
                            // of the ban controller's first turn at or after its floor. Fail closed
                            // when assembled without the executor's floor or controller.
                            PlayerEffectRemoval.EndOfYourNextTurn -> {
                                val floor = ban.expiresAfterTurn
                                val owner = ban.controllerId
                                floor != null && owner != null &&
                                    !(newState.turnNumber >= floor && newState.isActiveTurnFor(owner))
                            }
                            // "During that player's next turn" (Sphinx's Decree): ends at the cleanup
                            // of the holder's first turn at or after its floor.
                            PlayerEffectRemoval.DuringYourNextTurn ->
                                ban.expiresAfterTurn != null && !ban.isHoldersNextTurn(newState, playerId)
                            else -> true
                        }
                    }
                    result = if (remaining.isEmpty()) result.without<CantCastSpellsComponent>()
                        else result.with(cantCast.copy(restrictions = remaining))
                }
                // "Ignore this effect until end of turn" (CR 116.2d) ends with the turn.
                if (result.has<IgnoresStaticEffectsComponent>()) {
                    result = result.without<IgnoresStaticEffectsComponent>()
                }
                val cantSearch = result.get<CantSearchLibrariesComponent>()
                if (cantSearch?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantSearchLibrariesComponent>()
                }
                val cantPlayLands = result.get<CantPlayLandsComponent>()
                if (cantPlayLands?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantPlayLandsComponent>()
                }
                val cantCastNonHand = result.get<CantCastFromNonHandZonesComponent>()
                if (cantCastNonHand?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantCastFromNonHandZonesComponent>()
                }
                val cantGainLife = result.get<CantGainLifeComponent>()
                if (cantGainLife?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantGainLifeComponent>()
                }
                val cantLoseLife = result.get<CantLoseLifeComponent>()
                if (cantLoseLife?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantLoseLifeComponent>()
                }
                val cantGetCounters = result.get<CantGetCountersComponent>()
                if (cantGetCounters != null && cantGetCounters.locks.any { it.removeOn == PlayerEffectRemoval.EndOfTurn }) {
                    val lasting = cantGetCounters.locks.filter { it.removeOn != PlayerEffectRemoval.EndOfTurn }
                    result = if (lasting.isEmpty()) result.without<CantGetCountersComponent>()
                    else result.with(cantGetCounters.copy(locks = lasting))
                }
                val cantLoyalty = result.get<CantActivateLoyaltyAbilitiesComponent>()
                if (cantLoyalty?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<CantActivateLoyaltyAbilitiesComponent>()
                }
                val spellsUncounterable = result.get<SpellsCantBeCounteredComponent>()
                if (spellsUncounterable?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<SpellsCantBeCounteredComponent>()
                }
                val loyaltyGrants = result.get<com.wingedsheep.engine.state.components.player.LoyaltyActivationPermissionsComponent>()
                if (loyaltyGrants?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<com.wingedsheep.engine.state.components.player.LoyaltyActivationPermissionsComponent>()
                }
                val tapForManaGrants = result.get<com.wingedsheep.engine.state.components.player.TapForManaGrantsComponent>()
                if (tapForManaGrants?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<com.wingedsheep.engine.state.components.player.TapForManaGrantsComponent>()
                }
                val flashGrants = result.get<FlashGrantsComponent>()
                if (flashGrants != null) {
                    val remaining = flashGrants.grants.filter { it.removeOn != PlayerEffectRemoval.EndOfTurn }
                    result = if (remaining.isEmpty()) result.without<FlashGrantsComponent>()
                        else result.with(FlashGrantsComponent(remaining))
                }
                // Colour-filtered mana retention (The Last Agni Kai): the kept mana already
                // survived the step-2 emptying above; drop the now-spent marker here.
                val retainMana = result.get<RetainUnspentManaComponent>()
                if (retainMana?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<RetainUnspentManaComponent>()
                }
                val graveyardForage = result.get<MayCastCreaturesFromGraveyardWithForageComponent>()
                if (graveyardForage?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<MayCastCreaturesFromGraveyardWithForageComponent>()
                }
                val damageBonus = result.get<DamageBonusComponent>()
                if (damageBonus?.removeOn == PlayerEffectRemoval.EndOfTurn) {
                    result = result.without<DamageBonusComponent>()
                }
                if (result.has<DamageReceivedThisTurnComponent>()) {
                    result = result.without<DamageReceivedThisTurnComponent>()
                }
                if (result.has<DamageReceivedFromArtifactsThisTurnComponent>()) {
                    result = result.without<DamageReceivedFromArtifactsThisTurnComponent>()
                }
                if (result.has<NonTokenCreaturesDiedThisTurnComponent>()) {
                    result = result.without<NonTokenCreaturesDiedThisTurnComponent>()
                }
                if (result.has<CreaturesDiedThisTurnComponent>()) {
                    result = result.without<CreaturesDiedThisTurnComponent>()
                }
                if (result.has<ArtifactsDiedThisTurnComponent>()) {
                    result = result.without<ArtifactsDiedThisTurnComponent>()
                }
                if (result.has<PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent>()) {
                    result = result.without<PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent>()
                }
                if (result.has<CreatureDeathsThisTurnComponent>()) {
                    result = result.without<CreatureDeathsThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.SpellsCounteredThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.SpellsCounteredThisTurnComponent>()
                }
                if (result.has<PermanentLeftBattlefieldThisTurnComponent>()) {
                    result = result.without<PermanentLeftBattlefieldThisTurnComponent>()
                }
                if (result.has<CreatureLeftBattlefieldThisTurnComponent>()) {
                    result = result.without<CreatureLeftBattlefieldThisTurnComponent>()
                }
                if (result.has<OpponentCreaturesExiledThisTurnComponent>()) {
                    result = result.without<OpponentCreaturesExiledThisTurnComponent>()
                }
                if (result.has<PlayerDescendedThisTurnComponent>()) {
                    result = result.without<PlayerDescendedThisTurnComponent>()
                }
                if (result.has<CreatureCardsPutIntoGraveyardThisTurnComponent>()) {
                    result = result.without<CreatureCardsPutIntoGraveyardThisTurnComponent>()
                }
                if (result.has<CardsPutIntoGraveyardByOriginThisTurnComponent>()) {
                    result = result.without<CardsPutIntoGraveyardByOriginThisTurnComponent>()
                }
                if (result.has<CardsPutIntoGraveyardThisTurnComponent>()) {
                    result = result.without<CardsPutIntoGraveyardThisTurnComponent>()
                }
                if (result.has<FlippedCoinsThisTurnComponent>()) {
                    result = result.without<FlippedCoinsThisTurnComponent>()
                }
                if (result.has<PermanentsSacrificedThisTurnComponent>()) {
                    result = result.without<PermanentsSacrificedThisTurnComponent>()
                }
                if (result.has<RedNoncombatDamageDealtThisTurnComponent>()) {
                    result = result.without<RedNoncombatDamageDealtThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.DamageSourcesThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.DamageSourcesThisTurnComponent>()
                }
                if (result.has<PermanentEnteredFaceDownThisTurnComponent>()) {
                    result = result.without<PermanentEnteredFaceDownThisTurnComponent>()
                }
                if (result.has<TurnedPermanentFaceUpThisTurnComponent>()) {
                    result = result.without<TurnedPermanentFaceUpThisTurnComponent>()
                }
                if (result.has<InvestigatedThisTurnComponent>()) {
                    result = result.without<InvestigatedThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.CycledThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.CycledThisTurnComponent>()
                }
                if (result.has<LifeGainedThisTurnComponent>()) {
                    result = result.without<LifeGainedThisTurnComponent>()
                }
                if (result.has<LifeGainedAmountThisTurnComponent>()) {
                    result = result.without<LifeGainedAmountThisTurnComponent>()
                }
                if (result.has<LifeLostThisTurnComponent>()) {
                    result = result.without<LifeLostThisTurnComponent>()
                }
                if (result.has<LifeLostAmountThisTurnComponent>()) {
                    result = result.without<LifeLostAmountThisTurnComponent>()
                }
                if (result.has<CardsLeftGraveyardThisTurnComponent>()) {
                    result = result.without<CardsLeftGraveyardThisTurnComponent>()
                }
                if (result.has<PermanentsPutIntoHandFromBattlefieldThisTurnComponent>()) {
                    result = result.without<PermanentsPutIntoHandFromBattlefieldThisTurnComponent>()
                }
                if (result.has<ScriedOrSurveiledThisTurnComponent>()) {
                    result = result.without<ScriedOrSurveiledThisTurnComponent>()
                }
                if (result.has<SurveiledThisTurnComponent>()) {
                    result = result.without<SurveiledThisTurnComponent>()
                }
                result.get<PermanentsEnteredUnderControlThisTurnComponent>()?.let { thisTurn ->
                    // Roll this turn's entries into the "last turn" record before clearing them.
                    val turn = newState.turnNumber
                    val earlier = result.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlLastTurnComponent>()
                        ?.takeIf { it.turnNumber == turn }?.entries.orEmpty()
                    result = result.without<PermanentsEnteredUnderControlThisTurnComponent>()
                        .with(
                            com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlLastTurnComponent(
                                turn, earlier + thisTurn.entries
                            )
                        )
                }
                if (result.has<PutCounterOnCreatureThisTurnComponent>()) {
                    result = result.without<PutCounterOnCreatureThisTurnComponent>()
                }
                if (result.has<CountersPutOnYourPermanentsThisTurnComponent>()) {
                    result = result.without<CountersPutOnYourPermanentsThisTurnComponent>()
                }
                if (result.has<CountersLockedThisTurnComponent>()) {
                    result = result.without<CountersLockedThisTurnComponent>()
                }
                if (result.has<CountersRemovedFromYourPermanentsThisTurnComponent>()) {
                    result = result.without<CountersRemovedFromYourPermanentsThisTurnComponent>()
                }
                if (result.has<PlayerCountersRemovedThisTurnComponent>()) {
                    result = result.without<PlayerCountersRemovedThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.LibrariesSearchedThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.LibrariesSearchedThisTurnComponent>()
                }
                if (result.has<PlusOneCountersPutOnYourCreaturesThisTurnComponent>()) {
                    result = result.without<PlusOneCountersPutOnYourCreaturesThisTurnComponent>()
                }
                if (result.has<PermanentsWithCountersPutIntoGraveyardThisTurnComponent>()) {
                    result = result.without<PermanentsWithCountersPutIntoGraveyardThisTurnComponent>()
                }
                if (result.has<CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent>()) {
                    result = result.without<CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent>()
                }
                if (result.has<com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent>()) {
                    result = result.without<com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent>()
                }
                if (result.has<CardTypesReturnedToHandFromBattlefieldThisTurnComponent>()) {
                    result = result.without<CardTypesReturnedToHandFromBattlefieldThisTurnComponent>()
                }
                if (result.has<WasDealtCombatDamageThisTurnComponent>()) {
                    result = result.without<WasDealtCombatDamageThisTurnComponent>()
                }
                if (result.has<CombatDamageReceivedThisTurnComponent>()) {
                    result = result.without<CombatDamageReceivedThisTurnComponent>()
                }
                if (result.has<DamageReceivedSourcesThisTurnComponent>()) {
                    result = result.without<DamageReceivedSourcesThisTurnComponent>()
                }
                result
            }
        }

        // 5. Clear per-turn ability activation tracking, damage source tracking, and attack tracking
        for ((entityId, container) in newState.entities) {
            var needsUpdate = false
            if (container.has<AbilityActivatedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<DamageDealtToCreaturesThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<TargetedByControllerThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<ReceivedCountersThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<AttackersDeclaredThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<PlayerAttackedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<PlayerAttackersThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<PlayerAttackedPlayersThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<GraveyardPlayPermissionUsedComponent>()) {
                needsUpdate = true
            }
            if (container.has<TriggeredAbilityFiredThisTurnComponent>()) {
                needsUpdate = true
            }
            // "Do this only once each turn" — the per-turn *effect* budget resets with the turn.
            if (container.has<TriggeredAbilityEffectAppliedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<com.wingedsheep.engine.state.components.battlefield.ChosenModesThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<AbilityResolutionCountThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<TokenReplacementOfferedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<WasDealtDamageThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<DamageUnpreventableThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<BlockedThisTurnComponent>() || container.has<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>() ||
                container.has<com.wingedsheep.engine.state.components.combat.FoughtThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<ExertedThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<DamageDealtByPlayersThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<DamagedBySourcesThisTurnComponent>()) {
                needsUpdate = true
            }
            if (container.has<DealtCombatDamageToPlayersThisTurnComponent>()) {
                needsUpdate = true
            }
            // Saddled lasts "until end of turn" (CR 702.171b)
            if (container.has<SaddledComponent>()) {
                needsUpdate = true
            }
            // "Creatures that crewed/saddled it this turn" resets each turn
            if (container.has<CrewSaddleContributorsComponent>()) {
                needsUpdate = true
            }
            if (needsUpdate) {
                newState = newState.updateEntity(entityId) { c ->
                    c.without<AbilityActivatedThisTurnComponent>()
                        .without<DamageDealtToCreaturesThisTurnComponent>()
                        .without<TargetedByControllerThisTurnComponent>()
                        .without<ReceivedCountersThisTurnComponent>()
                        .without<AttackersDeclaredThisTurnComponent>()
                        .without<PlayerAttackedThisTurnComponent>()
                        .without<PlayerAttackersThisTurnComponent>()
                        .without<PlayerAttackedPlayersThisTurnComponent>()
                        .without<GraveyardPlayPermissionUsedComponent>()
                        .without<TriggeredAbilityFiredThisTurnComponent>()
                        .without<TriggeredAbilityEffectAppliedThisTurnComponent>()
                        .without<com.wingedsheep.engine.state.components.battlefield.ChosenModesThisTurnComponent>()
                        .without<AbilityResolutionCountThisTurnComponent>()
                        .without<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                        .without<TokenReplacementOfferedThisTurnComponent>()
                        .without<WasDealtDamageThisTurnComponent>()
                        .without<DamageUnpreventableThisTurnComponent>()
                        .without<BlockedThisTurnComponent>()
                        .without<com.wingedsheep.engine.state.components.combat.FoughtThisTurnComponent>()
                        .without<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>()
                        .without<ExertedThisTurnComponent>()
                        .without<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()
                        .without<DamageDealtByPlayersThisTurnComponent>()
                        .without<DamagedBySourcesThisTurnComponent>()
                        .without<DealtCombatDamageToPlayersThisTurnComponent>()
                        .without<SaddledComponent>()
                        .without<CrewSaddleContributorsComponent>()
                }
            }
        }

        // 5a-ter. Roll "lost life this turn" into "lost life last turn" for every player — unlike
        // attacking, "last turn" here is the previous turn in the game, whoever's it was. Read off
        // the incoming `state`: the per-player marker is already stripped above. Backs
        // TurnTracker.LIFE_LOST_LAST_TURN (Feast on the Fallen).
        newState = newState.copy(
            playersWhoLostLifeLastTurn = state.turnOrder
                .filter { state.getEntity(it)?.has<LifeLostThisTurnComponent>() == true }
                .toSet()
        )

        // 5a-bis. Roll "attacked this turn" into "attacked last turn" for the *active player only*,
        // before the this-turn set above is gone. Cleanup runs at the end of every turn, so rolling
        // for everyone would let an intervening opponent's turn — during which this player declared
        // no attackers — blank the record and turn "your last turn" into "the previous turn in the
        // game". Backs StatePredicate.AttackedLastTurn (Goblin Rock Sled, Tangle Kelp).
        newState.activePlayerId?.let { activePlayerId ->
            val attackedThisTurn = state.getEntity(activePlayerId)
                ?.get<PlayerAttackersThisTurnComponent>()
            newState = newState.updateEntity(activePlayerId) { c ->
                if (attackedThisTurn == null || attackedThisTurn.attackerIds.isEmpty()) {
                    c.without<PlayerAttackersLastTurnComponent>()
                } else {
                    c.with(
                        PlayerAttackersLastTurnComponent(
                            attackerIds = attackedThisTurn.attackerIds,
                            attackersByDefender = state.getEntity(activePlayerId)
                                ?.get<PlayerAttackedPlayersThisTurnComponent>()?.attackersByDefender.orEmpty(),
                            defendingPlayerIds = state.getEntity(activePlayerId)
                                ?.get<PlayerAttackedPlayersThisTurnComponent>()?.defendingPlayerIds.orEmpty(),
                            attackers = attackedThisTurn.declaredAs.mapNotNullTo(mutableSetOf()) { it.objectRef }
                        )
                    )
                }
            }
        }

        // 5b. Strip "until end of turn" text replacements (Crystal Spray). Indefinite
        // replacements (Artificial Evolution) have Duration.Permanent and survive.
        for ((entityId, container) in newState.entities) {
            val textReplacement = container.get<TextReplacementComponent>() ?: continue
            if (textReplacement.replacements.none { it.duration is Duration.EndOfTurn }) continue
            val remaining = textReplacement.replacements.filter { it.duration !is Duration.EndOfTurn }
            newState = newState.updateEntity(entityId) { c ->
                if (remaining.isEmpty()) c.without<TextReplacementComponent>()
                else c.with(textReplacement.copy(replacements = remaining))
            }
        }

        // 5c. Revert "becomes a copy of … until end of turn" group copies (Naga Fleshcrafter's
        // renew). Restore each tagged permanent's pre-copy CardComponent from its CopyOfComponent
        // snapshot and drop both the marker and the copy tag. Permanent copies (Mirrorform, Clone)
        // are never tagged, so they are untouched. If the snapshot is missing (defensive), only the
        // marker is removed so the entity isn't left flagged.
        for ((entityId, container) in newState.entities) {
            if (!container.has<RevertCopyAtEndOfTurnComponent>()) continue
            newState = newState.updateEntity(entityId) { c ->
                c.expireCopyLayers(cardRegistry) { it.duration == Duration.EndOfTurn }
                    .without<RevertCopyAtEndOfTurnComponent>()
            }
        }

        // 6. Expire granted triggered abilities with EndOfTurn duration
        if (newState.grantedTriggeredAbilities.isNotEmpty()) {
            val remainingGrants = newState.grantedTriggeredAbilities.filter { grant ->
                grant.duration !is Duration.EndOfTurn
            }
            newState = newState.copy(grantedTriggeredAbilities = remainingGrants)
        }

        // 6a. Expire granted state-triggered abilities with EndOfTurn duration. Most are granted
        // with Duration.Permanent (Olivia, Crimson Bride), but the axis exists, so honour it.
        if (newState.grantedStateTriggeredAbilities.isNotEmpty()) {
            val remainingGrants = newState.grantedStateTriggeredAbilities.filter { grant ->
                grant.duration !is Duration.EndOfTurn
            }
            newState = newState.copy(grantedStateTriggeredAbilities = remainingGrants)
        }

        val expiredPermissions = newState.playerActionPermissions.filter { it.action.duration == Duration.EndOfTurn }
        if (expiredPermissions.isNotEmpty()) {
            newState = newState.copy(playerActionPermissions = newState.playerActionPermissions - expiredPermissions.toSet())
        }

        // 7. Expire granted activated abilities with EndOfTurn duration
        if (newState.grantedActivatedAbilities.isNotEmpty()) {
            val remainingGrants = newState.grantedActivatedAbilities.filter { grant ->
                grant.duration !is Duration.EndOfTurn
            }
            newState = newState.copy(grantedActivatedAbilities = remainingGrants)
        }

        // 7a. Expire granted static abilities (e.g. Full Steam Ahead's "can't be blocked by
        // more than one creature") with EndOfTurn duration, and one-shot NextUse grants never
        // used (Chainer, Nightmare Adept's "cast a creature spell from your graveyard this turn").
        if (newState.grantedStaticAbilities.isNotEmpty()) {
            val remainingGrants = newState.grantedStaticAbilities.filter { grant ->
                val nextTurnEnded = grant.startsAfterTurn != null &&
                    state.turnNumber > grant.startsAfterTurn && state.isActiveTurnFor(grant.entityId)
                !nextTurnEnded && grant.duration !is Duration.EndOfTurn && grant.duration !is Duration.NextUse
            }
            newState = newState.copy(grantedStaticAbilities = remainingGrants)
        }

        // 7a-i. Expire granted replacement effects (e.g. Forgotten Cellar's "exile instead of
        // graveyard this turn") with EndOfTurn duration, and one-shot NextUse grants never used.
        if (newState.grantedReplacementEffects.isNotEmpty()) {
            val remainingGrants = newState.grantedReplacementEffects.filter { grant ->
                grant.duration !is Duration.EndOfTurn && grant.duration !is Duration.NextUse
            }
            newState = newState.copy(grantedReplacementEffects = remainingGrants)
        }

        // 7b. Expire granted cast-keyword abilities (e.g. Songcrafter Mage's harmonize) with
        // EndOfTurn duration.
        if (newState.grantedKeywordAbilities.isNotEmpty()) {
            val remainingGrants = newState.grantedKeywordAbilities.filter { grant ->
                grant.duration !is Duration.EndOfTurn
            }
            newState = newState.copy(grantedKeywordAbilities = remainingGrants)
        }

        // 8. Expire global granted triggered abilities with EndOfTurn duration
        if (newState.globalGrantedTriggeredAbilities.isNotEmpty()) {
            val remainingGrants = newState.globalGrantedTriggeredAbilities.filter { grant ->
                grant.duration !is Duration.EndOfTurn
            }
            newState = newState.copy(globalGrantedTriggeredAbilities = remainingGrants)
        }

        // 9. Expire non-permanent permissions and runtime cast-cost components (end of turn)
        // Skip permanent ones (used by "for as long as it remains exiled" effects)
        // For expiresAfterTurn: keep alive until that turn number's end step
        // Also clear ExileEntryTurnComponent so "exiled with [granter] this turn" effects
        // (e.g. Maralen, Fae Ascendant) reset between turns — "this turn" is over once this
        // cleanup runs, so the stamp has served its purpose either way.
        for ((entityId, container) in newState.entities) {
            val playFree = container.get<PlayWithoutPayingCostComponent>()
            // A turn-keyed waiver (Ignite the Future's "until the end of your next turn") uses the
            // same floor + active-player guard as the may-play permissions below.
            val removePlayFree = playFree != null && !playFree.permanent &&
                playFree.expiresAfterTurn.let { floor ->
                    floor == null || (newState.turnNumber >= floor &&
                        newState.isActiveTurnFor(playFree.expiryControllerId ?: playFree.controllerId))
                }
            val removePlayAdditionalCost = container.get<PlayWithAdditionalCostComponent>() != null
            val removeLinkedExileUsed = container.get<MayCastFromLinkedExileUsedThisTurnComponent>() != null
            val removeFreeCastUsed = container.get<MayCastWithoutPayingCostUsedThisTurnComponent>() != null
            val removeGraveyardCastUsed = container.get<MayCastFromGraveyardUsedThisTurnComponent>() != null
            val removeTopLibraryCastUses = container.get<CastFromTopOfLibraryUsesThisTurnComponent>() != null
            val removeExileEntryTurn = container.get<ExileEntryTurnComponent>() != null
            if (removePlayFree || removePlayAdditionalCost || removeLinkedExileUsed || removeFreeCastUsed ||
                removeGraveyardCastUsed || removeTopLibraryCastUses || removeExileEntryTurn
            ) {
                newState = newState.updateEntity(entityId) { c ->
                    var updated = c
                    if (removePlayFree) updated = updated.without<PlayWithoutPayingCostComponent>()
                    if (removePlayAdditionalCost) updated = updated.without<PlayWithAdditionalCostComponent>()
                    if (removeLinkedExileUsed) updated = updated.without<MayCastFromLinkedExileUsedThisTurnComponent>()
                    if (removeFreeCastUsed) updated = updated.without<MayCastWithoutPayingCostUsedThisTurnComponent>()
                    if (removeGraveyardCastUsed) updated = updated.without<MayCastFromGraveyardUsedThisTurnComponent>()
                    if (removeTopLibraryCastUses) updated = updated.without<CastFromTopOfLibraryUsesThisTurnComponent>()
                    if (removeExileEntryTurn) updated = updated.without<ExileEntryTurnComponent>()
                    updated
                }
            }
        }

        // Expire non-permanent may-play permissions whose duration has elapsed.
        // `expiresAfterTurn` is a *floor*, not the exact turn: a permission that lasts "until the
        // end of your next turn" expires at the cleanup of the first turn the *controller* takes at
        // or after it. Hence the `activePlayerId == controller` half of the check — dropping it
        // would expire the grant at the end of whichever opponent's turn happened to come first,
        // one or more turns early (Burning Curiosity, Sizzling Changeling). Pairing a floor with
        // the controller guard is also what makes this survive skipped turns, extra turns and
        // eliminated seats; see resolveControllerStepTurn (ExileTopCardMayPlayFreeExecutor.kt).
        if (newState.mayPlayPermissions.isNotEmpty()) {
            newState = newState.copy(
                mayPlayPermissions = newState.mayPlayPermissions.filterNot { permission ->
                    !permission.permanent && when {
                        permission.expiresAfterTurn != null ->
                            newState.turnNumber >= permission.expiresAfterTurn &&
                                newState.isActiveTurnFor(permission.expiryControllerId ?: permission.controllerId)
                        else -> true
                    }
                }
            )
        }

        // 10. Expire delayed triggered abilities with EndOfTurn expiry, and object watchers whose
        // object has left its zone. This covers event-based
        // triggers and repeating step-based triggers such as "at the beginning of each combat this
        // turn"; ordinary one-shot step triggers are consumed when they fire. An
        // EndOfPlayersNextTurn trigger ends at the cleanup of its named player's first turn past
        // its floor (the Duration.EndOfYourNextTurn mechanism, keyed to that player).
        if (newState.delayedTriggers.isNotEmpty()) {
            val remainingDelayed = newState.delayedTriggers.filter { delayed ->
                // A watcher whose object has become a new object (CR 400.7) can never fire again.
                if (delayed.watchedObject != null && !newState.isCurrentObject(delayed.watchedObject)) return@filter false
                if (delayed.watchedRecipientObject != null && !newState.isCurrentObject(delayed.watchedRecipientObject)) return@filter false
                when (delayed.expiry) {
                    is DelayedTriggerExpiry.EndOfTurn -> false
                    is DelayedTriggerExpiry.EndOfPlayersNextTurn -> {
                        val player = delayed.expiryPlayerId
                        val floor = delayed.expiresAfterTurn
                        // Assembled without the executor: fail closed, like an end-of-turn trigger.
                        if (player == null || floor == null) false
                        else !(newState.turnNumber >= floor && newState.isActiveTurnFor(player))
                    }
                    else -> true
                }
            }
            if (remainingDelayed.size != newState.delayedTriggers.size) {
                newState = newState.copy(delayedTriggers = remainingDelayed)
            }
        }

        // Card-scoped hand restrictions lasting "this turn".
        newState = com.wingedsheep.engine.mechanics.HandObjectRestrictions.expireAtEndOfTurn(newState)

        // 11. Release "until the end of your next turn, it can't phase in" locks (Teferi, Timeless
        // Voyager) at the cleanup of the locking player's first turn at or after the floor. The
        // permanent stays phased out; it phases in at its controller's next untap step.
        val turn = newState.turnNumber
        val lockState = newState
        newState = releasePhaseInLocks(newState) {
            turn >= it.expiresAfterTurn && lockState.isActiveTurnFor(it.controllerId)
        }

        return newState
    }

    /**
     * Clear every [PhaseInLock.UntilEndOfControllersNextTurn] for which [released] holds, leaving
     * the permanent phased out. Returns the same instance when nothing changed.
     */
    fun releasePhaseInLocks(
        state: GameState,
        released: (PhaseInLock.UntilEndOfControllersNextTurn) -> Boolean
    ): GameState {
        var result = state
        for (entityId in state.allBattlefieldEntities()) {
            val phased = state.getEntity(entityId)?.get<PhasedOutComponent>() ?: continue
            val lock = phased.phaseInLock as? PhaseInLock.UntilEndOfControllersNextTurn ?: continue
            if (released(lock)) {
                result = result.updateEntity(entityId) { it.with(phased.copy(phaseInLock = null)) }
            }
        }
        return result
    }

    companion object {
        /**
         * Apply the CR 514.2 turn-based cleanup actions: remove all marked damage from
         * permanents and end the per-turn combat/miracle markers that expire with the cleanup
         * step. Extracted from [performCleanupStep] so it can run in *both* cleanup paths.
         *
         * [performCleanupStep] performs the CR 514.1 hand-size discard first, and when a discard
         * is required it early-returns to ask the player — *before* these 514.2 actions. That
         * pause is resumed by [com.wingedsheep.engine.core.HandSizeDiscardContinuation], whose
         * resumer must call this to finish the step. If it doesn't, marked damage survives into
         * the next turn — most visibly deathtouch damage that an expiring "until end of turn"
         * indestructible (e.g. Saved by the Shell) had been suppressing, which then kills the
         * creature on the following turn's state-based-action check.
         */
        fun applyCleanupTurnBasedActions(
            state: GameState,
            cardRegistry: CardRegistry,
        ): GameState {
            var newState = if (state.playerActionPermissions.any { it.action.duration == Duration.EndOfTurn }) {
                state.copy(playerActionPermissions = state.playerActionPermissions.filterNot { it.action.duration == Duration.EndOfTurn })
            } else state

            // Remove damage from all permanents on the battlefield (Rule 514.2).
            // Includes vehicles that reverted from creature status this turn — their damage
            // (and P/T from the expired floating effect) must be cleared. Permanents with a
            // [DamagePersistsThroughCleanup] static ability (Ancient Adamantoise) are the
            // exception — their marked damage is left in place and accumulates.
            // Phased-out permanents are included (CR 514.2).
            val battlefield = newState.allBattlefieldEntities().toSet()
            val permanentsWithDamage = newState.entities.filter { (entityId, container) ->
                entityId in battlefield && container.has<DamageComponent>()
            }.keys
            for (entityId in permanentsWithDamage) {
                if (damagePersistsThroughCleanup(newState, cardRegistry, entityId)) continue
                newState = DamageUtils.healMarkedDamage(newState, entityId)
            }

            // Remove MustAttackThisTurnComponent from all creatures (Walking Desecration effect)
            // and the directed MustAttackDefendersThisTurnComponent (encore tokens, Gideon, Battle-Forged).
            val creaturesWithMustAttack = newState.entities.filter { (_, container) ->
                container.has<MustAttackThisTurnComponent>() || container.has<MustAttackDefendersThisTurnComponent>()
            }.keys
            for (entityId in creaturesWithMustAttack) {
                newState = newState.updateEntity(entityId) {
                    it.without<MustAttackThisTurnComponent>().without<MustAttackDefendersThisTurnComponent>()
                }
            }

            // Remove CanAttackDespiteDefenderThisTurnComponent (Krotiq Nestguard's "can attack
            // this turn as though it didn't have defender" activated ability).
            val creaturesWithCanAttackDespiteDefender = newState.entities.filter { (_, container) ->
                container.has<CanAttackDespiteDefenderThisTurnComponent>()
            }.keys
            for (entityId in creaturesWithCanAttackDespiteDefender) {
                newState = newState.updateEntity(entityId) { it.without<CanAttackDespiteDefenderThisTurnComponent>() }
            }

            return newState
        }

        /**
         * True when [entityId]'s permanent has a [DamagePersistsThroughCleanup] static ability —
         * either printed on its (face-aware) script or granted to it — so the CR 514.2 cleanup
         * damage removal must skip it (Ancient Adamantoise).
         */
        private fun damagePersistsThroughCleanup(
            state: GameState,
            cardRegistry: CardRegistry,
            entityId: EntityId,
        ): Boolean {
            return state.functioningPrintedStatics(entityId, cardRegistry).any { it is DamagePersistsThroughCleanup } ||
                state.projectedState.liveStaticGrantsOn(entityId).any { it is DamagePersistsThroughCleanup }
        }
    }
}
