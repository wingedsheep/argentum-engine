package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay

/**
 * What a proposed attack or block costs in generic mana before it may be declared — Ghostly Prison,
 * Windborn Muse, Baird, Archangel of Tithes, Whipgrass Entangler.
 *
 * The tax is part of the *cost* of the declaration (CR 508.1a / 509.1a), so it is not only
 * [AttackPhaseManager]'s and [BlockPhaseManager]'s business: anyone deciding whether a declaration
 * is worth proposing — most importantly the AI, which otherwise proposes attacks it cannot pay for
 * and then has nothing to do with the payment prompt but decline it — has to be able to price one
 * first. Hence a public object rather than a private method on each phase manager (which is also
 * where the per-creature half of it used to live twice, verbatim).
 *
 * The tax is monotone in the declared set: dropping a creature never raises it. That is what lets a
 * caller trim an unaffordable declaration one creature at a time until it can pay.
 */
object CombatTaxes {

    /** [total] generic mana — the shape of every block tax and of most attack taxes. */
    fun genericCost(total: Int): ManaCost = if (total <= 0) ManaCost.ZERO else ManaCost(listOf(ManaSymbol.generic(total)))

    /**
     * The tax owed for declaring [attackers] (creature → defender), without paying it — generic mana
     * for every tax but one naming coloured or Phyrexian symbols ([AttackTax.manaPerAttacker],
     * Norn's Annex's {W/P}), which is owed once per taxed attacker. [ManaCost.ZERO] when untaxed.
     *
     * [AttackTax] is a per-defender restriction: only permanents controlled by the player being
     * attacked tax, and only for the attackers aimed at them — at that player, or at a planeswalker
     * they control when the tax says "or planeswalkers you control" ([AttackTax.coversPlaneswalkers]).
     * A tax covering all defenders instead charges for each attacking creature once, including
     * those attacking battles.
     */
    fun attackTax(
        state: GameState,
        cardRegistry: CardRegistry,
        attackers: Map<EntityId, EntityId>,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator
    ): ManaCost = attackCosts(state, cardRegistry, attackers, projected, predicateEvaluator).mana

    data class AttackCosts(
        val mana: ManaCost,
        val life: Map<EntityId, Int>,
        val taxed: Boolean = false,
        val requiresTapping: Boolean = false,
    ) {
        // A player may decline a cost of {0} even to satisfy an attack requirement (CR 508.1d).
        fun isEmpty(): Boolean = !taxed && mana.isEmpty() && life.isEmpty() && !requiresTapping
    }

    /** Mana and life charged for the same declaration, by defender and protected planeswalker. */
    fun attackCosts(
        state: GameState,
        cardRegistry: CardRegistry,
        attackers: Map<EntityId, EntityId>,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator
    ): AttackCosts {
        if (attackers.isEmpty()) return AttackCosts(ManaCost.ZERO, emptyMap())
        val life = mutableMapOf<EntityId, Int>()
        var taxed = false
        // Per taxing player: attackers aimed at them directly, and attackers aimed at a planeswalker
        // they control. Battles fall in neither bucket.
        val attackersAtPlayer = mutableMapOf<EntityId, Int>()
        val attackersAtPlaneswalkers = mutableMapOf<EntityId, Int>()
        for ((_, defenderId) in attackers) {
            if (state.turnOrder.contains(defenderId)) {
                attackersAtPlayer[defenderId] = (attackersAtPlayer[defenderId] ?: 0) + 1
            } else if (projected.isPlaneswalker(defenderId)) {
                val controller = projected.getController(defenderId) ?: continue
                attackersAtPlaneswalkers[controller] = (attackersAtPlaneswalkers[controller] ?: 0) + 1
            }
        }

        // One tax ability held on behalf of [you], the player it protects, with [holder] as its source.
        fun taxFrom(ability: AttackTax, holder: EntityId, you: EntityId): ManaCost {
            val attackerCount = if (ability.coversAllDefenders) attackers.size else
                (if (ability.coversPlayer) attackersAtPlayer[you] ?: 0 else 0) +
                    (if (ability.coversPlaneswalkers) attackersAtPlaneswalkers[you] ?: 0 else 0)
            if (attackerCount == 0) return ManaCost.ZERO
            fun appliesTo(defender: EntityId) = ability.coversAllDefenders || (ability.coversPlayer && defender == you) ||
                (ability.coversPlaneswalkers && projected.isPlaneswalker(defender) && projected.getController(defender) == you)
            val ctx = EffectContext(sourceId = holder, controllerId = you)
            // Gate on the source's state (e.g. Archangel of Tithes — only while untapped).
            val condition = ability.condition
            if (condition != null && !predicateEvaluator.conditions.evaluate(state, condition, ctx)) return ManaCost.ZERO
            taxed = true
            if (ability.lifePerAttacker > 0) {
                for ((attacker, defender) in attackers) {
                    if (!appliesTo(defender)) continue
                    val payer = projected.getController(attacker) ?: continue
                    life[payer] = (life[payer] ?: 0) + ability.lifePerAttacker
                }
            }
            // A variable price can read the particular attacker (e.g. its counters).
            val amount = ability.amountPerAttacker
            val generic = if (amount is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed) {
                maxOf(0, predicateEvaluator.amounts.evaluate(state, amount, ctx, projected)) * attackerCount
            } else attackers.entries.sumOf { (attacker, defender) ->
                if (!appliesTo(defender)) return@sumOf 0
                val binding = com.wingedsheep.engine.handlers.CapturedObjectBinding(attacker, state.objectRef(attacker))
                val bound = ctx.copy(objectReferences = ctx.objectReferences.copy(iteration = binding))
                maxOf(0, predicateEvaluator.amounts.evaluate(state, amount, bound, projected))
            }
            return genericCost(generic) + ability.manaPerAttacker * attackerCount
        }

        var totalTax = ManaCost.ZERO
        // A tax covering all defenders can also be held by someone who isn't being attacked.
        for (entityId in state.getBattlefield()) {
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            for (ability in cardDef.staticAbilities.withTextChangesOf(state, entityId)) {
                if (ability !is AttackTax) continue
                val controller = projected.getController(entityId) ?: continue
                totalTax += taxFrom(ability, entityId, controller)
            }
        }

        // Granted taxes. A resolved effect can make the tax a rule about a *player* rather than
        // about a permanent — Summon: Yojimbo's "until your next turn, creatures can't attack you
        // unless their controller pays {2} for each of those creatures" — so a grant held by the
        // defending player taxes exactly like a printed one on a permanent they control, and keeps
        // taxing after the Saga that granted it is gone. A grant held by a permanent taxes for that
        // permanent's controller while it stays on the battlefield.
        for (grant in projected.liveStaticGrants) {
            val ability = grant.ability as? AttackTax ?: continue
            val holder = grant.entityId
            val you = when {
                state.turnOrder.contains(holder) -> holder
                holder in state.getBattlefield() -> projected.getController(holder) ?: continue
                else -> continue
            }
            totalTax += taxFrom(ability, holder, you)
        }

        return AttackCosts(totalTax + genericCost(
            perCreatureTax(state, attackers.keys, projected) +
                selfTax(state, cardRegistry, attackers.keys, projected, taxingBlockers = false, predicateEvaluator = predicateEvaluator)
        ), life, taxed, CombatTapCosts.requirements(state, cardRegistry, predicateEvaluator, attackers.keys).isNotEmpty())
    }

    /**
     * The [BlockTax]es in force, each with the player it taxes for. Unlike [AttackTax], one is a
     * global restriction: any permanent's applies while its condition holds (e.g. "as long as this
     * creature is attacking"). Read once and priced against as many declarations as needed.
     */
    class BlockTaxes internal constructor(
        private val state: GameState,
        private val projected: ProjectedState,
        private val predicateEvaluator: PredicateEvaluator,
        private val active: List<Active>
    ) {
        internal class Active(val tax: BlockTax, val context: EffectContext, val mana: Int)

        fun isEmpty(): Boolean = active.isEmpty()

        /** Even a cost of {0} may be declined (CR 118.5, 509.1c). */
        fun appliesTo(blockers: Map<EntityId, List<EntityId>>): Boolean =
            active.any { chargedCount(it, blockers) > 0 }

        /** Generic mana owed for [blockers] (blocker → the attackers it blocks), all one player's. */
        fun mana(blockers: Map<EntityId, List<EntityId>>): Int =
            active.sumOf { it.mana * chargedCount(it, blockers) }

        /** Life each player owes for their part of [blockers]; players who owe none are absent. */
        fun life(blockers: Map<EntityId, List<EntityId>>): Map<EntityId, Int> {
            val charging = active.filter { it.tax.lifePerBlocker > 0 }
            if (charging.isEmpty() || blockers.isEmpty()) return emptyMap()
            val byPlayer = blockers.entries.groupBy { projected.getController(it.key) }
            return buildMap {
                for ((player, entries) in byPlayer) {
                    if (player == null) continue
                    val own = entries.associate { it.key to it.value }
                    val owed = charging.sumOf { it.tax.lifePerBlocker * chargedCount(it, own) }
                    if (owed > 0) put(player, owed)
                }
            }
        }

        // CR 509.1 — each blocking creature counts once, however many attackers it is assigned to.
        private fun chargedCount(active: Active, blockers: Map<EntityId, List<EntityId>>): Int {
            val attackers = active.tax.attackers ?: return blockers.size
            if (attackers.scope == Scope.AttachedTo) {
                // Only creatures assigned to block this particular attacker pay its Aura's tax.
                val host = active.context.sourceId?.let { state.getEntity(it)?.get<AttachedToComponent>()?.targetId }
                    ?: return 0
                return blockers.values.count { host in it }
            }
            val context = PredicateContext.fromEffectContext(active.context)
            return if (blockers.values.any { blocked ->
                blocked.any { predicateEvaluator.matches(state, projected, it, attackers.baseFilter, context) }
            }) blockers.size else 0
        }
    }

    fun blockTaxes(
        state: GameState,
        cardRegistry: CardRegistry,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator
    ): BlockTaxes = BlockTaxes(state, projected, predicateEvaluator, buildList {
        // A resolving ability can impose a turn-wide tax even if its source is gone.
        for (grant in state.grantedStaticAbilities) {
            val tax = grant.ability as? BlockTax ?: continue
            if (grant.entityId !in state.turnOrder) continue
            val context = EffectContext(sourceId = grant.sourceId, controllerId = grant.entityId)
            if (tax.condition?.let { !predicateEvaluator.conditions.evaluate(state, it, context) } == true) continue
            add(BlockTaxes.Active(tax, context,
                predicateEvaluator.amounts.evaluate(state, tax.amountPerBlocker, context, projected).coerceAtLeast(0)))
        }
        for (entityId in projected.staticAbilityHolders(state, cardRegistry)) {
            val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            for (ability in cardDef.staticAbilities.withTextChangesOf(state, entityId)) {
                if (ability !is BlockTax || projected.hasLostAllAbilities(entityId)) continue
                val controllerId = projected.getController(entityId) ?: continue
                val context = EffectContext(sourceId = entityId, controllerId = controllerId)
                if (ability.condition?.let { !predicateEvaluator.conditions.evaluate(state, it, context) } == true) continue
                add(BlockTaxes.Active(ability, context,
                    maxOf(0, predicateEvaluator.amounts.evaluate(state, ability.amountPerBlocker, context, projected))))
            }
        }
    })

    /**
     * The generic-mana tax one player owes for declaring [blockers] (blocker → the attackers it
     * blocks), without paying it: every [BlockTax] that applies, plus the blockers' own.
     */
    fun blockTax(
        state: GameState,
        cardRegistry: CardRegistry,
        blockers: Map<EntityId, List<EntityId>>,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        taxes: BlockTaxes = blockTaxes(state, cardRegistry, projected, predicateEvaluator)
    ): Int {
        if (blockers.isEmpty()) return 0
        return taxes.mana(blockers) + perCreatureTax(state, blockers.keys, projected) +
            selfTax(state, cardRegistry, blockers.keys, projected, taxingBlockers = true, predicateEvaluator = predicateEvaluator, blockers = blockers)
    }

    /** The life each player owes for their part of [blockers] ([BlockTax.lifePerBlocker]). */
    fun blockLifePayments(
        state: GameState,
        cardRegistry: CardRegistry,
        blockers: Map<EntityId, List<EntityId>>,
        predicateEvaluator: PredicateEvaluator
    ): Map<EntityId, Int> = if (blockers.isEmpty()) emptyMap() else
        blockTaxes(state, cardRegistry, state.projectedState, predicateEvaluator).life(blockers)

    /**
     * Tax a creature charges for *itself* — [CantAttackOrBlockUnlessPay], Myr Prototype's "can't
     * attack or block unless you pay {1} for each +1/+1 counter on it".
     *
     * Unlike [AttackTax]/[BlockTax] this doesn't scan the battlefield: only the creatures actually
     * being declared can charge, and each charges once for itself. That is also what keeps the
     * whole tax monotone in the declared set — dropping a creature drops exactly its own charge.
     *
     * The amount is evaluated with the taxed creature as the source, so a counter-counting amount
     * reads that creature's counters rather than the declaring player's board. Taxes attackers and
     * blockers identically, hence one implementation for both.
     */
    private fun selfTax(
        state: GameState,
        cardRegistry: CardRegistry,
        creatureIds: Set<EntityId>,
        projected: ProjectedState,
        taxingBlockers: Boolean,
        predicateEvaluator: PredicateEvaluator,
        blockers: Map<EntityId, List<EntityId>> = emptyMap()
    ): Int {
        var totalTax = 0
        for (creatureId in creatureIds) {
            val container = state.getEntity(creatureId) ?: continue
            val controllerId = projected.getController(creatureId) ?: continue

            // The creature's own printed statics, plus those on the Auras/Equipment attached to it —
            // Brainwash charges for its host, not for itself. Walking the creature's *own*
            // attachments (rather than scanning the battlefield) is what keeps this whole tax
            // monotone in the declared set: the charge still depends only on the creature being
            // declared, so dropping a creature drops exactly its own charge.
            val sources = listOf(creatureId) + container.get<AttachmentsComponent>()?.attachedIds.orEmpty()
            for (sourceId in sources) {
                val abilities = state.functioningCardDefinition(sourceId, cardRegistry)?.staticAbilities.orEmpty()
                    .withTextChangesOf(state, sourceId)
                for (ability in abilities) {
                    if (ability !is CantAttackOrBlockUnlessPay || ability.tapUndeclared != null) continue
                    // "Can't attack unless …" (Brainwash) charges nothing to block.
                    if (taxingBlockers && !ability.appliesToBlocking) continue
                    if (!taxingBlockers && !ability.appliesToAttacking) continue
                    val filter = ability.blockedAttackers
                    if (taxingBlockers && filter != null) {
                        val ctx = PredicateContext(controllerId = controllerId, sourceId = creatureId)
                        if (blockers[creatureId].orEmpty().none {
                                predicateEvaluator.matches(state, projected, it, filter, ctx)
                            }) continue
                    }
                    // "Your hand" belongs to the tax source's controller, even on an opponent's creature.
                    val sourceController = projected.getController(sourceId) ?: continue
                    val sourceContext = EffectContext(sourceId = sourceId, controllerId = sourceController)
                    totalTax += maxOf(0, predicateEvaluator.amounts.evaluate(state, ability.amount, sourceContext, projected))
                }
            }
        }
        return totalTax
    }

    /**
     * Per-creature tax from `AttackBlockTaxPerCreatureType` floating effects (Whipgrass Entangler —
     * "creatures can't attack or block unless their controller pays {1} for each creature of the
     * chosen type"). Taxes attackers and blockers identically, hence one implementation.
     */
    private fun perCreatureTax(
        state: GameState,
        creatureIds: Set<EntityId>,
        projected: ProjectedState,
    ): Int {
        var totalTax = 0
        for (creatureId in creatureIds) {
            for (floatingEffect in state.floatingEffects) {
                val mod = floatingEffect.effect.modification
                if (mod !is SerializableModification.AttackBlockTaxPerCreatureType) continue
                if (creatureId !in floatingEffect.effect.affectedEntities) continue

                val creatureTypeCount = state.getBattlefield().count { entityId ->
                    projected.isCreature(entityId) && projected.hasSubtype(entityId, mod.creatureType)
                }
                val costPerCreature = ManaCost.parse(mod.manaCostPer).cmc
                totalTax += costPerCreature * creatureTypeCount
            }
        }
        return totalTax
    }
}
