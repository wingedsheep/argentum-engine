package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.CounterThresholds
import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.evaluation.SuspendedCards
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Paying a plain selection cost — tap, sacrifice, discard, bounce, reveal N of something — the way
 * the AI would: with the candidates worth least to the payer.
 *
 * The engine never picks these for the activator; an action that names nothing is refused. The
 * [Strategist] fills them for its own plays, and the opponent models that play an opponent's
 * abilities out ([CombatResponses], [CrackBackStress]) fill them the same way — without it,
 * "Tap two untapped artifacts you control: put two +1/+1 counters on this creature" was offered,
 * refused, and never seen as the defender's answer.
 */
internal object SelectionCostPayment {

    /**
     * [gameAction] with [offer]'s selection costs paid, when every one of them is a plain
     * selection; unchanged otherwise, or when [offer] carries none. For callers with no
     * cost-specific pickers of their own.
     */
    fun withPlainCosts(
        state: GameState,
        offer: LegalAction,
        gameAction: GameAction,
        intents: IntentCatalog = IntentCatalog.NONE,
    ): GameAction {
        val info = offer.additionalCostInfo ?: return gameAction
        val (existing, payerId) = when (gameAction) {
            is CastSpell -> (gameAction.additionalCostPayment ?: AdditionalCostPayment()) to gameAction.playerId
            is ActivateAbility -> (gameAction.costPayment ?: AdditionalCostPayment()) to gameAction.playerId
            is CycleCard -> (gameAction.costPayment ?: AdditionalCostPayment()) to gameAction.playerId
            is IgnoreStaticEffect -> AdditionalCostPayment() to gameAction.playerId
            else -> return gameAction
        }
        val order = CandidateOrder(
            state, payerId, intents, discardsByManaValue(state, gameAction, intents),
            tapsForPayoff(state, gameAction, intents),
        )
        val xValue = (gameAction as? CastSpell)?.xValue ?: (gameAction as? ActivateAbility)?.xValue ?: 0
        val primary = thresholdTap(state, gameAction, info, existing, order, intents)
            ?: plain(info, existing, order, xValue) ?: return gameAction
        val payment = info.alsoRequired.fold(primary) { acc, extra -> plain(extra, acc, order, xValue, alongside = true) ?: acc }
        return when (gameAction) {
            is CastSpell -> gameAction.copy(additionalCostPayment = payment)
            is ActivateAbility -> gameAction.copy(costPayment = payment)
            is CycleCard -> gameAction.copy(costPayment = payment)
            is IgnoreStaticEffect -> gameAction.copy(
                sacrificeId = payment.sacrificedPermanents.firstOrNull(), exiledCards = payment.exiledCards,
            )
            else -> gameAction
        }
    }

    /**
     * The creature Station taps (CR 702.184a: charge counters equal to the tapped creature's
     * power), when the source reads its charge by thresholds alone ([CounterThresholds]); null for
     * every other cost, which keeps "take the cheapest".
     *
     * Cheapest-first is the wrong order here, because the payment is also the payoff. The cheapest
     * creature whose power alone reaches the next threshold if there is one, so a 5/5 stays up
     * when a 2/2 would do; otherwise the largest power on offer, cheapest among equals, so the
     * threshold takes as few taps as it can. A Warmaker Gunship six short with a 1/4, a 5/1 and a
     * stationed 4/3 flyer beside it used to take the 1/4 first — onto whichever ship was listed
     * first — and then needed the flyer as well.
     *
     * Power is read as it stands; "station using toughness" (CR 702.184c) is not, so beside a
     * Tapestry Warden this under-reads a high-toughness creature. It then taps one creature more
     * than it needed, which is the old behaviour.
     */
    fun thresholdTap(
        state: GameState,
        gameAction: GameAction,
        info: AdditionalCostData,
        existing: AdditionalCostPayment,
        cheapestFirst: CandidateOrder,
        intents: IntentCatalog,
    ): AdditionalCostPayment? {
        if (info.costType != "TapPermanents" || info.tapCount != 1 || info.validTapTargets.size < 2) return null
        val activation = gameAction as? ActivateAbility ?: return null
        val name = state.getEntity(activation.sourceId)?.get<CardComponent>()?.name ?: return null
        val ability = intents.activatedAbility(name, activation.abilityId) ?: return null
        if (!CounterThresholds.chargesByTappedPower(ability)) return null
        val shortfall = CounterThresholds.shortfall(state, gameAction, intents) ?: return null
        if (shortfall.toNext <= 0) return null
        val projected = state.projectedState
        val ranked = cheapestFirst.permanents(info.validTapTargets).map { it to (projected.getPower(it) ?: 0) }
        val pick = ranked.firstOrNull { (_, power) -> power >= shortfall.toNext }
            ?: ranked.maxByOrNull { (_, power) -> power }
            ?: return null
        return existing.copy(tappedPermanents = listOf(pick.first))
    }

    /**
     * The payment for a plain selection cost, merged into [existing]; null for a cost kind that
     * needs more than "take the N cheapest".
     *
     * Costs that give something up — sacrifice, discard, bounce, tap — are paid with the candidates
     * worth least to the payer, via [CandidateOrder]. They used to take the first N legal
     * candidates in enumeration order, so Tar Pitcher ("{T}, Sacrifice a Goblin") sacrificed a 2/3
     * flyer to ping a recursive 1/1 when it could have sacrificed itself (2026-10-12 logs, 2p game
     * 1 T18). The source is ranked like any other candidate when the enumerator lists it. Because
     * this runs before the action is simulated, the activation's own worth is then judged against
     * the cheapest price rather than an arbitrary one.
     */
    fun plain(
        info: AdditionalCostData,
        existing: AdditionalCostPayment,
        cheapestFirst: CandidateOrder,
        xValue: Int,
        alongside: Boolean = false,
    ): AdditionalCostPayment? = selection(info, existing, cheapestFirst, xValue, alongside)
        ?.let { withCounterRemovals(info, it, cheapestFirst, xValue) }

    /**
     * "Remove three counters from among creatures you control" (Lieutenant Commander Data): the
     * fixed total, riding on whichever payload carries it. Counters whose loss is a gain go first:
     * -1/-1 counters, then time counters on suspended cards, which bring their free casts closer
     * (Rift Elemental), the card that gains most by it first. The rest come off the least valuable permanents first, so the counters
     * that are given up are the cheapest ones. For a single-object payment, pick a source that
     * can supply the whole amount before selecting individual kinds.
     */
    private fun withCounterRemovals(
        info: AdditionalCostData,
        payment: AdditionalCostPayment,
        cheapestFirst: CandidateOrder,
        xValue: Int,
    ): AdditionalCostPayment {
        val total = info.distributedCounterRemovalTotal.takeIf { it > 0 || info.costType != "RemoveCounters" } ?: xValue
        if (total <= 0 || payment.distributedCounterRemovals.isNotEmpty()) return payment
        val byId = info.counterRemovalCreatures.associateBy { it.entityId }
        val order = cheapestFirst.permanents(byId.keys.toList())
        val pool = order.flatMap { id ->
            byId.getValue(id).availableCountersByType.entries.map { (type, count) -> Triple(id, type, count) }
        }.sortedWith(
            compareBy<Triple<EntityId, String, Int>> { (id, type, _) ->
                when {
                    type == CounterType.MINUS_ONE_MINUS_ONE.printed -> 0
                    type == CounterType.TIME.printed && cheapestFirst.isSuspended(id) -> 1
                    else -> 2
                }
            }.thenByDescending { (id, type, _) ->
                if (type == CounterType.TIME.printed) cheapestFirst.suspendedGain(id) else 0.0
            }
        )
        val source = if (info.counterRemovalSingleObject) {
            pool.firstOrNull { byId.getValue(it.first).availableCounters >= total }?.first ?: return payment
        } else null
        var remaining = total
        val removals = mutableListOf<DistributedCounterRemoval>()
        for ((id, type, available) in pool) {
            if (source != null && id != source) continue
            if (remaining == 0) break
            val take = minOf(remaining, available)
            removals += DistributedCounterRemoval(id, type, take)
            remaining -= take
        }
        return if (remaining == 0) payment.copy(distributedCounterRemovals = removals) else payment
    }

    private fun selection(
        info: AdditionalCostData,
        existing: AdditionalCostPayment,
        cheapestFirst: CandidateOrder,
        xValue: Int,
        alongside: Boolean,
    ): AdditionalCostPayment? {
        // A further picker of the same cast ([alongside]) adds to the list the ones before it filled
        // — escape's exile beside a printed one, a forage Food beside "sacrifice a creature" — and
        // never names what they took. The first picker fills its list afresh, so paying an offer
        // again doesn't pay it twice.
        fun add(current: List<EntityId>, pick: (Set<EntityId>) -> List<EntityId>): List<EntityId> =
            if (alongside) current + pick(current.toSet()) else pick(emptySet())
        return when (info.costType) {
        "RemoveCounters" -> existing
        "Blight" -> existing.copy(blightTargets = info.validBlightTargets.take(1))
        // "Put a -1/-1 counter on a creature you control" (Lethal Sting): the cheapest creature takes it.
        "PutCounters" -> existing.copy(
            counterPlacementTargets = cheapestFirst.permanents(info.validCounterPlacementTargets).take(1)
        )
        "Behold" -> existing.copy(beheldCards = add(existing.beheldCards) { (info.validBeholdTargets - it).take(info.beholdCount) })
        // "Reveal an Elemental card from your hand" (Flamekin Bladewhirl): the cards stay in hand.
        "RevealCard" -> existing.copy(revealedCards = add(existing.revealedCards) { (info.validRevealTargets - it).take(info.revealCount) })
        "TapPermanents" -> existing.copy(
            tappedPermanents = add(existing.tappedPermanents) { cheapestFirst.permanents(info.validTapTargets - it).take(info.tapCount) }
        )
        // "Discard X cards" (Nahiri's Wrath): exactly the cast's announced X.
        "DiscardCard" -> existing.copy(
            discardedCards = add(existing.discardedCards) {
                discards(
                    cheapestFirst.state, info, cheapestFirst.cardsInHand(info.validDiscardTargets - it),
                    if (info.countIsX) xValue else info.discardCount
                )
            }
        )
        "SacrificePermanent" -> existing.copy(
            sacrificedPermanents = add(existing.sacrificedPermanents) {
                cheapestFirst.permanents(info.validSacrificeTargets - it).take(info.sacrificeCount)
            }
        )
        "BouncePermanent" -> existing.copy(
            bouncedPermanents = add(existing.bouncedPermanents) { cheapestFirst.permanents(info.validBounceTargets - it).take(if (info.countIsX) xValue else info.bounceCount) }
        )
        "ExileFromGraveyard" -> existing.copy(
            exiledCards = add(existing.exiledCards) {
                val cards = info.validExileTargets - it
                if (alongside || info.alsoRequired.isNotEmpty()) cards.take(info.exileMinCount)
                else cheapestFirst.exileFromGraveyard(cards, info.exileMinCount)
            }
        )
        // "Tap any number of untapped creatures you control": every candidate when the spell scales
        // with the count (Burn at the Stake's three damage per creature tapped), else only the floor.
        "TapVariable" -> {
            val ranked = cheapestFirst.permanents(info.validTapTargets)
            existing.copy(variableCostPermanents = if (cheapestFirst.tapsForPayoff) ranked else ranked.take(info.tapCount))
        }
        // "Sacrifice any number of …": only the floor, so a zero-floor cost sacrifices nothing.
        // "Sacrifice X creatures": exactly the cast's announced X.
        "SacrificeVariable" -> existing.copy(
            variableCostPermanents = cheapestFirst.permanents(info.validSacrificeTargets)
                .take(if (info.countIsX) xValue else info.sacrificeCount)
        )
        else -> null
        }
    }

    /**
     * Whether [gameAction] casts a spell whose damage is "the total mana value of the discarded
     * cards" (Nahiri's Wrath) — then its discard cost is the fuel, and the cards worth the most
     * mana value are the ones to discard, not the ones worth least in hand.
     */
    fun discardsByManaValue(state: GameState, gameAction: GameAction, intents: IntentCatalog): Boolean =
        dealsDamageReading(state, gameAction, intents, ContextPropertyKey.DISCARDED_AS_COST_TOTAL_MANA_VALUE)

    /**
     * Whether [gameAction] casts a spell whose damage is "the number of creatures tapped this way"
     * (Burn at the Stake) — then every untapped creature is fuel for its "tap any number" cost.
     */
    fun tapsForPayoff(state: GameState, gameAction: GameAction, intents: IntentCatalog): Boolean =
        dealsDamageReading(state, gameAction, intents, ContextPropertyKey.TAPPED_AS_COST_COUNT)

    private fun dealsDamageReading(
        state: GameState,
        gameAction: GameAction,
        intents: IntentCatalog,
        key: ContextPropertyKey,
    ): Boolean {
        val cast = gameAction as? CastSpell ?: return false
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return false
        val effect = intents.definition(name)?.script?.spellEffect ?: return false
        return dealsDamageReading(effect, key)
    }

    private fun dealsDamageReading(effect: Effect, key: ContextPropertyKey): Boolean = EffectWalker.leaves(effect).any { leaf ->
        when (leaf) {
            is ForEachEffect -> dealsDamageReading(leaf.body, key)
            is DealDamageEffect -> reads(leaf.amount, key)
            else -> false
        }
    }

    private fun reads(amount: DynamicAmount, key: ContextPropertyKey): Boolean = when (amount) {
        is DynamicAmount.ContextProperty -> amount.key == key
        is DynamicAmount.Add -> reads(amount.left, key) || reads(amount.right, key)
        is DynamicAmount.Multiply -> reads(amount.amount, key)
        else -> false
    }

    /**
     * The first [count] of [ranked] (best fodder first), honouring a same-name discard ("discard two
     * nonland cards with the same name", Sphinx of the Chimes): then the cards come from the one name
     * group whose best member ranks earliest, since a mixed-name payment is refused.
     */
    fun discards(state: GameState, info: AdditionalCostData, ranked: List<EntityId>, count: Int): List<EntityId> {
        if (info.discardDistinctNames) {
            return ranked.distinctBy { state.getEntity(it)?.get<CardComponent>()?.name }.take(count)
        }
        if (!info.discardSameName) return ranked.take(count)
        val byName = ranked.groupBy { state.getEntity(it)?.get<CardComponent>()?.name }
        return byName.entries.firstOrNull { (name, ids) -> name != null && ids.size >= count }
            ?.value?.take(count) ?: ranked.take(count)
    }

    /**
     * Orders cost candidates least valuable first: permanents by [BoardPresence.permanentValue]
     * (the same price the craft-material pick and the sacrifice decision in [DecisionResponder]
     * use), cards in hand by [CardSelectionValue] (the discard decision's price). Stable, so equal
     * candidates keep the enumerator's order. The hand pricer is built lazily — most actions carry
     * no discard cost. With [discardsByManaValue] the hand goes highest mana value first instead,
     * least valuable among equals ([SelectionCostPayment.discardsByManaValue]).
     */
    class CandidateOrder(
        val state: GameState,
        private val payerId: EntityId?,
        private val intents: IntentCatalog,
        private val discardsByManaValue: Boolean = false,
        /** The spell scales with the creatures its "tap any number" cost taps ([tapsForPayoff]). */
        val tapsForPayoff: Boolean = false,
    ) {
        private companion object {
            /** More than the tapped/untapped gap between two lands, less than any real permanent is worth. */
            const val ABILITY_LAND_PREMIUM = 0.5
        }

        private val handValue by lazy { payerId?.let { CardSelectionValue.of(state, it, intents) } }

        fun permanents(candidates: List<EntityId>): List<EntityId> {
            if (candidates.size < 2) return candidates
            val projected = state.projectedState
            return candidates.sortedBy { id ->
                val card = state.getEntity(id)?.get<CardComponent>() ?: return@sortedBy 0.0
                BoardPresence.permanentValue(state, projected, id, card, intents) + landAbilityValue(card)
            }
        }

        /**
         * The evaluator prices every land alike, so without this "sacrifice a land" took a tapped
         * Treetop Village over an untapped Forest. A land that does more than make mana goes after
         * the ones that don't.
         */
        private fun landAbilityValue(card: CardComponent): Double {
            if (!card.isLand) return 0.0
            val abilities = intents.definition(card.name)?.script?.activatedAbilities ?: return 0.0
            return if (abilities.any { !it.isManaAbility }) ABILITY_LAND_PREMIUM else 0.0
        }

        private val suspendedCards by lazy { SuspendedCards(intents) }

        fun isSuspended(id: EntityId): Boolean = state.getEntity(id)?.has<SuspendedComponent>() == true

        /** What the payer gains from one time counter coming off their suspended card [id]; 0 if it isn't one. */
        fun suspendedGain(id: EntityId): Double =
            payerId?.let { suspendedCards.counterRemovalGain(state, state.projectedState, id, it) } ?: 0.0

        /**
         * Preserve graveyard abilities when spare cards can pay. Leave mixed-owner offers in their groups.
         * Cards already in exile ("put a card exiled with this into its owner's graveyard") go smallest
         * first: the big ones are what a reanimating pile (Shelob, Dread Weaver) is for, and what an
         * opponent would most like back in their graveyard. A face-down card is not peeked at.
         */
        fun exileFromGraveyard(candidates: List<EntityId>, count: Int): List<EntityId> {
            if (candidates.size > count && candidates.all { state.logicalZone(it)?.zoneType == Zone.EXILE }) {
                return if (candidates.any { state.getEntity(it)?.has<FaceDownComponent>() == true }) candidates.take(count)
                else candidates.sortedBy { state.getEntity(it)?.get<CardComponent>()?.manaValue ?: 0 }.take(count)
            }
            if (count == 0 || count >= candidates.size || !intents.isEnabled || payerId == null) return candidates.take(count)
            val (keep, spare) = candidates.partition { id ->
                val card = state.getEntity(id)?.get<CardComponent>()
                if (card == null || card.ownerId != payerId) return candidates.take(count)
                !state.projectedState.hasLostAbilitiesInGraveyard(id) &&
                    intents.definition(card.name)?.let(GraveyardSynergy::worksFromGraveyard) == true
            }
            return if (spare.size >= count) spare.take(count) else spare + keep.take(count - spare.size)
        }

        fun cardsInHand(candidates: List<EntityId>): List<EntityId> {
            if (candidates.size < 2) return candidates
            val value = handValue
            val manaValue = { id: EntityId -> state.getEntity(id)?.get<CardComponent>()?.manaValue ?: 0 }
            return when {
                discardsByManaValue && value != null ->
                    candidates.sortedWith(compareByDescending(manaValue).thenBy { value.score(it) })
                discardsByManaValue -> candidates.sortedByDescending(manaValue)
                value != null -> candidates.sortedBy { value.score(it) }
                else -> candidates
            }
        }
    }
}
