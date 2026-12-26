package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * "Put a card exiled with this artifact into its owner's graveyard: Counter target spell if it has
 * the same name as that card" (Jester's Scepter): the card paid decides whether the ability does
 * anything, so the target and the payment are one choice.
 *
 * The engine offers every exiled card and every target. [offers] keeps the pairs that work, one
 * offer per target with only its namesakes left to pay with, so target ranking, payment and scoring
 * run on them as on any other activation. A card the player may not look at is never matched: its
 * name is hidden from them, whatever the state says.
 */
internal class NamesakePayment(private val cardRegistry: CardRegistry, private val intents: IntentCatalog) {

    private val visibility by lazy {
        Visibility(cardRegistry, conditionEvaluator = PredicateEvaluator(cardRegistry).conditions)
    }

    /** The offers of [action] that pay with a namesake of their target (possibly none); null when it is no such ability. */
    fun offers(state: GameState, action: LegalAction, playerId: EntityId): List<LegalAction>? {
        val activation = action.action as? ActivateAbility ?: return null
        val info = action.additionalCostInfo?.takeIf { it.validExileTargets.isNotEmpty() && it.exileMinCount == 1 } ?: return null
        val name = state.getEntity(activation.sourceId)?.get<CardComponent>()?.name ?: return null
        val ability = intents.activatedAbility(name, activation.abilityId) ?: return null
        if (ability.targetRequirements.size != 1 || !needsNamesake(ability.effect)) return null

        val payable = info.validExileTargets.filterNot { visibility.isCardIdentityHiddenFrom(state, it, playerId) }
        val targets = action.targetRequirements?.singleOrNull()?.validTargets ?: action.validTargets ?: return null
        return targets.mapNotNull { target ->
            // A spell's name is that of the face it was cast as, and a face-down one has none.
            val spellName = state.getEntity(target)?.let { ObjectNames.of(it) } ?: return@mapNotNull null
            val namesakes = payable.filter { ObjectNames.share(spellName, state.getEntity(it)?.get<CardComponent>()?.name) }
            if (namesakes.isEmpty()) return@mapNotNull null
            action.copy(
                validTargets = action.validTargets?.let { listOf(target) },
                targetRequirements = action.targetRequirements?.map { it.copy(validTargets = listOf(target)) },
                additionalCostInfo = info.copy(validExileTargets = namesakes),
            )
        }
    }

    /** Whether all of [effect] waits on its target sharing a name with the card its cost put into a graveyard. */
    private fun needsNamesake(effect: Effect): Boolean {
        val gated = effect as? GatedEffect ?: return false
        if (gated.otherwise != null && EffectWalker.leaves(gated.otherwise!!).isNotEmpty()) return false
        val condition = (gated.gate as? Gate.WhenCondition)?.condition as? EntityMatches ?: return false
        return condition.filter.cardPredicates.any {
            it is CardPredicate.SharesNameWith && it.entity is EffectTarget.PutIntoGraveyardAsCost
        }
    }
}
