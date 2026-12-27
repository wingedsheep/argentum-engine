package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.AddOneManaOfEachColorAmongEffect
import com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect
import com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ManaColorSource
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * What a land's mana ability produces under every [ReplaceLandManaColor] it is subject to.
 *
 * Tapping the land is one event. Each replacement applies to it at most once, the player choosing
 * the order among those that apply (CR 616.1), so with two of them (a dual land under Reality
 * Twist, Infernal Darkness beside Ritual of Subdual) the player picks between the outcomes. The
 * manual tap, the auto-pay solver and "mana a land could produce" all read the outcomes here.
 *
 * A mana type is a [Color], or null for colorless.
 */
internal object LandManaReplacement {

    /** The replacements [landId] is subject to, printed and granted, in battlefield order. */
    fun rulesFor(
        state: GameState, landId: EntityId, cardRegistry: CardRegistry, predicateEvaluator: PredicateEvaluator,
    ): List<ReplaceLandManaColor> {
        var matched: MutableList<ReplaceLandManaColor>? = null
        for (entityId in state.getBattlefield() + state.turnOrder) {
            val printed = state.functioningPrintedStatics(entityId, cardRegistry)
            // Granted statics too: a durational or indefinite rule (Deep Water, Quarum Trench Gnomes) or a
            // turn-wide one held by a player lives only in the grant store, not in the layer projection.
            val granted = state.projectedState.liveStaticGrantsOn(entityId)
            for (static in if (granted.isEmpty()) printed else printed + granted) {
                val rule = static as? ReplaceLandManaColor ?: continue
                val controller = state.projectedState.getController(entityId)
                    ?: entityId.takeIf { it in state.turnOrder } ?: continue
                val context = PredicateContext(controllerId = controller, sourceId = entityId)
                if (predicateEvaluator.matches(state, state.projectedState, landId, rule.filter, context)) {
                    (matched ?: mutableListOf<ReplaceLandManaColor>().also { matched = it }).add(rule)
                }
            }
        }
        return matched ?: emptyList()
    }

    /** Every type a land can end up producing when it would produce one of [types]. */
    fun producible(types: Set<Color?>, rules: List<ReplaceLandManaColor>): Set<Color?> =
        if (rules.isEmpty()) types
        else types.flatMapTo(linkedSetOf()) { type -> outcomes(setOf(type), rules).map { it.getValue(type) } }

    /**
     * The effects [effect] can become, one per outcome the player can choose; [effect] itself when
     * nothing changes. Unless a rule replaces the amount, it is kept. Spending restrictions, riders and non-mana parts are kept.
     * Several mana of one ability are replaced together. [resolve] reads a choice's colors.
     */
    fun alternatives(
        effect: Effect, rules: List<ReplaceLandManaColor>, resolve: (ManaColorSet) -> Set<Color>,
    ): List<Effect> {
        if (rules.isEmpty()) return listOf(effect)
        val leaves = manaLeaves(effect)
        val types = leaves.flatMapTo(linkedSetOf()) { typesOf(it, resolve) }
        if (types.isEmpty()) return listOf(effect)
        val outcomes = outcomes(types, rules)
        val singleMana = rules.any { it.singleMana }
        if (!singleMana && outcomes.all { outcome -> outcome.all { (from, to) -> from == to } }) return listOf(effect)
        leaves.singleOrNull()?.let { leaf ->
            return leafAlternatives(leaf, outcomes, resolve, singleMana).map { alternative -> rewrite(effect) { alternative }!! }
        }
        if (outcomes.all { it.values.toSet().size == 1 }) {
            merged(effect)?.let { return alternatives(it, rules, resolve) }
        }
        return outcomes.map { outcome ->
            rewrite(effect) { oneOf(leafAlternatives(it, listOf(outcome), resolve, singleMana)) }!!
        }.distinct()
    }

    /** How many separate mana-producing parts [effect] has. */
    fun leafCount(effect: Effect): Int = manaLeaves(effect).size

    /** [alternatives] as one effect: the player chooses as it resolves. */
    fun oneOf(alternatives: List<Effect>): Effect = alternatives.singleOrNull()
        ?: ModalEffect(alternatives.map { Mode.noTarget(it) }, countsAsModalSpell = false)

    /** The colors an effect from [alternatives] lets a pre-announced mana color pick between. */
    fun announceableColors(effect: Effect): Set<Color> = manaLeaves(effect).flatMapTo(linkedSetOf()) { leaf ->
        when (leaf) {
            is AddManaEffect -> setOf(leaf.color)
            is AddManaOfChoiceEffect -> (leaf.colorSet as? ManaColorSet.Specific)?.colors
                ?.takeIf { leaf.output == null }.orEmpty()
            else -> emptySet()
        }
    }

    /** Each way the replacements can turn all of [types] into what is produced, over every order. */
    private fun outcomes(types: Set<Color?>, rules: List<ReplaceLandManaColor>): List<Map<Color?, Color?>> {
        val distinct = rules.distinctBy { Triple(it.produces, it.replaces, it.coloredOnly) }
        val results = linkedSetOf<Map<Color?, Color?>>()
        val seen = hashSetOf<Pair<Map<Color?, Color?>, Set<Int>>>()
        fun apply(current: Map<Color?, Color?>, remaining: Set<Int>) {
            if (!seen.add(current to remaining)) return
            var replaced = false
            for (index in remaining) {
                val rule = distinct[index]
                if (current.values.none { rule.replacesType(it) }) continue
                replaced = true
                val products = when (val produces = rule.produces) {
                    null -> Color.entries
                    is ManaSymbol.Colored -> listOf(produces.color)
                    else -> listOf(null)
                }
                for (product in products) {
                    apply(current.mapValues { (_, type) -> if (rule.replacesType(type)) product else type }, remaining - index)
                }
            }
            if (!replaced) results += current
        }
        apply(types.associateWith { it }, distinct.indices.toSet())
        return results.toList()
    }

    private fun ReplaceLandManaColor.replacesType(type: Color?): Boolean =
        !(coloredOnly && type == null) && (replaces == null || type == replaces)

    private fun typesOf(leaf: Effect, resolve: (ManaColorSet) -> Set<Color>): Set<Color?> = when (leaf) {
        is AddManaEffect -> setOf(leaf.color)
        is AddColorlessManaEffect -> setOf(null)
        is AddManaOfChoiceEffect -> resolve(leaf.colorSet)
        is AddDynamicManaEffect -> leaf.allowedColors
        is AddOneManaOfEachColorAmongEffect -> Color.entries.toSet()
        else -> emptySet()
    }

    private fun leafAlternatives(
        original: Effect, outcomes: List<Map<Color?, Color?>>, resolve: (ManaColorSet) -> Set<Color>,
        singleMana: Boolean,
    ): List<Effect> {
        val types = typesOf(original, resolve)
        if (types.isEmpty() || (!singleMana && outcomes.all { outcome -> types.all { outcome.getValue(it) == it } })) {
            return listOf(original)
        }
        // Preserve a color choice that determines the amount, even when the output is fixed.
        val leaf = if (singleMana && original is AddManaOfChoiceEffect)
            original.copy(amount = original.amount.atMostOne()) else original
        val products = outcomes.flatMapTo(linkedSetOf()) { outcome -> types.map { outcome.getValue(it) } }
        if (leaf is AddManaOfChoiceEffect) {
            if (leaf.amount.readsChosenColor()) {
                // The amount follows the color first chosen (Nykthos), so that choice stays.
                if (products.size == 1) return listOf(leaf.copy(output = symbol(products.first())))
                return types.filterNotNull().flatMap { chosen ->
                    outcomes.map { it.getValue(chosen) }.distinct().map { product ->
                        leaf.copy(colorSet = ManaColorSet.Specific(setOf(chosen)), output = symbol(product).takeIf { product != chosen })
                    }
                }
            }
            return listOfNotNull(
                products.filterNotNull().toSet().takeIf { it.isNotEmpty() }
                    ?.let { leaf.copy(colorSet = ManaColorSet.Specific(it)) },
                if (null in products) leaf.copy(
                    colorSet = ManaColorSet.Specific(setOf(types.first()!!)), output = ManaSymbol.Colorless
                ) else null,
            )
        }
        val production = productionOf(leaf) ?: return listOf(leaf)
        return if (singleMana) production.copy(amount = production.amount.atMostOne()).of(products)
        else production.of(products)
    }

    // A zero-mana event must stay zero (e.g. a land that counts creatures when there are none).
    private fun DynamicAmount.atMostOne(): DynamicAmount = when (this) {
        is DynamicAmount.Fixed -> DynamicAmount.Fixed(minOf(1, amount))
        else -> DynamicAmount.Min(this, DynamicAmount.Fixed(1))
    }

    /** The one amount of mana [leaf] adds, or null when it can't be read as one (its color sets the amount). */
    private fun productionOf(leaf: Effect): Production? = when (leaf) {
        is AddManaEffect -> Production(leaf.amount, leaf.restriction, leaf.riders, leaf.expiry)
        is AddColorlessManaEffect -> Production(leaf.amount, leaf.restriction, leaf.riders, leaf.expiry)
        is AddManaOfChoiceEffect ->
            if (leaf.amount.readsChosenColor() || leaf.recipient != com.wingedsheep.sdk.scripting.targets.EffectTarget.Controller) null
            else Production(leaf.amount, leaf.restriction, leaf.riders)
        is AddDynamicManaEffect -> Production(
            if (leaf.differentColors) DynamicAmount.Min(leaf.amountSource, DynamicAmount.Fixed(leaf.allowedColors.size))
            else leaf.amountSource,
            leaf.restriction, expiry = leaf.expiry
        )
        is AddOneManaOfEachColorAmongEffect -> when (leaf.colorSource) {
            // As much mana as there were colors, all of it the one color (Tarnation Vista).
            ManaColorSource.MatchingPermanents -> Production(
                DynamicAmount.AggregateBattlefield(Player.Each, leaf.filter, Aggregation.DISTINCT_COLORS), leaf.restriction
            )
            // Only a crafted artifact creature makes mana this way, never a land.
            ManaColorSource.CraftedMaterials, ManaColorSource.MilledSymbols, ManaColorSource.EnchantedManaCost -> null
        }
        else -> null
    }

    private data class Production(
        val amount: DynamicAmount,
        val restriction: ManaRestriction?,
        val riders: Set<ManaSpellRider> = emptySet(),
        val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
    ) {
        fun of(products: Set<Color?>): List<Effect> {
            val colors = products.filterNotNull().toSet()
            val colored = when {
                // A color choice has no expiry of its own to carry.
                colors.size > 1 && expiry == ManaExpiry.END_OF_TURN ->
                    listOf(AddManaOfChoiceEffect(ManaColorSet.Specific(colors), amount, restriction, riders))
                else -> colors.map { AddManaEffect(it, amount, restriction, expiry, riders) }
            }
            return if (null in products) colored + AddColorlessManaEffect(amount, restriction, riders, expiry) else colored
        }
    }

    /**
     * [effect] with its several mana added as one ({R}{G} becomes two mana), for when they all turn into the
     * same type anyway; null when they are spent under different rules or sit in different branches.
     */
    private fun merged(effect: Effect): Effect? {
        if (effect !is CompositeEffect) return null
        val direct = effect.effects.filter(::isManaLeaf)
        if (direct.size != leafCount(effect)) return null
        val productions = direct.map { productionOf(it) ?: return null }
        if (productions.map { it.copy(amount = DynamicAmount.Fixed(0)) }.distinct().size != 1) return null
        val fixed = productions.map { (it.amount as? DynamicAmount.Fixed)?.amount }
        val total = if (null !in fixed) DynamicAmount.Fixed(fixed.sumOf { it!! })
            else productions.map { it.amount }.reduce { left, right -> DynamicAmount.Add(left, right) }
        // Any type stands in: every one of them is replaced by the same outcome.
        val stand = (direct.first() as? AddManaEffect)?.color ?: (direct.firstNotNullOfOrNull { it as? AddManaEffect })?.color
        val whole = productions.first().copy(amount = total).of(setOf(stand)).single()
        var placed = false
        return rewrite(effect) { if (placed) null else whole.also { placed = true } }
    }

    private fun isManaLeaf(effect: Effect): Boolean =
        effect is AddManaEffect || effect is AddColorlessManaEffect || effect is AddManaOfChoiceEffect ||
            effect is AddDynamicManaEffect || effect is AddOneManaOfEachColorAmongEffect

    private fun manaLeaves(effect: Effect): List<Effect> = when (effect) {
        is CompositeEffect -> effect.effects.flatMap(::manaLeaves)
        is GatedEffect -> manaLeaves(effect.then) + effect.otherwise?.let(::manaLeaves).orEmpty()
        is ModalEffect -> effect.modes.flatMap { manaLeaves(it.effect) }
        is ChooseColorThenEffect -> manaLeaves(effect.then)
        is AnyPlayerMayPayEffect ->
            listOfNotNull(effect.consequence, effect.consequenceIfNonePaid).flatMap(::manaLeaves)
        else -> if (isManaLeaf(effect)) listOf(effect) else emptyList()
    }

    /** Rewrite every mana-producing part; null drops it from its sequence. */
    private fun rewrite(effect: Effect, transform: (Effect) -> Effect?): Effect? = when (effect) {
        is CompositeEffect -> effect.copy(effects = effect.effects.mapNotNull { rewrite(it, transform) })
        is GatedEffect -> effect.copy(
            then = rewrite(effect.then, transform) ?: effect.then,
            otherwise = effect.otherwise?.let { rewrite(it, transform) },
        )
        is ModalEffect -> effect.copy(modes = effect.modes.map { it.copy(effect = rewrite(it.effect, transform) ?: it.effect) })
        is ChooseColorThenEffect -> effect.copy(then = rewrite(effect.then, transform) ?: effect.then)
        is AnyPlayerMayPayEffect -> effect.copy(
            consequence = effect.consequence?.let { rewrite(it, transform) },
            consequenceIfNonePaid = effect.consequenceIfNonePaid?.let { rewrite(it, transform) },
        )
        else -> if (isManaLeaf(effect)) transform(effect) else effect
    }

    private fun symbol(type: Color?): ManaSymbol = if (type == null) ManaSymbol.Colorless else ManaSymbol.Colored(type)
}

/**
 * True when the amount depends on the color the mana ability picks (Nykthos, Shrine to Nyx's
 * "devotion to that color"), so it must be sized per color rather than once.
 */
internal fun DynamicAmount.readsChosenColor(): Boolean = when (this) {
    is DynamicAmount.DevotionTo -> ofChosenColor
    // A one-mana replacement caps the land's own amount: min(devotion to that color, 1).
    is DynamicAmount.Min -> left.readsChosenColor() || right.readsChosenColor()
    else -> false
}
