package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCastKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Single source of truth for "does this card have flashback, and at what cost?" — used by every
 * flashback read site in the cast-from-graveyard enumerator, cast handler and zone resolver.
 *
 * Flashback (CR 702.34) can come from three sources, checked in priority order:
 *  1. **Printed** on the card ([KeywordAbility.Flashback] in the card's keyword abilities) —
 *     gated by its optional [KeywordAbility.Flashback.condition] when it has one.
 *  2. **Per-entity runtime grant** to a specific card (Archmage's Newt: "target instant or sorcery
 *     card in your graveyard gains flashback until end of turn").
 *  3. **Whole-graveyard group grant** from a battlefield static ([GraveyardCardsHaveCastKeyword],
 *     Iroh, Grand Lotus: "During your turn, each non-Lesson instant and sorcery card in your
 *     graveyard has flashback …"). This source is only consulted when the optional
 *     [controllerId] / [cardRegistry] / [predicateEvaluator] are supplied.
 *
 * Routing all call sites through here keeps the sources consistent so a granted flashback behaves
 * identically to a printed one (cost, exile on resolution). Mirrors [HarmonizeGrants].
 *
 * The group grant belongs to the controller whose graveyard contains the card. The stack
 * records which alternative cost was actually paid, even if a grant subsequently expires.
 */
object FlashbackGrants {

    /**
     * Each distinct flashback payment is a choice (CR 118.9a). A condition gates a printed
     * ability, but isn't part of the payment the player chooses. Judge group filters and
     * grants equal to mana cost for the face [castAs] when enumerating a split card.
     */
    fun availableFlashback(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition?,
        controllerId: EntityId? = null,
        cardRegistry: CardRegistry? = null,
        predicateEvaluator: PredicateEvaluator? = null,
        castAs: CardDefinition? = null,
    ): List<KeywordAbility.Flashback> = buildList<KeywordAbility.Flashback> {
        val projected = state.projectedState
        if (!projected.hasLostAbilitiesInGraveyard(cardId)) {
            for (ability in cardDef?.keywordAbilities.orEmpty()) {
                if (ability is KeywordAbility.Flashback &&
                    printedConditionHolds(state, cardId, ability, controllerId, predicateEvaluator)) {
                    add(if (ability.condition == null) ability else ability.copy(condition = null))
                }
            }
        }

        // Preserve the most recent individual grant as the default after printed flashback.
        for (grant in state.grantedKeywordAbilities.asReversed()) {
            if (grant.entityId == cardId && grant.ability is KeywordAbility.Flashback &&
                !projected.graveyardGrantLost(cardId, grant.timestamp)) {
                grant.abilityFor(state, cardDef, castAs)?.let { add(it as KeywordAbility.Flashback) }
            }
        }

        if (controllerId != null && cardRegistry != null && predicateEvaluator != null) {
            val grants = GraveyardCastGrants.castKeyword<GraveyardCastKeyword.Flashback>(
                state, cardId, controllerId, cardRegistry, predicateEvaluator, castAs,
            )
            for ((_, grant) in grants) {
                val cost = grant.cost ?: state.grantedManaCost(cardId, cardDef, castAs) ?: continue
                add(KeywordAbility.Flashback(cost))
            }
        }
    }.let { if (it.size < 2) it else it.distinct() }

    /** Unspecified actions retain the first option. A selected cost must still be available. */
    fun effectiveFlashback(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition?,
        controllerId: EntityId? = null,
        cardRegistry: CardRegistry? = null,
        predicateEvaluator: PredicateEvaluator? = null,
        selected: KeywordAbility.Flashback? = null,
    ): KeywordAbility.Flashback? {
        val available = availableFlashback(state, cardId, cardDef, controllerId, cardRegistry, predicateEvaluator)
        return if (selected == null) available.firstOrNull() else available.firstOrNull { it == selected }
    }

    /**
     * A printed flashback with no [KeywordAbility.Flashback.condition] always applies. A conditional
     * one (Viral Spawning: "As long as an opponent has three or more poison counters, this card has
     * flashback") applies only while its condition holds, evaluated with the card as the source and
     * the card's owner as "you". With no evaluator to check it, a
     * conditional flashback fails closed.
     */
    private fun printedConditionHolds(
        state: GameState,
        cardId: EntityId,
        printed: KeywordAbility.Flashback,
        controllerId: EntityId?,
        predicateEvaluator: PredicateEvaluator?,
    ): Boolean {
        val condition = printed.condition ?: return true
        val evaluator = predicateEvaluator ?: return false
        val you = state.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: controllerId ?: return false
        return evaluator.conditions.evaluate(state, condition, EffectContext(sourceId = cardId, controllerId = you))
    }
}
