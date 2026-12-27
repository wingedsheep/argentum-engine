package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.mechanics.mana.ManaSourceRestrictedPayment
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.costs.CostAtom

/** A card's own alternative cost (CR 118.9), offered alike from hand and from every other zone. */
internal object SelfAlternativeCasts {

    class Offer(
        val cost: ManaCost,
        /** The generic mana in it, before the route let colored symbols be paid with any mana. */
        val generic: Int,
        /** The cost per number of different targets, when a modifier counts them. */
        val manaCostByTargetCount: Map<Int, String>?,
        val autoTapPreview: List<EntityId>?,
        val additionalCostInfo: AdditionalCostData?,
        /** Button text: the cost, plus whose mana pays it when the alternative restricts that. */
        val label: String,
        /** The most X can be when this cost itself contains {X} (Monastery Raid). Null when it doesn't. */
        val maxAffordableX: Int?,
    )

    /**
     * The alternative [spell] has now. "…rather than pay this spell's mana cost **if** <condition>"
     * (Blasphemous Edict) is gated here and again in `CastValidator`, so the permission can't
     * outlive the enumeration that offered it.
     */
    fun available(context: EnumerationContext, spell: CardDefinition, cardId: EntityId): SelfAlternativeCost? =
        spell.script.selfAlternativeCost?.takeIf { alternative ->
            alternative.condition?.let {
                context.conditionEvaluator.evaluate(context.state, it, EffectContext(sourceId = cardId, controllerId = context.playerId))
            } ?: true
        }

    /**
     * The state it is paid in. "Spend only mana produced by <sources> to cast it this way" (Security
     * Rhox) is judged inside the restricted view the handler pays in (`CastCostPayer`).
     */
    fun payingIn(context: EnumerationContext, alternative: SelfAlternativeCost, cardId: EntityId): GameState =
        alternative.manaSources?.let { sources ->
            ManaSourceRestrictedPayment.open(
                context.state, context.playerId, sources,
                EffectContext(sourceId = cardId, controllerId = context.playerId), context.predicateEvaluator,
            ).state
        } ?: context.state

    /** Its price for a cast from [fromZone] (null for the hand), after [permitted], the changes the route makes to it. */
    fun price(
        context: EnumerationContext,
        payingIn: GameState,
        spell: CardDefinition,
        cardId: EntityId,
        alternative: SelfAlternativeCost,
        additionalCostInfo: AdditionalCostData?,
        fromZone: Zone? = null,
        permitted: (ManaCost) -> ManaCost = { it },
    ): Offer {
        val listed = context.costCalculator.priceByTargets(
            context.state, spell, context.playerId, cardId, baseCost = alternative.manaCost,
            withTable = !context.skipAutoTapPreview, fromZone = fromZone,
        )
        val pricing = listed.adjusted(permitted)
        val cost = pricing.min
        return Offer(
            cost = cost,
            generic = listed.min.genericAmount,
            manaCostByTargetCount = pricing.byCountStrings(),
            autoTapPreview = if (context.skipAutoTapPreview) null else context.manaSolver.solve(
                payingIn, context.playerId, cost, spellContext = context.paymentFor(cardId), precomputedSources = context.availableManaSources,
            )?.sources?.map { it.entityId },
            additionalCostInfo = additionalCostInfo,
            // A free alternative whose non-mana half has no picker to show it ("pay 4 life",
            // "have an opponent gain 3 life") names that half instead of reading "{0}".
            label = alternative.manaSources?.let { "$cost, ${it.description} mana only" }
                ?: alternative.additionalCosts
                    .takeIf { it.isNotEmpty() && additionalCostInfo == null && cost.cmc == 0 && !cost.hasX }
                    ?.joinToString(", ") { it.description.replaceFirstChar { c -> c.lowercaseChar() } }
                // "…without paying its mana cost" (Qasali Ambusher, Once Upon a Time):
                // `ManaCost.ZERO` prints as nothing, so name it like any other free cast.
                ?: cost.toString().ifEmpty { "Free" },
            maxAffordableX = if (cost.hasX) maxAffordableX(context, payingIn, cardId, cost) else null,
        )
    }

    private fun maxAffordableX(context: EnumerationContext, payingIn: GameState, cardId: EntityId, cost: ManaCost): Int {
        val payment = context.paymentFor(cardId)?.copy(hasXInCost = true, costSymbols = cost.symbols.toSet())
        val available = context.manaSolver.getAvailableManaCount(
            payingIn, context.playerId, precomputedSources = context.availableManaSources, spellContext = payment,
        )
        return ((available - context.manaSolver.leastManaOwed(payingIn, context.playerId, cost)) / cost.xCount).coerceAtLeast(0)
    }
}

/**
 * Post-process: a card's own alternative cost "have **an opponent** gain N life" (Invigorate), or
 * the same as the splice cost of a card spliced onto it (Roar of Jukai),
 * makes the caster name the opponent as the cost is paid (CR 601.2h). With one opponent who can gain
 * life the cast stands as it is and the handler pays that opponent; with several, each
 * such cast is *replaced* by one twin per such opponent, pre-filling
 * [AdditionalCostPayment.lifeGainRecipient] — the gift pattern, so the pick needs no new client
 * prompt. Replaced rather than kept so no cast reaches the handler without a recipient.
 */
internal fun expandLifeGainRecipient(
    context: EnumerationContext,
    actions: List<LegalAction>
): List<LegalAction> {
    val state = context.state
    val out = mutableListOf<LegalAction>()
    for (la in actions) {
        val cs = la.action as? CastSpell
        if (cs == null || cs.additionalCostPayment?.lifeGainRecipient != null) {
            out.add(la)
            continue
        }
        val ownCosts = cs.takeIf { it.useAlternativeCost && it.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE }
            ?.let { state.getEntity(it.cardId)?.get<CardComponent>()?.name }
            ?.let { context.cardRegistry.getCard(it) }
            ?.script?.selfAlternativeCost?.additionalCosts.orEmpty()
        val spliceCosts = cs.splicedCardIds
            .mapNotNull { SpliceCasts.spliceOf(state, it, context.cardRegistry)?.additionalCost }
        val cost = (ownCosts + spliceCosts)
            .firstNotNullOfOrNull { (it as? AdditionalCost.OthersGainLife)?.takeIf { c -> !c.eachOtherPlayer } }
        val opponents = cost?.let {
            com.wingedsheep.engine.mechanics.cost.spell.OthersGainLifeCostKind.eligibleOpponents(state, cs.playerId)
        }
        if (opponents == null || opponents.size < 2) {
            out.add(la)
            continue
        }
        for (opponentId in opponents) {
            val opponentName = state.getEntity(opponentId)
                ?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name ?: "opponent"
            val payment = (cs.additionalCostPayment ?: AdditionalCostPayment.NONE).copy(lifeGainRecipient = opponentId)
            // The label names the cost only for a free alternative; a taxed one reads "({1})",
            // so the opponent is appended there rather than substituted.
            val generic = cost.description.replaceFirstChar { it.lowercaseChar() }
            val named = "have $opponentName gain ${cost.amount} life"
            out.add(la.copy(
                description = if (generic in la.description) la.description.replace(generic, named)
                    else "${la.description} ($named)",
                action = cs.copy(additionalCostPayment = payment)
            ))
        }
    }
    return out
}

/**
 * An alternative cost paid by exiling a card of mana value X from hand (the Shoals) sets X: one offer
 * per X that can be paid, each with the cards that pay for it. Null when [offer] isn't such a cast.
 */
internal fun expandExileDefinedX(context: EnumerationContext, offer: LegalAction): List<LegalAction>? {
    val state = context.state
    val cast = offer.action as? CastSpell ?: return null
    val info = offer.additionalCostInfo ?: return null
    if (cast.alternativeCostType != AlternativeCostType.SELF_ALTERNATIVE || cast.xValue != null || info.costType != "ExileFromHand") return null
    val definition = state.getEntity(cast.cardId)?.get<CardComponent>()?.name?.let(context.cardRegistry::getCard)
    val definedByExile = definition?.script?.selfAlternativeCost?.additionalCosts?.any {
        val atom = (it as? AdditionalCost.Atom)?.atom as? CostAtom.ExileFrom
        atom != null && TargetEnumerationUtils.filterUsesManaValueEqualsX(atom.filter)
    }
    if (definedByExile != true) return null
    return info.validExileTargets.groupBy { state.getEntity(it)?.get<CardComponent>()?.manaValue }.mapNotNull { (x, payers) ->
        if (x == null || payers.size < info.exileMinCount) null else offer.copy(
            description = "${offer.description} (X=$x)",
            action = cast.copy(xValue = x),
            additionalCostInfo = info.copy(validExileTargets = payers),
        )
    }
}
