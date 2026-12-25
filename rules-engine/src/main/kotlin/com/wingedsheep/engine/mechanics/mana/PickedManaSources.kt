package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSourceOption
import com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.ManaSourceTag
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
    if (colorActivationManaCost.isEmpty() && colorlessActivationManaCost == 0) return this
    val amounts = (producesColors - colorActivationManaCost.keys).associateWith { amountFor(it) }
    val colorless = if (producesColorless && colorlessActivationManaCost == 0) amountFor(null) else null
    val most = (amounts.values + listOfNotNull(colorless)).maxOrNull() ?: return null
    return copy(
        producesColors = amounts.keys,
        producesColorless = colorless != null,
        manaAmount = most,
        colorAmounts = amounts.filterValues { it < most },
        colorlessAmount = colorless?.takeIf { it < most },
        compositeBonusMana = if (compositeBonusOwesMana) emptyMap() else compositeBonusMana,
        colorActivationManaCost = emptyMap(),
        colorlessActivationManaCost = 0,
        compositeBonusOwesMana = false,
    )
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
        manaAmount = source.manaAmount,
    )
}

/**
 * The color a source able to make any of [colors] makes for this payment: the first one that
 * pays the most of [stillNeeded], falling back to the first color it can make.
 */
internal fun neededColor(
    colors: Collection<Color>,
    stillNeeded: ManaCost,
    context: SpellPaymentContext?,
): Color? {
    if (colors.size <= 1) return colors.firstOrNull()
    return colors.minByOrNull { color ->
        ManaPool().add(color).payPartial(stillNeeded, context).remainingCost.cmc
    }
}

/** An "any color" bonus with no fixed color beside it (Fertile Ground), left to the payment to choose. */
private val ManaSource.anyColorBonus: Int
    get() = if (bonusManaIsAnyColor && bonusManaColor == null) bonusManaPerTap else 0

/**
 * [ManaSolution.manaProduced] leaves out what the tapped sources add besides: their Auras' and other
 * bonus mana, and what a source tapped for another's activation cost made beyond it. Adds that, and
 * takes away what paid those activation costs. An any-color bonus becomes what [cost] still needs.
 */
internal fun ManaPool.withTapBonuses(solution: ManaSolution, cost: ManaCost, context: SpellPaymentContext? = null): ManaPool {
    var pool = withReservedSnowBonus(solution)
    for (source in solution.sources) {
        for ((color, amount) in source.fixedBonusMana) pool = pool.add(color, amount)
        if (source.bonusManaColorlessPerTap > 0) pool = pool.addColorless(source.bonusManaColorlessPerTap)
    }
    for (excess in solution.activationPayerExcess.values) pool = pool.addProduction(excess)
    // A source with a fixed-color bonus beside an any-color one has the former credited above.
    val choosing = solution.sources.filter { it.anyColorBonus > 0 }.mapTo(HashSet()) { it.entityId }
    val (flexible, fixed) = solution.activationCostMana.partition { it.anyColor && it.countsTowardSpent && it.sourceId in choosing }
    for (unit in fixed) pool = pool.without(unit)
    val flexibleUnits = solution.sources.sumOf { source ->
        if (source.anyColorBonus == 0) 0
        else source.anyColorBonus - solution.reservedSnowBonus.filter { it.sourceId == source.entityId }.sumOf { it.amount }
    }
    repeat(flexibleUnits - flexible.size) {
        neededColor(Color.entries, pool.payPartial(cost, context).remainingCost, context)?.let { pool = pool.add(it) }
    }
    return pool
}

/** This pool less one [unit] of bonus mana that never reached it. */
private fun ManaPool.without(unit: BonusManaEntry): ManaPool {
    val color = if (unit.colorless) null else unit.color
    val restricted = if (unit.restriction == null) -1
        else restrictedMana.indexOfFirst { it.color == color && it.restriction == unit.restriction }
    if (restricted >= 0) return copy(restrictedMana = restrictedMana.filterIndexed { i, _ -> i != restricted })
    return if (color == null) addColorless(-1).let { it.copy(snowColorless = minOf(it.snowColorless, it.colorless)) }
        else add(color, -1).let { it.copy(snowMana = it.snowMana.mapValues { (c, n) -> minOf(n, it.get(c)) }.filterValues { n -> n > 0 }) }
}

/** What [playerId] has floating, spendable as they may spend it. */
internal fun GameState.floatingMana(playerId: EntityId): ManaPool {
    val pool = getEntity(playerId)?.get<ManaPoolComponent>() ?: return ManaPool()
    return ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless,
        restrictedMana = pool.restrictedMana, snowMana = pool.snowMana, manaUnits = pool.manaUnits, snowColorless = pool.snowColorless,
    ).withSpendingColors(this, playerId)
}

/** Mana on its way to a player's pool, each unit with the source that made it. */
internal class ManaMade(var pool: ManaPool = ManaPool()) {
    // Snapshotted before the source is tapped or sacrificed, so the floated mana remembers its
    // source like mana from an activated ability does ("spend only mana produced by Treasures").
    val units = mutableListOf<ManaUnit>()
    private val restrictedTags = mutableListOf<ManaSourceTag>()

    /** [amount] mana of [color], null for colorless. A null [tag] is an Aura's bonus, which isn't its land's mana. */
    fun add(color: Color?, amount: Int, restriction: ManaRestriction?, tag: ManaSourceTag?, snow: Boolean = false) {
        if (restriction != null) {
            pool = pool.addRestricted(color, amount, restriction)
            if (tag != null) repeat(amount) { restrictedTags += tag }
            return
        }
        pool = (if (color == null) pool.addColorless(amount) else pool.add(color, amount))
            .let { if (snow) it.markSnow(color, amount) else it }
        if (tag != null) repeat(amount) { units += ManaUnit(color, tag) }
    }

    /** Adds this to [playerId]'s pool, preserving restricted mana and provenance. */
    fun addTo(state: GameState, playerId: EntityId): GameState = state.updateEntity(playerId) { container ->
        val old = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
        val taggedRestricted = pool.restrictedMana.mapIndexed { i, entry ->
            restrictedTags.getOrNull(i)?.let { entry.copy(source = it) } ?: entry
        }
        val withProvenance = units.fold(old) { acc, unit -> acc.withProvenance(unit.source, 1) }
        container.with(
            withProvenance.copy(
                white = old.white + pool.white,
                blue = old.blue + pool.blue,
                black = old.black + pool.black,
                red = old.red + pool.red,
                green = old.green + pool.green,
                colorless = old.colorless + pool.colorless,
                restrictedMana = old.restrictedMana + taggedRestricted,
                snowMana = (old.snowMana.keys + pool.snowMana.keys).associateWith {
                    (old.snowMana[it] ?: 0) + (pool.snowMana[it] ?: 0)
                },
                manaUnits = old.manaUnits + units,
                snowColorless = old.snowColorless + pool.snowColorless
            )
        )
    }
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
    private val sources = services.manaSolver.findAvailableManaSources(state, playerId, context).associateBy { it.entityId }
    private val empty = ManaPool().withSpendingColors(state, playerId)
    private val made = ManaMade()
    private val events = mutableListOf<GameEvent>()

    /** The state with [picked] tapped and their mana floating, or null when one isn't among [offered] or can't pay. */
    fun tap(picked: List<EntityId>, offered: List<ManaSourceOption>): Pair<GameState, List<GameEvent>>? {
        if (picked.distinct().size != picked.size) return null
        val byId = offered.associateBy { it.entityId }
        val toTap = picked.map { id ->
            if (id !in byId) return null
            val source = sources[id]?.withoutManaCosts() ?: return null
            if (source.tapPermanentsSubCost != null) return null
            if (context != null && source.restriction?.isSatisfiedBy(context) == false) return null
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
                source.amountFor(plan.color) + source.compositeBonusMana.values.sum()))
        state = tapped
        events += tapEvents
        for (unit in plan.units) made.add(unit.color, unit.amount, unit.restriction, tag.takeIf { unit.ofSource }, unit.snow)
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

    private fun ManaPool.plus(unit: MadeUnits): ManaPool = when {
        unit.restriction != null -> addRestricted(unit.color, unit.amount, unit.restriction)
        else -> (if (unit.color == null) addColorless(unit.amount) else add(unit.color, unit.amount))
            .let { if (unit.snow) it.markSnow(unit.color, unit.amount) else it }
    }

    /** The colors [cost] tells apart, or every color when some mana may be spent as another. */
    private val toldApart: Set<Color> =
        if (empty.spendingColors.isNotEmpty() || context?.substituteColor != null || context?.spendAsAnyColor != null) Color.entries.toSet()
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
        val colors = source.availableColorsFor(context)
        val kinds: List<Color?> = worthTrying(colors) { color ->
            Triple(source.amountFor(color), source.colorPainCost[color] ?: 0, source.colorRestrictions[color])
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
        // A composite tap ("{T}: Add {W}{U}{B}{R}{G}") adds its extra fixed colors too.
        val fixed = source.compositeBonusMana.map { (color, extra) -> own(color, extra, snow = false) } +
            listOfNotNull(
                source.bonusManaColor?.takeIf { source.bonusManaPerTap > 0 }?.let { bonus(it, source.bonusManaPerTap) },
                bonus(null, source.bonusManaColorlessPerTap).takeIf { source.bonusManaColorlessPerTap > 0 },
            )
        var ways = main.map { it + fixed }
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
