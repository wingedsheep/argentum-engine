package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.mechanics.ControllerGrants
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CantBeTargetedByOpponentAbilitiesComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * Shared enforcement for the "can't be the target of abilities from <card-type> sources" family
 * (Artifact Ward → [com.wingedsheep.sdk.scripting.CantBeTargetedBySourceTypeAbilities]).
 *
 * The restriction is projected onto the affected creature as a keyword whose name encodes the
 * source card type — mirroring the `PROTECTION_FROM_CARDTYPE_<TYPE>` idiom — so a single check
 * generalizes over any source card type (artifact, enchantment, …). It is consulted from both
 * [TargetFinder] (legal-target enumeration) and `StackResolver` (resolution-time fizzle check);
 * keeping the keyword name and source-type resolution here avoids the two drifting apart.
 *
 * The base form is NOT controller-gated — it keys off the ability's source (CR 113.7) by card type,
 * not its controller: a matching source can't target the warded creature even if the same player
 * controls both. The opponents-only form (Species 8472, its own keyword from [opponentKeyword])
 * additionally requires the ability's controller to be an opponent of the target's controller, read
 * the way hexproof is. Both only block abilities, never spells.
 */
object SourceTypeTargeting {

    /** The projected keyword granted to creatures warded against [cardTypeName] sources' abilities. */
    fun keyword(cardTypeName: String): String =
        "CANT_BE_TARGETED_BY_CARDTYPE_${cardTypeName.uppercase()}_SOURCE_ABILITIES"

    /** The projected keyword for the opponents-only form: sources the target's controller's opponents control. */
    fun opponentKeyword(cardTypeName: String): String =
        "CANT_BE_TARGETED_BY_OPPONENT_CARDTYPE_${cardTypeName.uppercase()}_SOURCE_ABILITIES"

    /**
     * The source's card types — projected types for permanents on the battlefield, falling back to
     * the printed card types for spell/ability sources not present in the projection (the same
     * resolution used for protection-from-card-type).
     */
    fun sourceCardTypes(state: GameState, sourceId: EntityId): Set<String> {
        val projectedTypes = state.projectedState.getTypes(sourceId)
        if (projectedTypes.isNotEmpty()) return projectedTypes
        return state.getEntity(sourceId)?.get<CardComponent>()
            ?.typeLine?.cardTypes?.map { it.name }?.toSet() ?: emptySet()
    }

    /**
     * True if [targetId] is warded against the ability of an artifact/enchantment/… source
     * [sourceId] controlled by [controllerId]. Returns false for spell sources, an unknown source, or when the source's card
     * type doesn't match any restriction the target carries.
     */
    fun cantBeTargetedBySourceTypeAbility(
        state: GameState,
        targetId: EntityId,
        sourceId: EntityId?,
        controllerId: EntityId,
        targetingSourceType: TargetingSourceType,
        lastKnownCardTypes: Set<String>? = null
    ): Boolean {
        if (targetingSourceType == TargetingSourceType.SPELL || sourceId == null) return false
        // An ANY-typed caller (a modal re-check) may still be validating a spell: read it off the source.
        if (targetingSourceType == TargetingSourceType.ANY && SourceKindProtection.isSpell(state, sourceId)) return false
        val projected = state.projectedState
        val byOpponent = projected.getController(targetId)?.let { state.isOpponentOf(controllerId, it) } ?: false
        return (lastKnownCardTypes ?: sourceCardTypes(state, sourceId)).any { type ->
            projected.hasKeyword(targetId, keyword(type)) ||
                (byOpponent && projected.hasKeyword(targetId, opponentKeyword(type)))
        }
    }

    /**
     * True if [targetId] "can't be the target of abilities your opponents control" (Shanna, Sisay's
     * Legacy) and [controllerId]'s object is such an ability. Spells, and the abilities of the
     * target's controller and their teammates, are unaffected. Read through [ControllerGrants] so a
     * gated form of the ability switches off with its condition.
     */
    fun cantBeTargetedByOpponentAbility(
        state: GameState,
        targetId: EntityId,
        sourceId: EntityId?,
        controllerId: EntityId,
        targetingSourceType: TargetingSourceType,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        if (targetingSourceType == TargetingSourceType.SPELL) return false
        if (targetingSourceType == TargetingSourceType.ANY && sourceId != null &&
            SourceKindProtection.isSpell(state, sourceId)) return false
        val targetController = state.projectedState.getController(targetId) ?: return false
        return state.isOpponentOf(controllerId, targetController) &&
            ControllerGrants.isActiveOn<CantBeTargetedByOpponentAbilitiesComponent>(
                state, targetId, predicateEvaluator = predicateEvaluator
            )
    }
}
