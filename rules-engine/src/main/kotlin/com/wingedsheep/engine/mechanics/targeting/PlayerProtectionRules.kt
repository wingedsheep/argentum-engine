package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.state.components.stack.EntitySnapshot

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.ControllerGrants
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GrantsControllerProtectionComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.player.PlayerHexproofFromComponent
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ProtectionScope

/**
 * Player-level protection (CR 702.16) — consulted by the targeting and damage systems
 * for a player carrying a [PlayerProtectionComponent] (The One Ring's "protection from
 * everything until your next turn").
 *
 * A protected player cannot be enchanted, targeted, or dealt damage by a matching source.
 * Attachment choice, state-based checks, targeting, and damage share this reading.
 */
object PlayerProtectionRules {

    /**
     * True if [playerId] has protection from the source [sourceId] (a spell or ability
     * source). [casterId] is the controller of that source, used for the
     * [ProtectionScope.EachOpponent] scope. A null [sourceId] is treated as an unknown
     * source — only [ProtectionScope.Everything] still protects against it.
     */
    fun isProtectedFromSource(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId?,
        casterId: EntityId?,
        predicateEvaluator: PredicateEvaluator,
        sourceSnapshot: EntitySnapshot? = null
    ): Boolean {
        // Player-level protection comes from two sources, unioned:
        //  1. A one-shot [PlayerProtectionComponent] on the player (e.g. The One Ring).
        //  2. Continuous statics ([GrantProtectionToController]) on permanents the player
        //     controls, stamped as [GrantsControllerProtectionComponent] (Absolute Virtue).
        val protection = state.getEntity(playerId)?.get<PlayerProtectionComponent>()
        if (protection != null && protection.grants.any { it.fromPlayer != null }) {
            val controller = sourceSnapshot?.controllerId ?: casterId
                ?: sourceId?.let { state.projectedState.getController(it)
                    ?: state.getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.OwnerComponent>()?.playerId }
            if (controller != null && protection.grants.any { it.fromPlayer == controller }) return true
        }
        val ownScopes = protection?.scopes.orEmpty()
        if (ownScopes.any { scopeMatchesSource(state, playerId, it, sourceId, casterId, sourceSnapshot = sourceSnapshot) }) return true

        return state.getBattlefield().any { entityId ->
            val container = state.getEntity(entityId) ?: return@any false
            // Projected controller: a stolen Absolute Virtue protects its thief, not the player it
            // was taken from — see [ControllerGrants.granterController].
            if (ControllerGrants.granterController(state, entityId) != playerId ||
                state.projectedState.hasNoPrintedAbilities(entityId)) return@any false
            val grants = container.get<GrantsControllerProtectionComponent>()?.grants ?: return@any false
            val text = TextChanges.of(state, entityId)
            grants
                // Each scope carries its own "as long as …" gate, re-evaluated here on every read
                // because the marker was stamped once, on entry — see [ControllerGrantMarker].
                .any {
                    val printed = text?.let(it.scope::applyTextReplacement) ?: it.scope
                    val scope = ProtectionKeywords.resolveChosen(printed, container) ?: return@any false
                    ControllerGrants.isActive(state, entityId, it.condition, predicateEvaluator = predicateEvaluator) &&
                        scopeMatchesSource(state, playerId, scope, sourceId, casterId, granter = container, sourceSnapshot = sourceSnapshot)
                }
        }
    }

    /**
     * True if [playerId] has "hexproof from [quality]" (CR 702.11d, [PlayerHexproofFromComponent])
     * against the source [sourceId] controlled by [casterId] — Veil of Summer. Only an
     * opponent's spells and abilities are stopped, and an unknown source matches no quality.
     */
    fun hasHexproofFromSource(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId?,
        casterId: EntityId?,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val grants = state.getEntity(playerId)?.get<PlayerHexproofFromComponent>()?.grants ?: return false
        if (casterId == null || sourceId == null || !state.isOpponentOf(casterId, playerId)) return false
        return grants.any { scopeMatchesSource(state, playerId, it.scope, sourceId, casterId) } &&
            // CR 702.11e: "as though it didn't have hexproof" reaches "hexproof from [quality]" too.
            !HexproofSuppression.isPlayerSuppressedForCaster(state, playerId, casterId, predicateEvaluator = predicateEvaluator)
    }

    /**
     * Whether [sourceId] (controlled by [casterId]) can't target [playerId] for a source-dependent
     * reason: protection (CR 702.16) or hexproof from a quality (CR 702.11d). Full hexproof and
     * shroud don't depend on the source and are checked separately. Targeting reads this; damage
     * and attachment read [isProtectedFromSource], since hexproof only stops targeting.
     */
    fun blocksTargeting(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId?,
        casterId: EntityId?,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = isProtectedFromSource(state, playerId, sourceId, casterId, predicateEvaluator) ||
        hasHexproofFromSource(state, playerId, sourceId, casterId, predicateEvaluator)

    /** Whether [sourceId] (or its snapshot) is controlled by a player other than [protectedPlayerId]. */
    private fun sourceControlledByOpponent(
        state: GameState,
        protectedPlayerId: EntityId,
        sourceId: EntityId,
        casterId: EntityId?,
        sourceSnapshot: EntitySnapshot?
    ): Boolean {
        val sourceController = if (sourceSnapshot != null) sourceSnapshot.controllerId else casterId
            ?: state.projectedState.getController(sourceId)
            ?: state.getEntity(sourceId)?.get<ControllerComponent>()?.playerId
        return sourceController != null && state.isOpponentOf(sourceController, protectedPlayerId)
    }

    private fun scopeMatchesSource(
        state: GameState,
        protectedPlayerId: EntityId,
        scope: ProtectionScope,
        sourceId: EntityId?,
        casterId: EntityId?,
        granter: ComponentContainer? = null,
        sourceSnapshot: EntitySnapshot? = null
    ): Boolean {
        if (scope is ProtectionScope.Everything) return true
        if (sourceId == null) return false

        val projected = state.projectedState
        // Attachment choices inspect an Aura before entry; spells likewise need their current
        // off-battlefield characteristics rather than an absent battlefield projection.
        val card = state.getEntity(sourceId)?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
        val onBattlefield = sourceSnapshot == null && sourceId in state.getBattlefield()
        // Projected on the battlefield, the card's own (or an off-battlefield SetColors') elsewhere.
        fun colors(): Set<String> = if (sourceSnapshot != null) sourceSnapshot.colors.orEmpty() else if (card == null && !onBattlefield) emptySet() else projected.colorsOf(sourceId)
        fun hasCardType(cardType: String): Boolean = if (sourceSnapshot != null)
            sourceSnapshot.typeLine?.cardTypes?.any { it.name.equals(cardType, ignoreCase = true) } == true else if (onBattlefield) projected.hasType(sourceId, cardType.uppercase())
            else card?.typeLine?.cardTypes?.any { it.name.equals(cardType, ignoreCase = true) } == true
        return when (scope) {
            is ProtectionScope.Color -> scope.color.name in colors()
            is ProtectionScope.Colors -> scope.colors.any { it.name in colors() }
            is ProtectionScope.NonColor -> scope.color.name !in colors()
            ProtectionScope.Multicolored -> ColorProtection.countQuality(colors()) == ColorProtection.MULTICOLORED
            ProtectionScope.Monocolored -> ColorProtection.countQuality(colors()) == ColorProtection.MONOCOLORED
            is ProtectionScope.Subtype -> ((if (sourceSnapshot != null) sourceSnapshot.subtypes.any { it.equals(scope.subtype, ignoreCase = true) } else if (onBattlefield)
                projected.getSubtypes(sourceId).any { it.equals(scope.subtype, ignoreCase = true) }
                else card?.typeLine?.subtypes?.any { it.value.equals(scope.subtype, ignoreCase = true) } == true) != scope.negated) &&
                (scope.cardType?.let { hasCardType(it) } ?: true)
            is ProtectionScope.Supertype -> (if (sourceSnapshot != null) sourceSnapshot.supertypes.any { it.equals(scope.supertype, ignoreCase = true) } else if (onBattlefield)
                projected.getSupertypes(sourceId).any { it.equals(scope.supertype, ignoreCase = true) }
                else card?.typeLine?.supertypes?.any { it.name.equals(scope.supertype, ignoreCase = true) } == true) &&
                (scope.cardType?.let { hasCardType(it) } ?: true)
            // "From creatures your opponents control" adds the opponent test of EachOpponent.
            is ProtectionScope.CardType -> hasCardType(scope.cardType) &&
                (scope.controller == null || sourceControlledByOpponent(state, protectedPlayerId, sourceId, casterId, sourceSnapshot))
            is ProtectionScope.EachOpponent -> sourceControlledByOpponent(state, protectedPlayerId, sourceId, casterId, sourceSnapshot)
            ProtectionScope.Everything -> true
            ProtectionScope.Spells -> sourceSnapshot == null && SourceKindProtection.isSpell(state, sourceId)
            ProtectionScope.ColoredSpells -> sourceSnapshot == null && SourceKindProtection.isColoredSpell(state, sourceId)
            ProtectionScope.NoncreaturePermanents, ProtectionScope.MultipleCreatureTypes ->
                SourceKindProtection.permanentKind(state, sourceId, sourceSnapshot) == SourceKind.of(scope)
            ProtectionScope.PermanentsCastThisTurn -> if (sourceSnapshot != null) sourceSnapshot.wasCast && sourceSnapshot.enteredOnTurn == state.turnNumber else SourceKindProtection.isPermanentCastThisTurn(state, sourceId)
            is ProtectionScope.WithCounter ->
                (sourceSnapshot?.counters ?: SourceKindProtection.permanentCounters(state, sourceId))
                    .getOrDefault(scope.counterType, 0) > 0
            ProtectionScope.RingBearers -> if (sourceSnapshot != null) sourceSnapshot.wasRingBearer else SourceKindProtection.isRingBearer(state, sourceId)
            is ProtectionScope.ManaValueParity ->
                (if (sourceSnapshot != null) sourceSnapshot.manaValue else SourceKindProtection.manaValue(state, sourceId))?.let(scope.parity::matches) == true
            is ProtectionScope.ManaValue ->
                (if (sourceSnapshot != null) sourceSnapshot.manaValue else SourceKindProtection.manaValue(state, sourceId))?.let(scope::matches) == true
            // An ability kind is a property of the targeting spell-or-ability, not of the source
            // object this reading is given; the player-protection grants reject both.
            ProtectionScope.ActivatedAbilities, ProtectionScope.TriggeredAbilities -> false
            // Bound to a granting permanent's choice — resolved by the caller; unbound it protects
            // from nothing (a one-shot grant has no permanent to read the choice from).
            is ProtectionScope.ChosenCardType, is ProtectionScope.ChosenSubtype -> false
            // The name the granting permanent chose (Runed Halo). Matches the source's current
            // name — projected on the battlefield (a copy or name-changing effect), printed
            // elsewhere — and never a face-down source, which has no name (CR 708.2a).
            is ProtectionScope.ChosenCardName -> {
                val chosen = ProtectionKeywords.chosenCardName(granter, scope.slot) ?: return false
                val name = when {
                    sourceSnapshot != null -> sourceSnapshot.name.takeUnless { sourceSnapshot.wasFaceDown }
                    onBattlefield && projected.isFaceDown(sourceId) -> null
                    else -> state.getEntity(sourceId)?.let {
                        com.wingedsheep.engine.mechanics.ObjectNames.of(it, projected.getName(sourceId).takeIf { onBattlefield })
                    }
                }
                com.wingedsheep.engine.mechanics.ObjectNames.share(name, chosen)
            }
        }
    }
}
