package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.core.doesntUntapDuringUntapStep
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect
import com.wingedsheep.sdk.scripting.effects.PayManaCostEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * What a planeswalker on the battlefield is worth as an **ongoing engine**, and what loyalty damage
 * to it takes away — one primitive for every combat question about walkers, whichever side of the
 * table they are on.
 *
 * A walker is not a pile of counters: each turn it survives it fires an ability, so its worth is
 * roughly what those activations will still produce. Read off its printed loyalty abilities:
 *
 * - **A walker with a + ability** is a perpetual engine — it refuels itself and keeps acting for as
 *   long as nobody attacks it. It carries [ENGINE_VALUE] on top of its loyalty.
 * - **A walker whose every ability costs loyalty** (the empower-Jace token) is a fixed budget of
 *   activations; it is worth little beyond the loyalty it has left ([FUEL_VALUE]).
 * - **Its biggest ability in reach** — loyalty at least the largest minus it prints — is the next
 *   activation its controller most wants; a walker standing there carries [TOP_ABILITY_THREAT], and
 *   damage that knocks it back out of reach takes that away even when it does not kill.
 *
 * Killing a walker outright takes all of [value]; a hit that leaves it alive takes the loyalty it
 * removes plus, when it pushes the walker below its biggest ability, that ability's threat. The
 * units are the evaluator's board units (one loyalty counter is [LOYALTY_VALUE], as in
 * `BoardPresence.permanentValue`), so callers weigh them against life at the board-presence weight.
 *
 * Printed abilities only, like `IntentCatalog.loyaltyIsOnlyFuel`; without a registry (or for a
 * card it cannot read) a walker is assumed to be an engine — the dangerous reading.
 *
 * **Priced as engines** ([AiProfile.walkersPricedAsEngines]) — every function here that takes an
 * `engines` catalog reads the walker that way when it is non-null:
 *
 * - its loyalty abilities are the ones it has on the battlefield, granted ones included
 *   ([IntentCatalog.loyaltyAbilities]) — a Jace token under Way of the Pyromancer has a +1;
 * - a walker that refuels is worth at least [ENGINE_VALUE] beyond its loyalty on the board too, not
 *   the [ENGINE_BOARD_BASE] floor — an engine at one loyalty still fires every turn;
 * - its ultimate is a threat that grows as the + ability walks it there ([ultimateThreat]), not a
 *   flag that turns on only once the ultimate is already in reach;
 * - a walker that can only spend loyalty is worth [FUEL_LOYALTY_VALUE] a counter — the share of a
 *   card a counter buys when "−3: Draw a card" is the best it can do — and no top-ability threat,
 *   because its biggest minus is what its loyalty already prices.
 *
 * **The defending side** ([AiProfile.defendPlaneswalkers]) asks two more questions of it: what a
 * walker is worth on the board *before its controller acts again* ([boardValue], read by the
 * evaluator with [expectedDamage]), and what blocking an attacker aimed at it saves (`CombatAdvisor`
 * prices a block on a walker attacker by [damageValue]).
 */
object PlaneswalkerThreat {

    /** Board worth of a walker that refuels itself, beyond its loyalty. The evaluator's walker floor. */
    const val ENGINE_VALUE = 4.0

    /** Board worth of a walker that can only spend loyalty, beyond the loyalty it has left. */
    const val FUEL_VALUE = 1.0

    /** Board value of one loyalty counter — the evaluator's `LOYALTY_VALUE`. */
    const val LOYALTY_VALUE = 0.8

    /** The threat of a walker that can fire its biggest ability next turn. */
    const val TOP_ABILITY_THREAT = 2.0

    /**
     * Board value of one loyalty counter on a walker that can only spend loyalty, when priced as
     * engines: the empower-Jace token's best use of three counters is one card.
     */
    const val FUEL_LOYALTY_VALUE = 0.4

    /** Threat of a refuelling walker's ultimate in reach, per loyalty it costs (a −6 is 4.8). */
    const val ULTIMATE_VALUE_PER_LOYALTY = 0.8

    /**
     * The most an attack tax its payer can afford deters them: killing a planeswalker is often worth
     * a whole turn's mana, so a walker behind such a tax is never priced as safe.
     */
    const val MAX_PAYABLE_TAX_DETERRENCE = 0.75

    /** The shape of a walker's printed loyalty abilities. */
    data class Shape(
        /** Whether any printed loyalty ability adds loyalty (+N or +0 counts as refuelling). */
        val refuels: Boolean,
        /** The largest loyalty a printed minus ability costs; 0 when it prints none. */
        val topCost: Int,
        /** The most loyalty one activation adds (a +2 is 2); 0 when the best it has is +0 or nothing. */
        val climb: Int = 0,
    ) {
        /** Whether a walker at [loyalty] can fire its biggest minus ability. */
        fun topInReach(loyalty: Int): Boolean = topCost > 0 && loyalty >= topCost

        companion object {
            /** What an unreadable walker is assumed to be: an engine with nothing big in reach. */
            val UNKNOWN = Shape(refuels = true, topCost = 0)

            /** The shape of [abilities] (loyalty abilities only); [UNKNOWN] when there are none. */
            fun of(abilities: List<ActivatedAbility>): Shape {
                val loyalty = abilities.filter { it.isPlaneswalkerAbility }
                if (loyalty.isEmpty()) return UNKNOWN
                val costs = loyalty.mapNotNull { (it.cost as? AbilityCost.Loyalty)?.change }
                return Shape(
                    refuels = costs.any { it >= 0 },
                    topCost = costs.filter { it < 0 }.maxOfOrNull { -it } ?: 0,
                    climb = costs.filter { it > 0 }.maxOrNull() ?: 0,
                )
            }
        }
    }

    /** Loyalty counters on [walkerId]; 0 when it has none or is gone. */
    fun loyalty(state: GameState, walkerId: EntityId): Int =
        state.getEntity(walkerId)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    /**
     * The shape of [walkerId]'s loyalty abilities, [Shape.UNKNOWN] when it cannot be read: the
     * printed ones off [cardRegistry], or — given [engines] — every one it has where it stands,
     * granted ones included.
     */
    fun shape(state: GameState, walkerId: EntityId, cardRegistry: CardRegistry?, engines: IntentCatalog? = null): Shape {
        if (engines != null) return Shape.of(engines.loyaltyAbilities(state, walkerId))
        val name = state.getEntity(walkerId)?.get<CardComponent>()?.name ?: return Shape.UNKNOWN
        val definition = cardRegistry?.getCard(name) ?: return Shape.UNKNOWN
        return Shape.of(definition.script.activatedAbilities)
    }

    /**
     * The threat a walker of [shape] at [loyalty] carries in its biggest ability.
     *
     * Legacy: [TOP_ABILITY_THREAT] while that ability is in reach, nothing otherwise. Priced as
     * [engines]: a walker that can only spend loyalty carries none (its loyalty is already priced
     * as the activations it buys), and one that refuels carries its **ultimate** — worth
     * [ULTIMATE_VALUE_PER_LOYALTY] per loyalty it costs, at least [TOP_ABILITY_THREAT] — divided by
     * one plus the turns its best + ability still needs to walk it there. The Theorist (+1, −6) at
     * 5 is one turn out and carries half its ultimate; three damage puts it four turns out.
     */
    fun ultimateThreat(shape: Shape, loyalty: Int, engines: Boolean): Double {
        if (!engines) return if (shape.topInReach(loyalty)) TOP_ABILITY_THREAT else 0.0
        if (!shape.refuels || shape.topCost <= 0 || loyalty <= 0) return 0.0
        val full = maxOf(TOP_ABILITY_THREAT, shape.topCost * ULTIMATE_VALUE_PER_LOYALTY)
        if (shape.topInReach(loyalty)) return full
        if (shape.climb <= 0) return 0.0
        val turns = (shape.topCost - loyalty + shape.climb - 1) / shape.climb
        return full / (1 + turns)
    }

    /** Board value of one loyalty counter on a walker of [shape]. */
    private fun counterValue(shape: Shape, engines: Boolean): Double =
        if (engines && !shape.refuels) FUEL_LOYALTY_VALUE else LOYALTY_VALUE

    /** What removing [walkerId] from the battlefield takes away from its controller. */
    fun value(state: GameState, walkerId: EntityId, cardRegistry: CardRegistry?, engines: IntentCatalog? = null): Double {
        val shape = shape(state, walkerId, cardRegistry, engines)
        val loyalty = loyalty(state, walkerId)
        return (if (shape.refuels) ENGINE_VALUE else FUEL_VALUE) +
            loyalty * counterValue(shape, engines != null) +
            ultimateThreat(shape, loyalty, engines != null)
    }

    /**
     * What [damage] loyalty damage to [walkerId] takes away: all of [value] when it kills, otherwise
     * the counters it removes plus the [ultimateThreat] it takes off — legacy, [TOP_ABILITY_THREAT]
     * when it knocks the walker's biggest ability out of reach.
     */
    fun damageValue(
        state: GameState,
        walkerId: EntityId,
        damage: Int,
        cardRegistry: CardRegistry?,
        engines: IntentCatalog? = null,
    ): Double {
        if (damage <= 0) return 0.0
        val loyalty = loyalty(state, walkerId)
        if (damage >= loyalty) return value(state, walkerId, cardRegistry, engines)
        val shape = shape(state, walkerId, cardRegistry, engines)
        val priced = engines != null
        return damage * counterValue(shape, priced) +
            ultimateThreat(shape, loyalty, priced) - ultimateThreat(shape, loyalty - damage, priced)
    }

    /**
     * The evaluator's base for a walker that refuels, beyond its loyalty, when its card prior is
     * lower. 1.6 + 0.8 × 3 is the old flat 4.0 floor at a typical starting loyalty — so a fresh
     * engine is priced as before, and only a walker worn below it is priced lower than before.
     */
    const val ENGINE_BOARD_BASE = 1.6

    /**
     * What a walker is worth on the board — continuous in loyalty, so every counter gained or lost
     * moves the score — once [expectedDamage] has been taken off its loyalty.
     *
     * A walker that refuels is worth its card prior (what its abilities do) or [ENGINE_BOARD_BASE],
     * whichever is more; one that can only spend loyalty is worth [FUEL_VALUE] — its prior reads
     * "repeatable draw" off a −3 that fires once, which priced a one-loyalty Jace token like a
     * four-loyalty one. On top, [LOYALTY_VALUE] per counter it will still have. A walker the
     * damage kills is worth nothing: whatever it has left is about to be lost, which is what makes
     * spending it now ("use it or lose it") and blocking for it visible to the search.
     */
    fun boardValue(refuels: Boolean, prior: Double, loyalty: Int, expectedDamage: Int): Double {
        val left = loyalty - expectedDamage
        if (left <= 0) return 0.0
        return (if (refuels) maxOf(prior, ENGINE_BOARD_BASE) else FUEL_VALUE) + left * LOYALTY_VALUE
    }

    /**
     * [boardValue] priced as engines (see the class KDoc): a walker that refuels is worth its prior
     * or [ENGINE_VALUE], whichever is more, plus [LOYALTY_VALUE] a counter and its [ultimateThreat];
     * one that can only spend loyalty, [FUEL_VALUE] plus [FUEL_LOYALTY_VALUE] a counter. Still
     * nothing for a walker [expectedDamage] kills.
     */
    fun engineBoardValue(shape: Shape, prior: Double, loyalty: Int, expectedDamage: Int): Double {
        val left = loyalty - expectedDamage
        if (left <= 0) return 0.0
        val base = if (shape.refuels) maxOf(prior, ENGINE_VALUE) else FUEL_VALUE
        return base + left * counterValue(shape, engines = true) + ultimateThreat(shape, left, engines = true)
    }

    /**
     * Loyalty damage [controllerId]'s planeswalkers should expect before [controllerId] acts again:
     * on its own turn, what the strongest opposing side's next attack pushes through its blockers;
     * on anyone else's turn, nothing.
     *
     * Only the side whose turn it is has a next attack still to face: the other side's walkers are
     * facing *this* turn's attack, which the search plays out rather than predicts. The attackers
     * are every opposing creature that will untap for it — summoning sickness is gone by then — and
     * the blockers every untapped creature of ours that can block, chumps included
     * ([CombatMath.calculateDamageThroughOptimalBlocking]): a creature tapped to attack this turn is
     * no defence of a walker next turn, which is what lets the attack search see the walker it
     * leaves open. The whole push-through is charged to every walker on its own; whichever one the
     * attack picks, that is the damage it takes.
     */
    fun expectedDamage(state: GameState, projected: ProjectedState, controllerId: EntityId): Int =
        nextAttacks(state, projected, controllerId).maxOfOrNull { it.damage } ?: 0

    /** What one opposing side's next attack pushes through [expectedDamage]'s blockers. */
    private class NextAttack(val team: Collection<EntityId>, val damage: Int)

    private fun nextAttacks(state: GameState, projected: ProjectedState, controllerId: EntityId): List<NextAttack> {
        if (state.activePlayerId != controllerId) return emptyList()
        val sides = state.sidesFor(controllerId) ?: return emptyList()
        val blockers = sides.mine.flatMap { projected.getBattlefieldControlledBy(it) }.filter {
            projected.isCreature(it) && !projected.cantBlock(it) && state.getEntity(it)?.has<TappedComponent>() != true
        }
        return sides.opponents.map { team ->
            // A walker is attackable exactly when its controller is.
            val attackers = state.ableToAttack(team, listOf(controllerId)).flatMap { projected.getBattlefieldControlledBy(it) }.filter {
                projected.isCreature(it) && !projected.cantAttack(it) &&
                    Keyword.DEFENDER.name !in projected.getKeywords(it) &&
                    (state.getEntity(it)?.has<TappedComponent>() != true || !projected.doesntUntapDuringUntapStep(it))
            }
            NextAttack(
                team,
                if (attackers.isEmpty()) 0
                else CombatMath.calculateDamageThroughOptimalBlocking(state, projected, attackers, blockers),
            )
        }
    }

    /**
     * What [walkerId] is worth facing the next attack: [valueAfter] the damage it should expect
     * ([expectedDamage]), from the opposing side whose attack leaves the least of it.
     *
     * Under a tax on attacking it — "they may pay {2}. If they don't, creatures they control can't attack
     * Jaces you control this turn" (Jace, Multiverse Architect) — that side's attack is weighed by how
     * likely it is to come at all ([skipsTaxedAttack]). Without one, this is exactly
     * `valueAfter(expectedDamage(…))`.
     */
    fun valueFacingNextAttack(
        state: GameState,
        projected: ProjectedState,
        walkerId: EntityId,
        intents: IntentCatalog,
        valueAfter: (damage: Int) -> Double,
    ): Double {
        val controller = projected.getController(walkerId) ?: return valueAfter(0)
        val attacks = nextAttacks(state, projected, controller).filter { it.damage > 0 }
        if (attacks.isEmpty()) return valueAfter(0)
        val tax = attackTax(state, projected, walkerId, controller, intents)
        if (tax == 0) return valueAfter(attacks.maxOf { it.damage })
        return attacks.minOf { attack ->
            val skips = skipsTaxedAttack(state, projected, attack.team, tax, intents)
            skips * valueAfter(0) + (1 - skips) * valueAfter(attack.damage)
        }
    }

    /**
     * The mana an opponent must pay on their turn before their creatures may attack [walkerId]: every
     * [CardIntentAnalyzer.taxesAttacksOnUs] trigger on [controllerId]'s battlefield that covers this
     * walker, not only its controller (Champions of Minas Tirith shields the player alone). A price that
     * isn't fixed mana, or a trigger with an "if" of its own, isn't counted — no protection promised that
     * may not be there.
     */
    internal fun attackTax(
        state: GameState,
        projected: ProjectedState,
        walkerId: EntityId,
        controllerId: EntityId,
        intents: IntentCatalog,
    ): Int = projected.getBattlefieldControlledBy(controllerId).sumOf { sourceId ->
        val container = state.getEntity(sourceId) ?: return@sumOf 0
        val gates = container.get<CardComponent>()?.name?.let(intents::attackTaxes).orEmpty()
        if (gates.isEmpty() || container.has<FaceDownComponent>() || projected.hasLostAllAbilities(sourceId)) return@sumOf 0
        gates.sumOf { gate -> if (coversWalker(state, projected, gate, walkerId, sourceId, controllerId, intents)) manaPrice(gate) else 0 }
    }

    private fun coversWalker(
        state: GameState,
        projected: ProjectedState,
        gate: GatedEffect,
        walkerId: EntityId,
        sourceId: EntityId,
        controllerId: EntityId,
        intents: IntentCatalog,
    ): Boolean = EffectWalker.leaves(gate.otherwise ?: return false).any { leaf ->
        val shield = (leaf as? GrantStaticAbilityEffect)?.ability as? CantAttackYou ?: return@any false
        val only = shield.planeswalkersOnly ?: return@any shield.coversPlaneswalkers
        intents.predicates?.matches(
            state, projected, walkerId, only, PredicateContext(controllerId = controllerId, sourceId = sourceId),
        ) == true
    }

    /** The fixed mana [gate] asks for; 0 when it asks for anything else. */
    private fun manaPrice(gate: GatedEffect): Int = when (val cost = (gate.gate as? Gate.MayPay)?.cost) {
        is PayDynamicManaCostEffect -> ((cost.amount as? DynamicAmount.Fixed)?.amount ?: 0) * cost.costPerUnit.cmc
        is PayManaCostEffect -> cost.cost.cmc
        else -> 0
    }

    /**
     * How likely [team] is to let its attack go rather than pay [tax]: the share of its next turn's mana
     * the tax would eat. Certain only when it can't pay; [MAX_PAYABLE_TAX_DETERRENCE] when paying takes
     * the whole turn; half at {2} out of four lands; a formality at ten.
     * Their mana is read as it will be on their turn — everything that makes mana untapped, and a land
     * drop if they hold a card — and the best-supplied player of a team speaks for it.
     */
    private fun skipsTaxedAttack(
        state: GameState,
        projected: ProjectedState,
        team: Collection<EntityId>,
        tax: Int,
        intents: IntentCatalog,
    ): Double {
        val mana = team.maxOfOrNull { player ->
            val sources = projected.getBattlefieldControlledBy(player).count { id ->
                val container = state.getEntity(id)
                (projected.hasType(id, "LAND") || container?.get<CardComponent>()?.name?.let(intents::makesMana) == true) &&
                    (container?.has<TappedComponent>() != true || !projected.doesntUntapDuringUntapStep(id))
            }
            sources + if (state.getHand(player).isNotEmpty()) 1 else 0
        } ?: 0
        return if (mana < tax) 1.0 else (tax.toDouble() / mana).coerceAtMost(MAX_PAYABLE_TAX_DETERRENCE)
    }

    /**
     * Whether [walkerId] will probably not survive the next attack — anything it still has is spend-or-lose.
     * An attack that [intents] reads as taxed counts only when paying for it is the likelier choice.
     */
    fun doomed(state: GameState, projected: ProjectedState, walkerId: EntityId, intents: IntentCatalog): Boolean {
        val loyalty = loyalty(state, walkerId)
        if (loyalty <= 0) return false
        return valueFacingNextAttack(state, projected, walkerId, intents) { if (it >= loyalty) 0.0 else 1.0 } < 0.5
    }
}
