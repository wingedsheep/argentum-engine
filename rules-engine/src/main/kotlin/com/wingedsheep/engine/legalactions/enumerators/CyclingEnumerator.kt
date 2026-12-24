package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.mechanics.CyclingGrants
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom

/**
 * Enumerates cycling and typecycling actions for cards in hand.
 *
 * CastSpell actions for these cards are emitted by [CastSpellEnumerator]; when timing
 * prevents a cast, the client renders a greyed-out "Cast" entry alongside the cycle
 * option so the player always sees both choices.
 */
class CyclingEnumerator : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId
        if (context.cyclingPrevented) return result

        val hand = state.getHand(playerId)
        if (hand.isEmpty()) return result
        val handGrants = CyclingGrants.handGrants(state, playerId, context.cardRegistry, context.predicateEvaluator)
        // The {0} cost is optional. Paying the normal cost can itself matter, e.g. for an
        // ability paid by sacrificing a land. Keep the free offer first for automatic use.
        val paymentOptions by lazy(LazyThreadSafetyMode.NONE) {
            if (context.castPermissionUtils.hasFreeCycling(state, playerId)) listOf(false, true) else listOf(false)
        }
        for (cardId in hand) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            val cardDef = context.cardRegistry.getCard(cardComponent.name) ?: continue

            // Cycling is an activated ability of the card in hand (CR 702.29a), so an any-zone
            // "players can't activate abilities" (Yuriko, Blade of the Mighty) or a name lock on
            // "sources" (Pithing Needle) forbids it.
            if (context.castPermissionUtils.isActivationForbidden(state, cardId, playerId)) continue

            // Every typecycling ability is its own activated ability (Igneous Pouncer prints
            // swampcycling and mountaincycling; Homing Sliver grants slivercycling), so each gets its
            // own action.
            val typedCyclings = CyclingGrants.typecyclingOptions(
                state, cardId, cardDef, handGrants, context.predicateEvaluator
            )

            // Printed cycling plus any granted to this card in hand (Rhet-Tomb Mystic): one action
            // per distinct cost, since each is its own activated ability the player may choose.
            val plainOptions = CyclingGrants.plainCyclingOptions(
                state, cardId, cardDef, handGrants, context.predicateEvaluator
            )
            for ((plainCycling, grantedBy) in plainOptions) for (payPrintedCost in paymentOptions) {
                if (payPrintedCost && plainCycling.cost.isEmpty() && plainCycling.nonManaCost == null) continue
                // An `{X}` cycling cost (Webstrike Elite's "Cycling {X}{G}{G}") is affordable as
                // soon as its fixed part is payable — X = 0 is always a legal announcement (CR
                // 107.3a). Substituting X = 0 gives that baseline for both the check and the
                // auto-tap preview; the displayed cost string keeps the `{X}` so the player sees
                // the real cost, and hasXCost/maxAffordableX drive the client's X chooser.
                val hasXCost = plainCycling.cost.hasX
                val freeX = hasXCost && !payPrintedCost && paymentOptions.size > 1
                // Cycling is an activated ability (CR 702.29a), so an "abilities you activate"
                // reduction (Zirda) prices it — the same reduction the handler charges.
                // A free-cycling grant (New Perspectives) swaps in {0} as an alternative cost
                // before the reductions — for an {X} cost that's the X = 0 baseline.
                val baseCost = context.castPermissionUtils.applyActivatedAbilityCostReduction(
                    context.castPermissionUtils.cyclingBaseCost(plainCycling.cost, 0, state, playerId, payPrintedCost),
                    state, cardId, playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING
                )
                // "Cycling—Pay 2 life" / "Cycling—Sacrifice a land" (Street Wraith, Edge of Autumn),
                // waived along with the mana under a free-cycling grant.
                val nonManaCost = context.castPermissionUtils.cyclingNonManaCost(
                    plainCycling.nonManaCost, state, playerId, plainCycling.cost, payPrintedCost
                )
                val sacrificeTargets = (nonManaCost as? CostAtom.Sacrifice)?.let {
                    context.costUtils.findAbilitySacrificeTargets(state, playerId, it.filter, sourceId = cardId)
                }.orEmpty()
                val canAfford = canPayNonMana(context, cardId, nonManaCost, sacrificeTargets) &&
                    context.manaSolver.canPay(state, playerId, baseCost, precomputedSources = context.availableManaSources)
                val autoTapPreview = if (context.skipAutoTapPreview || (nonManaCost != null && baseCost.isEmpty())) null else {
                    context.manaSolver.solve(state, playerId, baseCost, precomputedSources = context.availableManaSources)
                        ?.sources?.map { it.entityId }
                }
                val maxAffordableX = if (hasXCost) {
                    val available = context.manaSolver.getAvailableManaCount(state, playerId, context.availableManaSources)
                    // X > 0 pays the printed cost (the {0} alternative fixes X at 0), so the
                    // ceiling is measured against the printed cost's fixed part.
                    val printedFixed = context.castPermissionUtils.applyActivatedAbilityCostReduction(
                        plainCycling.cost.withXAs(0), state, cardId, playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING
                    )
                    ((available - printedFixed.cmc).coerceAtLeast(0)) / plainCycling.cost.xCount.coerceAtLeast(1)
                } else null
                result.add(
                    LegalAction(
                        actionType = "CycleCard",
                        description = "Cycle ${cardComponent.name}",
                        action = CycleCard(
                            playerId, cardId, grantedBy = grantedBy, payPrintedCost = payPrintedCost,
                            xValue = if (freeX) 0 else null,
                        ),
                        affordable = canAfford,
                        hasXCost = hasXCost && !freeX,
                        maxAffordableX = maxAffordableX,
                        // A free cycle (New Perspectives) prints as an empty cost; surface "{0}".
                        // With a non-mana cost and no mana owed there is no mana price to show.
                        manaCostString = when {
                            freeX -> baseCost.toString().ifEmpty { "{0}" }
                            hasXCost -> plainCycling.cost.toString()
                            nonManaCost != null && baseCost.isEmpty() -> null
                            else -> baseCost.toString().ifEmpty { "{0}" }
                        },
                        additionalCostInfo = nonManaCost?.let { costInfo(it, sacrificeTargets) },
                        autoTapPreview = autoTapPreview
                    )
                )
            }

            for ((typedCycling, grantedBy, variantIndex) in typedCyclings) for (payPrintedCost in paymentOptions) {
                if (payPrintedCost && typedCycling.cost.isEmpty()) continue
                val cost = context.castPermissionUtils.applyActivatedAbilityCostReduction(
                    context.castPermissionUtils.cyclingBaseCost(typedCycling.cost, null, state, playerId, payPrintedCost),
                    state, cardId, playerId, abilityKeyword = com.wingedsheep.sdk.core.Keyword.CYCLING
                )
                val description = "${typedCycling.displayPrefix} ${cardComponent.name}"
                // Drought charges Swamps for the black symbols of a typecycling cost too.
                val nonManaCost = context.castPermissionUtils.cyclingNonManaCost(null, state, playerId, typedCycling.cost)
                val sacrificeTargets = (nonManaCost as? CostAtom.Sacrifice)?.let {
                    context.costUtils.findAbilitySacrificeTargets(state, playerId, it.filter, sourceId = cardId)
                }.orEmpty()
                val canAfford = canPayNonMana(context, cardId, nonManaCost, sacrificeTargets) &&
                    context.manaSolver.canPay(state, playerId, cost, precomputedSources = context.availableManaSources)
                val autoTapPreview = if (context.skipAutoTapPreview) null else {
                    context.manaSolver.solve(state, playerId, cost, precomputedSources = context.availableManaSources)
                        ?.sources?.map { it.entityId }
                }
                result.add(
                    LegalAction(
                        actionType = "TypecycleCard",
                        description = description,
                        action = TypecycleCard(
                            playerId, cardId, variantIndex = variantIndex, grantedBy = grantedBy,
                            payPrintedCost = payPrintedCost,
                        ),
                        affordable = canAfford,
                        manaCostString = cost.toString().ifEmpty { "{0}" },
                        additionalCostInfo = nonManaCost?.let { costInfo(it, sacrificeTargets) },
                        autoTapPreview = autoTapPreview
                    )
                )
            }
        }

        return result
    }

    private fun canPayNonMana(
        context: EnumerationContext,
        cardId: EntityId,
        cost: CostAtom?,
        sacrificeTargets: List<EntityId>
    ): Boolean = when (cost) {
        null -> true
        is CostAtom.PayLife -> CostAtomAmounts.canPayLife(
            context.state, context.playerId,
            CostAtomAmounts.life(context.state, cost, context.playerId, context.predicateEvaluator, cardId),
            LifePaymentPurpose.ACTIVATE_ABILITY
        )
        is CostAtom.Sacrifice -> sacrificeTargets.size >= cost.count
        else -> false
    }

    private fun costInfo(cost: CostAtom, sacrificeTargets: List<EntityId>): AdditionalCostData {
        val description = cost.description.replaceFirstChar { it.uppercase() }
        return if (cost is CostAtom.Sacrifice) AdditionalCostData(
            description = description,
            costType = "SacrificePermanent",
            validSacrificeTargets = sacrificeTargets,
            sacrificeCount = cost.count
        ) else AdditionalCostData(description = description, costType = "PayLife")
    }
}
