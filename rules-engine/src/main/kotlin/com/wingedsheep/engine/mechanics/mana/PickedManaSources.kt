package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSourceOption
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.ManaSourceTag
import com.wingedsheep.engine.state.components.player.RestrictedManaEntry
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

/**
 * This source limited to the mana abilities that cost no mana, or null when it has none. Picking a
 * source in a payment only taps it, and nothing there could pay a Signet's {1}: auto-pay does
 * ([ManaSolver]), and so does activating the ability inside the window (CR 605.3a).
 */
internal fun ManaSource.withoutManaCosts(): ManaSource? {
    val paidComposite = compositeActivationCost > 0
    if (colorActivationManaCost.isEmpty() && colorlessActivationManaCost == 0 && !paidComposite) return this
    val amounts = (producesColors - colorActivationManaCost.keys).associateWith { amountFor(it) }
    val colorless = if (producesColorless && colorlessActivationManaCost == 0) amountFor(null) else null
    val most = (amounts.values + listOfNotNull(colorless)).maxOrNull() ?: return null
    return copy(
        producesColors = amounts.keys,
        producesColorless = colorless != null,
        manaAmount = most,
        colorAmounts = amounts.filterValues { it < most },
        colorlessAmount = colorless?.takeIf { it < most },
        compositeBonusMana = if (paidComposite) emptyMap() else compositeBonusMana,
        compositeColorlessMana = if (paidComposite) 0 else compositeColorlessMana,
        colorActivationManaCost = emptyMap(),
        colorlessActivationManaCost = 0,
        compositeActivationCost = 0,
    )
}

/**
 * A restriction on a land's own mana needn't bar the tap. A separate trigger may still
 * give spendable mana of that type. Keep both the original and the copy in the plan so
 * the former can stay in the pool with its restriction and provenance intact.
 */
internal fun ManaSolver.sourcesForPicking(
    state: GameState, playerId: EntityId, context: SpellPaymentContext?,
): List<ManaSource> {
    val offered = findAvailableManaSources(state, playerId, context)
    if (context == null) return offered
    val direct = offered.filter { it.restriction?.isSatisfiedBy(context) != false }
    val mirrors = findAvailableManaSources(state, playerId).mapNotNull { raw ->
        val mirror = raw.restrictedMirrorTap(context) ?: return@mapNotNull null
        // A free grant beside the restricted activation is still a valid alternative.
        if (direct.any { it.entityId == raw.entityId }) raw else mirror
    }.associateBy { it.entityId }
    return if (mirrors.isEmpty()) direct else direct.filterNot { it.entityId in mirrors } + mirrors.values
}

/** The sources a payment offers to pick by hand, each with what tapping it alone makes. */
internal fun List<ManaSource>.pickOptions(): List<ManaSourceOption> = mapNotNull { it.withoutManaCosts() }.map { source ->
    ManaSourceOption(
        entityId = source.entityId,
        name = source.name,
        producesColors = source.producesColors,
        producesColorless = source.producesColorless,
        requiresSacrifice = source.requiresSacrifice,
        requiresTappingAnotherPermanent = source.tapPermanentsSubCost != null,
        // A single-type tap and its copies can all pay the same pip. For mixed
        // production the planner, rather than the single-type preview, picks the type.
        manaAmount = when {
            source.mirrorOnly -> source.mirrorManaPerTap
            source.hasComposite || source.differentColors || source.tapPermanentsSubCost != null -> source.manaAmount
            else -> source.manaAmount + source.mirrorManaPerTap
        },
    )
}

/** An "any color" bonus with no fixed color beside it (Fertile Ground), left to the payment to choose. */
private val ManaSource.anyColorBonus: Int
    get() = if (bonusManaIsAnyColor && bonusManaColor == null) bonusManaPerTap else 0

/** What [playerId] has floating, spendable as they may spend it. */
internal fun GameState.floatingMana(playerId: EntityId): ManaPool {
    val pool = getEntity(playerId)?.get<ManaPoolComponent>() ?: return ManaPool()
    return ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless,
        restrictedMana = pool.restrictedMana, snowMana = pool.snowMana, manaUnits = pool.manaUnits, snowColorless = pool.snowColorless,
    ).withSpendingColors(this, playerId)
}

/** Add a tap's production to what was already floating, retaining restrictions and source tags. */
internal fun ManaPool.addTo(state: GameState, playerId: EntityId): GameState = state.updateEntity(playerId) { container ->
    val old = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
    val withProvenance = manaUnits.fold(old) { acc, unit -> acc.withProvenance(unit.source, 1) }
    container.with(
        withProvenance.copy(
            white = old.white + white,
            blue = old.blue + blue,
            black = old.black + black,
            red = old.red + red,
            green = old.green + green,
            colorless = old.colorless + colorless,
            restrictedMana = old.restrictedMana + restrictedMana,
            snowMana = (old.snowMana.keys + snowMana.keys).associateWith {
                (old.snowMana[it] ?: 0) + (snowMana[it] ?: 0)
            },
            manaUnits = old.manaUnits + manaUnits,
            snowColorless = old.snowColorless + snowColorless
        )
    )
}

/** One kind of mana a tap makes: [amount] of [color], null for colorless. [ofSource] is false for an Aura's bonus. */
private data class MadeUnits(
    val color: Color?, val amount: Int, val restriction: ManaRestriction?, val snow: Boolean, val ofSource: Boolean,
)

/** One way to tap [source]: for [color] (null for colorless), making [units] and costing [pain] life. */
private class TapPlan(val source: ManaSource, val color: Color?, val units: List<MadeUnits>, val pain: Int)

/** The [plans] chosen so far, what they make together and the life they cost. */
private class PlannedTaps(val pool: ManaPool, val plans: List<TapPlan>, val pain: Int, unpaidBy: (ManaPool) -> Int) {
    val unpaid by lazy(LazyThreadSafetyMode.NONE) { unpaidBy(pool) }
}

/**
 * Taps the sources a player picked by hand for [cost] and floats what they make: the one way every
 * payment prompt spends a manual selection. What each source makes is chosen for all of them
 * together, so that the picks pay as much of the cost as they can, with the least life.
 */
internal class PickedManaSources(
    private val services: EngineServices,
    private var state: GameState,
    private val playerId: EntityId,
    private val cost: ManaCost,
    private val context: SpellPaymentContext?,
) {
    private val sources = services.manaSolver.sourcesForPicking(state, playerId, context).associateBy { it.entityId }
    private val empty = ManaPool().withSpendingColors(state, playerId)
    private var made = ManaPool()
    private val events = mutableListOf<GameEvent>()

    /** The state with [picked] tapped and their mana floating, or null when one isn't among [offered] or can't pay. */
    fun tap(picked: List<EntityId>, offered: List<ManaSourceOption>): Pair<GameState, List<GameEvent>>? {
        if (picked.distinct().size != picked.size) return null
        val byId = offered.associateBy { it.entityId }
        val toTap = picked.map { id ->
            if (id !in byId) return null
            val source = sources[id]?.withoutManaCosts() ?: return null
            if (source.tapPermanentsSubCost != null) return null
            source
        }
        for (plan in planFor(toTap)) tapOne(byId.getValue(plan.source.entityId), plan)
        return made.addTo(state, playerId) to events
    }

    private fun tapOne(option: ManaSourceOption, plan: TapPlan) {
        val source = plan.source
        val tag = ManaProvenanceTracker.sourceTag(state, source.entityId)
        val (tapped, tapEvents) = ManaPaymentWindow.tapOrSacrifice(services, state, option, playerId,
            ManaAbilityLifeCost.creditedProduction(setOfNotNull(plan.color),
                plan.units.sumOf { if (it.ofSource) it.amount else 0 }))
        state = tapped
        events += tapEvents
        for (unit in plan.units) made = made.plus(unit, tag.takeIf { unit.ofSource })
    }

    /**
     * One way to tap each of [picked], leaving the least of the cost unpaid and then costing the
     * least life. Ways that make the same mana are kept once, and at most [MOST_PLANNED] at a time.
     */
    private fun planFor(picked: List<ManaSource>): List<TapPlan> {
        val best = compareBy<PlannedTaps>({ it.unpaid }, { it.pain })
        var planned = listOf(PlannedTaps(empty, emptyList(), 0, ::unpaidBy))
        for (source in picked) {
            val plans = plansFor(source)
            val byPool = LinkedHashMap<ManaPool, PlannedTaps>()
            for (soFar in planned) for (plan in plans) {
                val next = PlannedTaps(
                    plan.units.fold(soFar.pool) { pool, unit -> pool.plus(unit) }, soFar.plans + plan, soFar.pain + plan.pain, ::unpaidBy,
                )
                val same = byPool[next.pool]
                if (same == null || next.pain < same.pain) byPool[next.pool] = next
            }
            planned = byPool.values.toList()
            if (planned.size > MOST_PLANNED) planned = planned.sortedWith(best).take(MOST_PLANNED)
        }
        return planned.minWith(best).plans
    }

    private fun unpaidBy(pool: ManaPool): Int = pool.payPartial(cost, context).remainingCost.cmc

    private fun ManaPool.plus(unit: MadeUnits, tag: ManaSourceTag? = null): ManaPool {
        if (unit.restriction != null) {
            val entries = List(unit.amount) { RestrictedManaEntry(unit.color, unit.restriction, source = tag) }
            return copy(restrictedMana = restrictedMana + entries)
        }
        val added = (if (unit.color == null) addColorless(unit.amount) else add(unit.color, unit.amount))
            .let { if (unit.snow) it.markSnow(unit.color, unit.amount) else it }
        return if (tag == null) added else added.copy(manaUnits = manaUnits + List(unit.amount) { ManaUnit(unit.color, tag) })
    }

    /** The colors [cost] tells apart, or every color when some mana may be spent as another. */
    private val toldApart: Set<Color> =
        if (empty.colorsFor(context).isNotEmpty() || context?.substituteColor != null || context?.spendAsAnyColor != null) Color.entries.toSet()
        else Color.entries.filterTo(LinkedHashSet()) { color ->
            cost.symbols.any { it !is ManaSymbol.Generic && ManaCost(listOf(it)).colors.contains(color) }
        }

    /** [colors] less those that would pay for exactly what an earlier one pays for. */
    private fun worthTrying(colors: Collection<Color>, alike: (Color) -> Any = {}): List<Color> {
        val seen = HashSet<Any>()
        return colors.filter { it in toldApart || seen.add(alike(it)) }
    }

    /** Every way to tap [source] that could matter to [cost], the ones for a color first. */
    private fun plansFor(source: ManaSource): List<TapPlan> {
        val colors = if (source.mirrorManaPerTap > 0) source.producesColors else source.availableColorsFor(context)
        val kinds: List<Color?> = worthTrying(colors) { color ->
            if (source.hasComposite && source.compositePrimaryColor == color) color
            else Triple(source.amountFor(color), source.colorPainCost[color] ?: 0, source.colorRestrictions[color])
        } + if (source.producesColorless) listOf(null) else emptyList()
        // A source left with nothing its restriction allows is still tapped, for its bonus mana.
        return kinds.ifEmpty { listOf(null) }.flatMap { kind -> plansFor(source.tappedFor(kind), kind) }
    }

    private fun plansFor(source: ManaSource, kind: Color?): List<TapPlan> {
        fun own(color: Color?, amount: Int, from: Color? = color, snow: Boolean = source.isSnow) =
            MadeUnits(color, amount, source.restrictionOf(from), snow, ofSource = true)
        fun bonus(color: Color?, amount: Int) = MadeUnits(color, amount, null, snow = false, ofSource = false)

        val amount = source.amountFor(kind)
        val main: List<List<MadeUnits>> = when {
            kind == null -> listOf(if (source.producesColorless) listOf(own(null, amount)) else emptyList())
            // "Two mana of different colors": no color twice.
            source.differentColors && amount > 1 -> differentColors(source.producesColors - kind, amount - 1)
                .map { others -> (listOf(kind) + others).map { own(it, 1, from = kind) } }
            else -> listOf(listOf(own(kind, amount)))
        }
        // Only the tap itself determines the types available to a mirror trigger. A granted
        // activation is a separate choice, and a bonus from another trigger cannot be copied.
        fun extra(color: Color?, count: Int) = MadeUnits(color, count,
            source.compositeRestrictions[color], source.isSnow, ofSource = true)
        val extras = source.compositeBonusMana.map { (color, count) -> extra(color, count) } +
            listOfNotNull(extra(null, source.compositeColorlessMana).takeIf { it.amount > 0 })
        var ways = main.map { it + extras }
        repeat(source.mirrorManaPerTap) {
            ways = ways.flatMap { way ->
                way.filter { it.ofSource }.map { it.color }.distinct().map { way + bonus(it, 1) }
            }.distinctBy { it.groupingBy { unit -> unit }.eachCount() }
        }
        val fixed = listOfNotNull(
            source.bonusManaColor?.takeIf { source.bonusManaPerTap > 0 }?.let { bonus(it, source.bonusManaPerTap) },
            bonus(null, source.bonusManaColorlessPerTap).takeIf { source.bonusManaColorlessPerTap > 0 },
        )
        ways = ways.map { it + fixed }
        repeat(source.anyColorBonus) {
            ways = ways.flatMap { way -> worthTrying(Color.entries).map { way + bonus(it, 1) } }.distinctBy { it.groupingBy { u -> u }.eachCount() }
        }
        val pain = if (kind == null) source.colorlessPainCost else source.colorPainCost[kind] ?: 0
        return ways.map { TapPlan(source, kind, it, pain) }
    }

    /** Every set of [count] of [colors], or all of them when there are fewer. */
    private fun differentColors(colors: Set<Color>, count: Int): List<List<Color>> {
        if (colors.size <= count) return listOf(colors.toList())
        return (1..count).fold(listOf(emptyList<Color>())) { sets, _ ->
            sets.flatMap { set -> colors.filter { set.isEmpty() || it > set.last() }.map { set + it } }
        }
    }

    private fun ManaSource.restrictionOf(color: Color?) = color?.let { colorRestrictions[it] } ?: restriction

    private companion object {
        /** Ways to tap kept while planning: past this, only the ones that pay the most so far. */
        const val MOST_PLANNED = 500
    }
}
