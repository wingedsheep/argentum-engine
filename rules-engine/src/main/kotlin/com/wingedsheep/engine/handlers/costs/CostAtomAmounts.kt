package com.wingedsheep.engine.handlers.costs

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * The one place a [DynamicAmount] carried by a **cost atom** is turned into a number.
 *
 * A cost is priced *before* anything resolves, so there is no resolving `EffectContext` yet, only
 * the half-announced spell or ability the cost belongs to. What that half-announcement carries is
 * the X the caster chose and the targets they announced (CR 601.2b–c, both settled before the total
 * cost is determined at 601.2f). The few amounts read off the payer's own state alone (a life cost's
 * commander-identity count or count of the payer's objects) go through
 * [com.wingedsheep.engine.handlers.DynamicAmountEvaluator] with a payer-only context. Everything
 * else evaluates to 0.
 *
 * Before this existed the same `Fixed` / `XValue` `when` was hand-written in six places, which is
 * why the seventh shape — Urgent Necropsy's "collect evidence X, where X is the total mana value of
 * the permanents this spell targets" — would otherwise have had to be added six times.
 *
 * **Zero means zero, not "unknown".** For a counted cost a zero requirement is trivially met; for a
 * summed one (collect evidence) exiling nothing legitimately satisfies a threshold of 0. Callers
 * that need to distinguish "cannot be priced yet" from "prices to 0" ask [dependsOnTargets] rather
 * than reading a sentinel out of the number.
 */
object CostAtomAmounts {

    /**
     * Evaluate [amount] for a cost being paid by the controller of the spell/ability it belongs to.
     *
     * @param xValue the X declared for this cast/activation (`CastSpell.xValue`,
     *   `CostPaymentChoices.xValue`), or null where the context has none.
     * @param targets the targets already announced for the object this cost is being paid for.
     *   Empty in every context that has no target list of its own — a resolution-time `PayCost`, a
     *   ward payment, an affordability probe run before targets are chosen. A target-derived amount
     *   then reads 0, which is why [dependsOnTargets] exists for the callers that must not treat
     *   that as the final price.
     * @param sourceId the spell the cost is paid for (`CastSpell.cardId`). Prices the "equal to its
     *   mana value" amount ([CostAtom.PayPlayerCounters.SOURCE_MANA_VALUE]); without one — every
     *   activated-ability site — that amount can't be priced and is **unpayable** ([UNPRICEABLE])
     *   rather than free.
     * @param payerId the player paying the cost. Prices the amounts read off the payer's own game
     *   state ([DynamicAmount.CommanderColorIdentityCount] — War Room's "the number of colors in your commanders'
     *   color identity"; a `DynamicAmounts.count` of the payer's objects — Hand of Vecna's "for each card in your
     *   hand"); without a payer, or without [predicateEvaluator], those are
     *   [UNPRICEABLE] rather than free.
     * @param predicateEvaluator the engine's evaluator graph, through whose
     *   [com.wingedsheep.engine.handlers.DynamicAmountEvaluator] a state-read amount is priced —
     *   so a cost and an effect reading the same amount always agree.
     */
    fun evaluate(
        state: GameState,
        amount: DynamicAmount,
        xValue: Int? = null,
        targets: List<ChosenTarget> = emptyList(),
        sourceId: EntityId? = null,
        payerId: EntityId? = null,
        predicateEvaluator: PredicateEvaluator? = null,
    ): Int = when (amount) {
        is DynamicAmount.Fixed -> amount.amount
        is DynamicAmount.XValue -> xValue ?: 0
        // "An amount equal to its mana value" (Amped Raptor). A card's mana value is intrinsic
        // (CR 202.3) — read off the base CardComponent like every other mana-value read; X counts
        // as 0 off the stack, and a spell cast "rather than paying its mana cost" has X = 0 anyway
        // (CR 107.3b).
        CostAtom.PayPlayerCounters.SOURCE_MANA_VALUE ->
            sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.manaValue } ?: UNPRICEABLE
        is DynamicAmount.ContextProperty -> when (amount.key) {
            ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE -> totalManaValueOf(state, targets)
            // Every other context key reads a trigger payload or a resolution pipeline, neither of
            // which exists while a cost is being priced.
            else -> 0
        }
        // Priced from the payer's commanders, through the same identity read an effect uses.
        // "The number of colors in your commanders' color identity" is undefined for a player with
        // no commander, and a cost referring to it is unpayable (CR 903.4f; War Room's ruling) —
        // unlike a colorless commander, which prices it at 0. A registry-free evaluator can't read
        // identity at all, so it can't price the cost either: unpayable, never free.
        is DynamicAmount.CommanderColorIdentityCount -> when {
            payerId == null || predicateEvaluator == null -> UNPRICEABLE
            !hasCommander(state, payerId) -> UNPRICEABLE
            else -> predicateEvaluator.commanderColorIdentity(state, payerId)?.size ?: UNPRICEABLE
        }
        // "Half your life, rounded up", of the life total the payer has now.
        is DynamicAmount.Divide -> {
            val divisor = CostAtom.PayLife.lifeFraction(amount)
            if (divisor == null || payerId == null) UNPRICEABLE
            else {
                val life = state.lifeTotal(payerId).coerceAtLeast(0)
                if (amount.roundUp) (life + divisor - 1) / divisor else life / divisor
            }
        }
        // A counter-scaled price is evaluated as the ability is activated, before its own
        // effects can change the counter total. A missing source cannot make the price free.
        is DynamicAmount.EntityProperty, is DynamicAmount.Multiply -> when {
            CostAtom.PayLife.sourceCounterPrice(amount) == null -> 0
            sourceId == null || state.getEntity(sourceId) == null || payerId == null || predicateEvaluator == null -> UNPRICEABLE
            else -> predicateEvaluator.amounts.evaluate(state, amount, EffectContext(sourceId = sourceId, controllerId = payerId))
        }
        // "1 life for each card in your hand" (Hand of Vecna) — a count of the payer's own objects,
        // read now through the same evaluator an effect uses, with the payer as "you" and the cost's
        // source as "this". Only `Player.You` counts are admitted into a cost (CostAtom.PayLife's
        // whitelist), so no other player binding is ever asked for.
        is DynamicAmount.Aggregate -> when {
            amount.aggregation != Aggregation.COUNT -> UNPRICEABLE
            payerId == null || predicateEvaluator == null -> UNPRICEABLE
            else -> predicateEvaluator.amounts.evaluate(state, amount, EffectContext(sourceId = sourceId, controllerId = payerId))
        }
        else -> 0
    }

    /**
     * Whether [playerId] can pay [amount] life for [purpose] — [GameState.canPayLife], except that
     * an [UNPRICEABLE] price (or a sum containing one) is never payable, whatever the life total.
     * Every life-cost affordability check goes through here, so the sentinel is never compared
     * against a life total as if it were a real price.
     */
    fun canPayLife(state: GameState, playerId: EntityId, amount: Int, purpose: LifePaymentPurpose): Boolean =
        amount < UNPRICEABLE && state.canPayLife(playerId, amount, purpose)

    private fun hasCommander(state: GameState, playerId: EntityId): Boolean =
        state.getEntity(playerId)?.get<CommanderRegistryComponent>()?.commanderIds?.isNotEmpty() == true

    /**
     * The life a [CostAtom.PayLife] asks [payerId] for right now — the one pricing of a life cost,
     * shared by the legal-action enumerators, the activation validator, the payment itself and
     * the mana solver, so "offered", "accepted" and "charged" can never disagree.
     */
    fun life(
        state: GameState,
        atom: CostAtom.PayLife,
        payerId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        sourceId: EntityId? = null,
    ): Int = evaluate(state, atom.amount, sourceId = sourceId, payerId = payerId, predicateEvaluator = predicateEvaluator)

    /**
     * The price of a source-dependent amount evaluated with no source to read. Large enough that no
     * player holds that many counters (so every affordability check fails closed), small enough that
     * summing a handful of them can't overflow.
     */
    const val UNPRICEABLE: Int = 1_000_000

    /**
     * Whether [amount] can only be priced once the object's targets are announced — the signal an
     * enumerator uses to publish a *deferred* cost rather than a wrong one, and an affordability
     * check uses to withhold judgement instead of failing closed on a price it hasn't got yet.
     */
    fun dependsOnTargets(amount: DynamicAmount): Boolean =
        amount is DynamicAmount.ContextProperty &&
            amount.key == ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE

    /**
     * Summed mana value of the objects among [targets] (CR 202.3).
     *
     * Players have no mana value and contribute nothing, so a mixed "target creature and target
     * player" requirement measures only the objects. Read off the base [CardComponent] like every
     * other mana-value read in the engine: mana value is intrinsic, so a permanent's projection has
     * nothing different to say, and a token (no mana cost) is worth 0. An entity the engine can't
     * read is worth 0, which keeps the price from silently inflating.
     */
    fun totalManaValueOf(state: GameState, targets: List<ChosenTarget>): Int =
        targets.sumOf { manaValueOf(state, it) }

    private fun manaValueOf(state: GameState, target: ChosenTarget): Int {
        val entityId: EntityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Card -> target.cardId
            is ChosenTarget.Spell -> target.spellEntityId
            is ChosenTarget.Player -> return 0
        }
        return ManaValues.of(state, entityId)
    }
}
