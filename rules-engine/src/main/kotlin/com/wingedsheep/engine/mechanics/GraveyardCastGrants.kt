package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.event.GrantedKeywordAbility
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GraveyardPlayPermissionUsedComponent
import com.wingedsheep.engine.state.components.battlefield.controlledActiveStaticAbilities
import com.wingedsheep.engine.state.components.battlefield.liveStaticAbilities
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardPlayRule
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayPlayPermanentsFromGraveyard
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * Interpret "your graveyard" only while locating a card to play. No permission is created
 * here. Costs, activated abilities, zone changes and the origin of a spell use the real zones.
 */
object GraveyardPlay {
    private fun holds(state: GameState, playerId: EntityId, mode: GraveyardPlayRule.Mode): Boolean =
        state.projectedState.liveStaticGrants.any {
            it.entityId == playerId && (it.ability as? GraveyardPlayRule)?.mode == mode
        }

    fun includesOthers(state: GameState, playerId: EntityId): Boolean =
        holds(state, playerId, GraveyardPlayRule.Mode.OTHERS_AS_OWN)

    /** Apply this independently of how the play is authorized, even during resolution. */
    internal fun prohibited(state: GameState, playerId: EntityId, cardId: EntityId): Boolean =
        holds(state, playerId, GraveyardPlayRule.Mode.PROHIBIT_OWN) && cardId in state.getGraveyard(playerId)

    internal fun contains(state: GameState, playerId: EntityId, cardId: EntityId): Boolean =
        cardId in state.getGraveyard(playerId) || (includesOthers(state, playerId) &&
            state.turnOrder.any { it != playerId && cardId in state.getGraveyard(it) })

    /** A per-type allowance follows the permanent's current controller, and its use stays on the source. */
    internal fun permissionSource(
        state: GameState, playerId: EntityId, typeName: String, cardRegistry: CardRegistry,
    ): EntityId? = state.controlledBattlefield(playerId).firstOrNull { id ->
        val source = state.getEntity(id) ?: return@firstOrNull false
        val definition = source.faceUpCardDefinition(cardRegistry) ?: return@firstOrNull false
        definition.liveStaticAbilities(state, id).any { it is MayPlayPermanentsFromGraveyard } &&
            source.get<GraveyardPlayPermissionUsedComponent>()?.hasUsedType(typeName) != true
    }

    /** Keep each graveyard's ordering independent, including for top-card permissions. */
    internal fun cards(state: GameState, playerId: EntityId, fromAny: Boolean = false, topOnly: Boolean = false): List<EntityId> {
        fun candidates(owner: EntityId): List<EntityId> {
            val cards = state.getGraveyard(owner)
            return if (topOnly) cards.takeLast(1) else cards
        }
        return if (fromAny || includesOthers(state, playerId)) state.turnOrder.flatMap(::candidates)
        else candidates(playerId)
    }
}

/**
 * The battlefield graveyard-cast grants ([GraveyardCardsHaveCastKeyword], `GraveyardCardsHaveEscape`)
 * that reach [cardId] when [controllerId] proposes a cast — the one scan [FlashbackGrants],
 * [MayhemGrants], [EscapeCasts] and [BeamMeUp] share, so a grant behaves the same whichever keyword
 * it carries.
 *
 * Reads the controlled view (CR 109.5: "your graveyard" follows the granter's controller), the
 * live statics (Class levels), skips face-down granters and ones that lost all abilities, resolves
 * `staticAbility { condition = … }` against the granter, applies `duringYourTurnOnly`, and matches
 * the grant's filter with the granter as the source. A grant older than a "Cards in graveyards lose
 * all abilities" (Yixlid Jailer) is gone from the card (CR 613.7).
 *
 * With `castAs`, the question is asked for casting the card as that face, and the filter judges the
 * face (CR 601.3e): "each instant and sorcery card in your graveyard has flashback" (Lier) reaches a
 * creature card's Adventure, but not the creature.
 */
object GraveyardCastGrants {

    internal inline fun <reified T : StaticAbility> reaching(
        state: GameState,
        cardId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        crossinline filterOf: (T) -> GameObjectFilter,
        crossinline yourTurnOnly: (T) -> Boolean,
        castAs: CardDefinition? = null,
    ): Sequence<Pair<EntityId, T>> {
        // A static granting keywords to cards *in* a graveyard applies before asking who
        // can play them. A different player casting a card doesn't move it into their yard.
        val owner = state.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: controllerId
        val yourTurn = state.isActiveTurnFor(owner)
        // Built on first use: most calls find no grant, and this runs per card per enumeration.
        val judged by lazy(LazyThreadSafetyMode.NONE) {
            if (castAs == null) state else FlashTypeGrants.proposedFace(state, cardId, printed = null, castAs)
        }
        return state.controlledActiveStaticAbilities(owner, cardRegistry, predicateEvaluator.conditions) { it is T }
            .mapNotNull { (sourceId, ability) -> (ability as? T)?.let { sourceId to it } }
            .filter { (_, grant) -> yourTurn || !yourTurnOnly(grant) }
            .filterNot { (sourceId, _) -> state.projectedState.graveyardGrantFromLost(cardId, sourceId) }
            .filter { (sourceId, grant) ->
                predicateEvaluator.matches(
                    judged, state.projectedState, cardId, filterOf(grant),
                    PredicateContext(sourceId = sourceId, controllerId = owner, checkingGraveyardGrant = true),
                )
            }
    }

    /** [GraveyardCardsHaveCastKeyword] grants of keyword [K] reaching [cardId]. */
    internal inline fun <reified K> castKeyword(
        state: GameState,
        cardId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        castAs: CardDefinition? = null,
    ): Sequence<Pair<EntityId, GraveyardCardsHaveCastKeyword>> =
        reaching<GraveyardCardsHaveCastKeyword>(
            state, cardId, controllerId, cardRegistry, predicateEvaluator,
            filterOf = { it.filter }, yourTurnOnly = { it.duringYourTurnOnly }, castAs = castAs,
        ).filter { (_, grant) -> grant.keyword is K }
}

/** The ability this grant gives [cardDef], priced for the spell being cast ([grantedManaCost]); null when it has no price. */
internal fun GrantedKeywordAbility.abilityFor(state: GameState, cardDef: CardDefinition?, castAs: CardDefinition? = null): KeywordAbility? {
    if (!costIsManaCost) return ability
    val cost = state.grantedManaCost(entityId, cardDef, castAs) ?: return null
    return when (ability) {
        is KeywordAbility.Flashback -> ability.copy(cost = cost)
        is KeywordAbility.Harmonize -> ability.copy(cost = cost)
        is KeywordAbility.Escape -> ability.copy(cost = cost)
        else -> ability
    }
}
