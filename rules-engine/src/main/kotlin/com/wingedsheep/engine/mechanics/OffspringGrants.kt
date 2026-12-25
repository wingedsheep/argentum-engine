package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.event.GrantedKeywordAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.liveStaticAbilities
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantOffspringToOwnSpells
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Offspring granted to a spell as it is cast (CR 702.175, [GrantOffspringToOwnSpells] — Zinnia,
 * Valley's Voice).
 *
 * The grant joins the spell's printed optional additional costs as one more
 * [KeywordAbility.OptionalAdditionalCost], declared under [ChoiceSlot.OFFSPRING] so it is paid
 * separately from any printed offspring or kicker (CR 702.175b). Every stage that offers or charges
 * an optional cost — the cast enumerators, the validator, the cost totaller — reads
 * [effectiveOptionalCosts], so the price offered is the price charged.
 */
object OffspringGrants {

    /**
     * The offspring grants live for spells [casterId] casts: every [GrantOffspringToOwnSpells] on a
     * battlefield permanent the caster controls, a `staticAbility { condition = … }` one only while
     * its condition holds. A granter that has lost all its abilities, or is face down, grants
     * nothing. Computed once per enumeration pass and matched per spell by [effectiveOptionalCosts].
     */
    fun grants(
        state: GameState,
        casterId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): List<GrantOffspringToOwnSpells> {
        val projected = state.projectedState
        return buildList {
            for (granterId in state.controlledBattlefield(casterId)) {
                val granter = state.getEntity(granterId) ?: continue
                if (granter.has<FaceDownComponent>() || projected.hasLostAllAbilities(granterId)) continue
                val def = granter.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: continue
                for (ability in def.liveStaticAbilities(state, granterId)) {
                    when (ability) {
                        is GrantOffspringToOwnSpells -> add(ability)
                        is ConditionalStaticAbility -> {
                            val inner = ability.ability as? GrantOffspringToOwnSpells ?: continue
                            val context = EffectContext(sourceId = granterId, controllerId = casterId)
                            if (predicateEvaluator.conditions.evaluate(state, ability.condition, context)) add(inner)
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    /**
     * Every optional additional cost [casterId] may declare while casting [cardId]: the card's
     * printed ones, in printed order, then one granted offspring at the first matching grant's cost
     * (a grant applies when its `spellFilter` matches the spell). [faceIndex] is the face being cast, if any. [grants] defaults to a fresh scan;
     * an enumerator looping over many cards passes the one it computed up front.
     */
    fun effectiveOptionalCosts(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition?,
        casterId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        faceIndex: Int? = null,
        grants: List<GrantOffspringToOwnSpells> = grants(state, casterId, cardRegistry, predicateEvaluator),
    ): List<KeywordAbility.OptionalAdditionalCost> {
        val printed = cardDef?.keywordAbilities?.filterIsInstance<KeywordAbility.OptionalAdditionalCost>().orEmpty()
            .map { cost ->
                // Memory Crystal reduces the buyback payment itself, never the base spell cost.
                val mana = cost.manaCost
                if (cost.declaredSlot != ChoiceSlot.BOUGHT_BACK || mana == null) return@map cost
                val crystals = state.getBattlefield().count {
                    state.projectedState.hasKeyword(it, AbilityFlag.REDUCE_BUYBACK_BY_TWO)
                }
                if (crystals == 0) cost else cost.copy(manaCost = mana.reduceGeneric(2 * crystals))
            }
        // Cast as one of its faces, the spell has only that face's type and mana cost.
        val spell = faceIndex?.let { cardDef?.cardFaces?.getOrNull(it) }
            ?.let { cardDef?.copy(typeLine = it.typeLine, manaCost = it.manaCost, cardFaces = emptyList()) } ?: cardDef
        // A granted replicate cost may be the spell’s mana cost or a fixed generic cost.
        val replicate = spell?.let {
            GrantedKeywordResolver(cardRegistry)
                .replicateCost(state, casterId, it, cardId)
        }
        val available = if (replicate == null) printed
            else printed + (KeywordAbility.replicate(replicate) as KeywordAbility.OptionalAdditionalCost)
        // Offspring only does anything on a permanent spell; granting it to an instant would let
        // the declared slot pick kicker-only effects, which key off any declared slot.
        if (grants.isEmpty() || spell?.typeLine?.isPermanent != true) return available
        val context = PredicateContext(controllerId = casterId)
        val grant = grants.firstOrNull {
            predicateEvaluator.matches(state, state.projectedState, cardId, it.spellFilter, context)
        } ?: return available
        return available + grantedKeyword(grant)
    }

    /**
     * Record the offspring the spell [cardId] gained "as you cast" it, paid for or not: an ability of
     * the spell and of the permanent it becomes (CR 400.7b). [castOrigin] is the state the cast began
     * in, so a granter sacrificed to pay for the spell still counts; [state] has the spell on the
     * stack, judged as it was cast.
     */
    fun recordGained(
        state: GameState,
        castOrigin: GameState,
        cardId: EntityId,
        casterId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): GameState {
        val context = PredicateContext(controllerId = casterId)
        val grant = grants(castOrigin, casterId, cardRegistry, predicateEvaluator).firstOrNull {
            predicateEvaluator.matches(state, state.projectedState, cardId, it.spellFilter, context)
        } ?: return state
        val type = state.getEntity(cardId)?.get<CardComponent>()?.typeLine
        if (type?.isPermanent != true) return state
        return state.copy(
            grantedKeywordAbilities = state.grantedKeywordAbilities +
                GrantedKeywordAbility(cardId, grantedKeyword(grant), Duration.Permanent, timestamp = state.timestamp)
        )
    }

    private fun grantedKeyword(grant: GrantOffspringToOwnSpells): KeywordAbility.OptionalAdditionalCost =
        KeywordAbility.OptionalAdditionalCost(
            manaCost = grant.cost,
            displayPrefix = "Offspring",
            keyword = Keyword.OFFSPRING,
            declaredSlot = ChoiceSlot.OFFSPRING,
        )
}
