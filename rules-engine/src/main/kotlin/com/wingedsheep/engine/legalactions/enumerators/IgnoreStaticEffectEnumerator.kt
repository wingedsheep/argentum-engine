package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.event.canTakePlayerActionAtPriority
import com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.identity.CardComponent

/**
 * Enumerates the CR 116.2d special action: pay a static ability's opt-out cost to ignore that
 * permanent's effect until end of turn (Leonin Arbiter's {2}). A sacrifice (Volrath's Curse) is one
 * offer whose permanent the player picks as the cost; the action names a legal one by default.
 *
 * One offer per battlefield permanent whose prohibition binds the player and that they haven't
 * paid for yet this turn ([StaticEffectOptOuts.ignoreCost] answers both), any time they have
 * priority. Like the companion action, it is listed even when the cost can't be paid, marked
 * unaffordable.
 */
class IgnoreStaticEffectEnumerator : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val state = context.state
        val playerId = context.playerId
        if (state.pendingDecision != null || !canTakePlayerActionAtPriority(state, playerId)) return emptyList()
        val result = mutableListOf<LegalAction>()
        // Every permanent, not only the player's own: an opponent's Leonin Arbiter binds them too.
        for (sourceId in state.getBattlefield()) {
            val name = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: continue
            val sacrifices = StaticEffectOptOuts.sacrificeOptions(state, playerId, sourceId, context.cardRegistry, context.conditionEvaluator)
            if (sacrifices.isNotEmpty()) {
                result += LegalAction(
                    actionType = "IgnoreStaticEffect",
                    description = "Sacrifice a permanent: ignore $name's effect this turn",
                    action = IgnoreStaticEffect(playerId, sourceId, sacrificeId = sacrifices.first()),
                    additionalCostInfo = AdditionalCostData(
                        description = "Sacrifice a permanent",
                        costType = "SacrificePermanent",
                        validSacrificeTargets = sacrifices,
                    )
                )
            }
            val cost = StaticEffectOptOuts.ignoreCost(state, playerId, sourceId) ?: continue
            val affordable = context.manaSolver.canPay(
                state, playerId, cost, precomputedSources = context.availableManaSources
            )
            val autoTapPreview = if (context.skipAutoTapPreview || !affordable) null else {
                context.manaSolver.solve(
                    state, playerId, cost, precomputedSources = context.availableManaSources
                )?.sources?.map { it.entityId }
            }
            result += LegalAction(
                actionType = "IgnoreStaticEffect",
                description = if (StaticEffectOptOuts.auraEndCost(state, playerId, sourceId) != null) {
                    "Pay $cost to end $name's Aura effect"
                } else "Pay $cost: ignore $name's effect this turn",
                action = IgnoreStaticEffect(playerId, sourceId),
                affordable = affordable,
                manaCostString = cost.toString(),
                autoTapPreview = autoTapPreview
            )
        }
        return result
    }
}
