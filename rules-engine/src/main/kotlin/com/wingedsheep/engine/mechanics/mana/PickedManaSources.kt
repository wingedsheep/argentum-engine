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
    amountOf: (Color) -> Int = { 1 },
): Color? {
    if (colors.size <= 1) return colors.firstOrNull()
    return colors.minByOrNull { color ->
        ManaPool().add(color, amountOf(color)).payPartial(stillNeeded, context).remainingCost.cmc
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

/**
 * Taps the sources a player picked by hand for [cost] and floats what they make: the one way every
 * payment prompt spends a manual selection. A source that makes several colors makes the one the
 * cost still needs.
 */
internal class PickedManaSources(
    private val services: EngineServices,
    private var state: GameState,
    private val playerId: EntityId,
    cost: ManaCost,
    private val context: SpellPaymentContext?,
) {
    private val sources = services.manaSolver.findAvailableManaSources(state, playerId, context).associateBy { it.entityId }
    private val made = ManaMade()
    private val events = mutableListOf<GameEvent>()
    private var stillNeeded = cost

    /** The state with [picked] tapped and their mana floating, or null when one isn't among [offered] or can't pay. */
    fun tap(picked: List<EntityId>, offered: List<ManaSourceOption>): Pair<GameState, List<GameEvent>>? {
        if (picked.distinct().size != picked.size) return null
        val byId = offered.associateBy { it.entityId }
        for (id in picked) {
            val option = byId[id] ?: return null
            val source = sources[id]?.withoutManaCosts() ?: return null
            if (source.tapPermanentsSubCost != null) return null
            if (context != null && source.restriction?.isSatisfiedBy(context) == false) return null
            tapOne(option, source)
        }
        return made.addTo(state, playerId) to events
    }

    private fun tapOne(option: ManaSourceOption, source: ManaSource) {
        val tag = ManaProvenanceTracker.sourceTag(state, source.entityId)
        for ((color, amount) in source.fixedBonusMana) cover(color, amount)
        if (source.bonusManaColorlessPerTap > 0) cover(null, source.bonusManaColorlessPerTap)
        val color = kindToMake(source)
        val amount = source.amountFor(color)
        val (tapped, tapEvents) = ManaPaymentWindow.tapOrSacrifice(services, state, option, playerId,
            ManaAbilityLifeCost.creditedProduction(setOfNotNull(color), amount + source.compositeBonusMana.values.sum()))
        state = tapped
        events += tapEvents

        if (color != null && source.differentColors && amount > 1) makeDifferentColors(source, color, amount, tag)
        else if (color != null || source.producesColorless) {
            cover(color, amount)
            made.add(color, amount, source.restrictionOf(color), tag, source.isSnow)
        }
        // A composite tap ("{T}: Add {W}{U}{B}{R}{G}") adds its extra fixed colors too.
        for ((extra, extraAmount) in source.compositeBonusMana) {
            made.add(extra, extraAmount, source.restrictionOf(extra), tag)
        }
        val bonusColor = source.bonusManaColor
        if (bonusColor != null && source.bonusManaPerTap > 0) made.add(bonusColor, source.bonusManaPerTap, null, null)
        if (source.bonusManaColorlessPerTap > 0) made.add(null, source.bonusManaColorlessPerTap, null, null)
        repeat(source.anyColorBonus) {
            val chosen = neededColor(Color.entries, stillNeeded, context) ?: return@repeat
            cover(chosen, 1)
            made.add(chosen, 1, null, null)
        }
    }

    /**
     * The color [source] makes for what is still needed, or null for its colorless mana: that when it
     * pays more (Temple of the False God under Urborg), or as much without a pain land's damage.
     */
    private fun kindToMake(source: ManaSource): Color? {
        val color = neededColor(source.availableColorsFor(context), stillNeeded, context) { source.amountFor(it) }
        if (color == null || !source.producesColorless || source.differentColors) return color
        fun leaves(kind: Color?): Int {
            val amount = source.amountFor(kind)
            val made = if (kind == null) ManaPool().addColorless(amount) else ManaPool().add(kind, amount)
            return made.payPartial(stillNeeded, context).remainingCost.cmc
        }
        val difference = leaves(null) - leaves(color)
        return if (difference < 0 || difference == 0 && (source.colorPainCost[color] ?: 0) > source.colorlessPainCost) null else color
    }

    /** "Two mana of different colors": each unit a color the cost still wants, none twice. */
    private fun makeDifferentColors(source: ManaSource, first: Color, amount: Int, tag: ManaSourceTag) {
        val colors = mutableSetOf<Color>()
        var next: Color? = first
        while (next != null && colors.size < amount) {
            colors += next
            cover(next, 1)
            made.add(next, 1, source.restrictionOf(first), tag)
            next = neededColor(source.producesColors - colors, stillNeeded, context)
        }
    }

    private fun ManaSource.restrictionOf(color: Color?) = color?.let { colorRestrictions[it] } ?: restriction

    private fun cover(color: Color?, amount: Int) {
        val unit = if (color == null) ManaPool().addColorless(amount) else ManaPool().add(color, amount)
        stillNeeded = unit.payPartial(stillNeeded, context).remainingCost
    }
}
