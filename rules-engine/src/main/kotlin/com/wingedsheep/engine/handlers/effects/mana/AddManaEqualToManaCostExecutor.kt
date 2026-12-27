package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.lastKnownRead
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.effects.AddManaEqualToManaCostEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/** An amount of mana by type, null being colorless. */
private typealias Mana = Map<Color?, Int>

/**
 * Executor for [AddManaEqualToManaCostEffect]: reads the object's mana cost and lowers it to the ordinary
 * mana effects, with a [com.wingedsheep.sdk.scripting.effects.ChooseActionEffect] for the hybrid symbols.
 *
 * The options are the different amounts of mana the symbols can add up to, not one question per symbol:
 * {W/U}{W/U} asks once, between {W}{W}, {W}{U} and {U}{U}.
 */
class AddManaEqualToManaCostExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
) : EffectExecutor<AddManaEqualToManaCostEffect> {

    override val effectType = AddManaEqualToManaCostEffect::class

    override fun execute(
        state: GameState,
        effect: AddManaEqualToManaCostEffect,
        context: EffectContext,
    ): EffectResult {
        val cost = manaCostOf(effect.of, state, context) ?: return EffectResult.success(state)
        // Halves that add the same mana under a "colored mana is of this color instead" are no choice.
        val replacement = state.projectedState.coloredManaReplacement(context.effectControllerId ?: context.controllerId)
        val halves = cost.symbols.groupBy { it }.values.map { alike ->
            val ways = halvesOf(alike.first()).map { half -> half.mapKeys { (color, _) -> color?.let { replacement ?: it } } }.distinct()
            alike.map { ways }.reduce(::combined)
        }
        val (choices, fixed) = halves.partition { it.size > 1 }
        val questions = mutableListOf<List<Mana>>()
        for (choice in choices) {
            val joined = questions.lastOrNull()?.let { combined(it, choice) }
            if (joined != null && joined.size <= MAX_OPTIONS) questions[questions.lastIndex] = joined else questions += choice
        }

        val production = fixed.fold(emptyMap<Color?, Int>()) { total: Mana, only -> sum(total, only.single()) }
        val asked = questions.mapIndexed { index, options ->
            Effects.ChooseAction(
                options.map { EffectChoice("Add ${symbols(it)}", Effects.Composite(add(it))) },
                prompt = "Choose the mana to add" + if (questions.size > 1) " (${index + 1} of ${questions.size})" else "",
            )
        }
        val steps = add(production) + asked
        return if (steps.isEmpty()) EffectResult.success(state) else executeEffect(state, Effects.Composite(steps), context)
    }

    /**
     * The mana cost of the object [reference] names, as it is now or as it last existed (CR 608.2h). A copy
     * has the copied cost, and a face-down permanent has none (CR 708.2a). {X} is the announced number for a
     * spell on the stack (CR 107.3a).
     */
    private fun manaCostOf(reference: EffectTarget.SingleEntity, state: GameState, context: EffectContext): ManaCost? {
        val id = TargetResolutionUtils.resolveEntity(reference, context, state) ?: return null
        context.lastKnownRead(reference, id, state)?.let { departed ->
            if (departed.wasFaceDown) return null
            departed.copiableCard?.let { return it.manaCost }
        }
        val cost = predicateEvaluator.manaCostOf(state, id) ?: return null
        val x = state.getEntity(id)?.takeIf { id in state.stack }?.get<SpellOnStackComponent>()?.xValue
        return if (x == null) cost else cost.withXAs(x)
    }

    /** What one [symbol] can add: one entry, or one per half of a hybrid symbol (CR 106.8-106.11). */
    private fun halvesOf(symbol: ManaSymbol): List<Mana> = when (symbol) {
        is ManaSymbol.Colored -> listOf(mapOf(symbol.color to 1))
        is ManaSymbol.Phyrexian -> listOf(mapOf(symbol.color to 1))
        is ManaSymbol.HybridPair -> listOf(mapOf(symbol.color1 to 1), mapOf(symbol.color2 to 1))
        is ManaSymbol.MonocolorHybrid ->
            listOf(mapOf(symbol.color to 1), mapOf(null to if (symbol.colorlessAlternative) 1 else symbol.generic))
        is ManaSymbol.Generic -> listOf(mapOf(null to symbol.amount))
        ManaSymbol.Colorless, ManaSymbol.Snow -> listOf(mapOf(null to 1))
        ManaSymbol.X -> listOf(emptyMap())
    }

    /** Every different total of one of [first] with one of [second]. */
    private fun combined(first: List<Mana>, second: List<Mana>): List<Mana> =
        first.flatMap { a -> second.map { b -> sum(a, b) } }.distinct()

    private fun sum(a: Mana, b: Mana): Mana = (a.keys + b.keys).associateWith { (a[it] ?: 0) + (b[it] ?: 0) }

    /** Adding [mana], colors first. [AddManaOfChoiceEffect] tells the log what it added, in any type. */
    private fun add(mana: Mana): List<Effect> = ordered(mana).map { (color, amount) ->
        AddManaOfChoiceEffect(
            colorSet = ManaColorSet.Specific(setOf(color ?: Color.WHITE)),
            amount = DynamicAmount.Fixed(amount),
            output = if (color == null) ManaSymbol.Colorless else null,
        )
    }

    private fun symbols(mana: Mana): String = ordered(mana).joinToString("") { (color, amount) ->
        (color?.let { ManaSymbol.Colored(it) } ?: ManaSymbol.Colorless).toString().repeat(amount)
    }

    private fun ordered(mana: Mana): List<Pair<Color?, Int>> =
        mana.toList().filter { it.second > 0 }.sortedBy { (color, _) -> color?.ordinal ?: Color.entries.size }

    private companion object {
        /** The most options one question lists: what a player takes in at a glance. */
        const val MAX_OPTIONS = 8
    }
}
