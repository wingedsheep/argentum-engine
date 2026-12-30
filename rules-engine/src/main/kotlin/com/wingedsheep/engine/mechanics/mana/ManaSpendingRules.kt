package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.SpendManaAsColor
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.references.Player

/** Directional spending permissions; actual mana production and bookkeeping stay unchanged. */
object ManaSpendingRules {
    private val conditions = ConditionEvaluator(PredicateEvaluator(cardRegistry = null))

    /**
     * Required color -> the actual mana that may pay it, `null` standing for colorless mana.
     * Includes chained permissions (CR 609.4a). A required color absent from the map is paid only
     * by mana of that color, exactly as without any permission.
     */
    fun colors(state: GameState, payerId: EntityId): Map<Color?, Set<Color?>> {
        return colors(grants(state, payerId), includeUnowned = false)
    }

    internal fun grants(state: GameState, payerId: EntityId): List<SpendManaAsColor> = buildList {
        val projected = state.projectedState
        for (id in state.getBattlefield()) {
            val entity = state.getEntity(id) ?: continue
            val grants = entity.get<CardComponent>()?.manaSpendingGrants.orEmpty()
            if (grants.isEmpty()) continue
            val controllerId = projected.getController(id) ?: continue
            if (grants.none { it.permission.players.reaches(state, payerId, controllerId) }) continue
            if (entity.hasHiddenText || projected.hasLostAllAbilities(id)) continue
            val context = EffectContext(sourceId = id, controllerId = controllerId)
            val text = TextChanges.of(state, id)
            for (grant in grants) {
                if (!grant.permission.players.reaches(state, payerId, controllerId)) continue
                if (grant.conditions.any { !conditions.evaluate(state, if (text == null) it else it.applyTextReplacement(text), context) }) continue
                add(if (text == null) grant.permission else grant.permission.applyTextReplacement(text) as SpendManaAsColor)
            }
        }
        fun collectGranted(ability: StaticAbility, holder: EntityId, controllerId: EntityId) {
            when (ability) {
                is SpendManaAsColor -> if (ability.players.reaches(state, payerId, controllerId)) add(ability)
                is ConditionalStaticAbility -> {
                    if (conditions.evaluate(state, ability.condition, EffectContext(sourceId = holder, controllerId = controllerId)))
                        collectGranted(ability.ability, holder, controllerId)
                }
                is CompositeStaticAbility -> ability.abilities.forEach { collectGranted(it, holder, controllerId) }
                else -> Unit
            }
        }
        for (grant in projected.liveStaticGrants) {
            val holder = grant.entityId
            val isPlayer = state.turnOrder.contains(holder)
            val controllerId = if (isPlayer) holder else projected.getController(holder) ?: continue
            if (!isPlayer && holder !in state.getBattlefield()) continue
            // Text-changing effects never change externally granted abilities.
            collectGranted(grant.ability, holder, controllerId)
        }
    }

    internal fun colors(grants: List<SpendManaAsColor>, includeUnowned: Boolean): Map<Color?, Set<Color?>> {
        if (grants.isEmpty()) return emptyMap()
        val onlyColorless = mutableSetOf<Color>()
        var result: MutableMap<Color, MutableSet<Color?>>? = null
        for (permission in grants) {
            if (permission.unownedOnly && !includeUnowned) continue
            if (permission.otherManaOnlyAsColorless) {
                Color.entries.filterTo(onlyColorless) { it != permission.fromColor }
            }
            val froms: List<Color?> = permission.fromColor?.let { listOf(it) } ?: ANY_MANA
            val tos = permission.toColor?.let { listOf(it) } ?: Color.entries
            val map = result ?: mutableMapOf<Color, MutableSet<Color?>>().also { result = it }
            for (to in tos) {
                val allowed = froms.filter { it != to }
                if (allowed.isEmpty()) continue
                map.getOrPut(to) { mutableSetOf(to) }.addAll(allowed)
            }
        }
        val map = result ?: return emptyMap()
        // Five colors bound this closure; cycles never duplicate or create mana.
        repeat(Color.entries.size) {
            for (allowed in map.values) {
                allowed.addAll(allowed.toList().flatMap { actual -> actual?.let { map[it] }.orEmpty() })
            }
        }
        if (onlyColorless.isEmpty()) return map.mapKeys { it.key }
        // Restrictions win over permissions (CR 101.2). A null key represents an actual {C}
        // requirement, not generic mana. Preserve the real colors in payment records.
        val choices = mutableMapOf<Color?, Set<Color?>>()
        for (color in Color.entries) choices[color] = map[color].orEmpty().plus(color) - onlyColorless
        choices[null] = setOf<Color?>(null) + onlyColorless
        return choices
    }

    /** Every kind of mana a `fromColor = null` permission speaks of: the five colors and colorless. */
    private val ANY_MANA: List<Color?> = Color.entries + null

    /** Whether a permission scoped to [this] reaches [payerId] when [controllerId] controls its source. */
    private fun Player.reaches(state: GameState, payerId: EntityId, controllerId: EntityId): Boolean = when (this) {
        Player.Each -> true
        Player.EachOpponent -> state.areOpponents(payerId, controllerId)
        Player.You -> payerId == controllerId
        // SpendManaAsColor's init admits only the three above; anything else reaches nobody.
        else -> false
    }
}

fun ManaPool.withSpendingColors(state: GameState, payerId: EntityId): ManaPool {
    val grants = ManaSpendingRules.grants(state, payerId)
    return copy(
        spendingColors = ManaSpendingRules.colors(grants, includeUnowned = false),
        unownedSpendingColors = if (grants.any { it.unownedOnly })
            ManaSpendingRules.colors(grants, includeUnowned = true) else null
    )
}

/** A scoped grant must never leak to other costs paid from the same floating pool. */
internal fun ManaPool.colorsFor(context: SpellPaymentContext?): Map<Color?, Set<Color?>> =
    if (context?.isUnownedPayment == true) unownedSpendingColors ?: spendingColors else spendingColors

/** Add a payment-local permission, including mana already spendable as the substitute. */
internal fun Map<Color?, Set<Color?>>.withSubstitute(color: Color?): Map<Color?, Set<Color?>> {
    if (color == null || color in this[null].orEmpty()) return this
    val substitutes = this[color].orEmpty() + color
    return toMutableMap().apply {
        for (required in Color.entries) this[required] = this[required].orEmpty() + substitutes
    }
}

/** Native colors are legal by default. A restriction can confine them to colorless payments. */
internal fun Map<Color?, Set<Color?>>.payableColors(required: Collection<Color>): List<Color> =
    required.flatMap { color ->
        listOf(color) + this[color].orEmpty().filterNotNull()
    }.distinct().filterNot { it in this[null].orEmpty() }

/** A color restriction on X inspects the mana spent, independently of colored pip substitutions. */
internal fun Map<Color?, Set<Color?>>.allowedForX(required: Set<Color>): Set<Color> =
    if (null !in this) required else required.filterNotTo(mutableSetOf()) { it in this[null].orEmpty() }
