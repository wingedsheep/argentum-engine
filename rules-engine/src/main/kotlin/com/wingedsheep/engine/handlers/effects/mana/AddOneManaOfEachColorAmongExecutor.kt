package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.mechanics.mana.ChosenTypeManaRestriction
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.lkiSnapshotFor
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.effects.AddOneManaOfEachColorAmongEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ManaColorSource
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import kotlin.reflect.KClass

/**
 * Executor for [AddOneManaOfEachColorAmongEffect].
 * "{T}: For each color among permanents you control, add one mana of that color."
 *
 * Unlike [AddManaOfColorAmongExecutor] (which lets the player pick one color), this adds
 * one mana of EVERY color found in the union of matching permanents' colors — simultaneously,
 * no choice. Colors are read from projected state so recolor effects are honored.
 */
class AddOneManaOfEachColorAmongExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult
) : EffectExecutor<AddOneManaOfEachColorAmongEffect> {

    override val effectType: KClass<AddOneManaOfEachColorAmongEffect> =
        AddOneManaOfEachColorAmongEffect::class

    override fun execute(
        state: GameState,
        effect: AddOneManaOfEachColorAmongEffect,
        context: EffectContext
    ): EffectResult {
        val availableColors = mutableSetOf<Color>()
        when (effect.colorSource) {
            ManaColorSource.MatchingPermanents -> {
                val projected = state.projectedState
                val matched = BattlefieldFilterUtils.findMatchingOnBattlefield(state, effect.filter, context, predicateEvaluator = predicateEvaluator)
                for (entityId in matched) {
                    val colors = projected.getColors(entityId)
                    for (colorName in colors) {
                        Color.entries.find { it.name == colorName }?.let { availableColors.add(it) }
                    }
                }
            }
            ManaColorSource.EnchantedManaCost -> {
                val reference = EffectTarget.EnchantedPermanent
                val host = TargetResolutionUtils.resolveEntity(reference, context, state)
                    ?: return EffectResult.success(state)
                // The cost is information about the host as it last existed (CR 608.2h).
                val cost = if (context.resolveTarget(reference, state) != null) {
                    predicateEvaluator.manaCostOf(state, host)
                } else {
                    val snapshot = context.lkiSnapshotFor(reference, host)
                        ?: state.getEntity(host)?.get<LastKnownPermanentComponent>()?.snapshot
                    snapshot?.takeUnless { it.wasFaceDown }?.copiableCard?.manaCost
                }
                return addSymbols(state, effect, context, cost?.symbols.orEmpty(), includeGeneric = true)
            }
            ManaColorSource.MilledSymbols -> return addSymbols(
                state, effect, context, context.milledAsCostManaCosts.flatMap { it.symbols }, includeGeneric = false
            )
            ManaColorSource.CraftedMaterials -> {
                // The exile-zone materials' colors: printed, unless an off-battlefield color
                // effect (Mycosynth Lattice) sets them.
                val materials = context.sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()
                materials?.exiledIds?.forEach { exiledId ->
                    availableColors.addAll(state.projectedState.colorSetOf(exiledId))
                }
            }
        }

        if (availableColors.isEmpty()) {
            return EffectResult.success(state)
        }

        val restriction = ChosenTypeManaRestriction.bind(effect.restriction, state, context.sourceId)
        val newState = state.updateEntity(context.controllerId) { container ->
            var manaPool = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
            val replacement = state.projectedState.coloredManaReplacement(context.effectControllerId ?: context.controllerId)
            for (original in availableColors) {
                val color = replacement ?: original
                manaPool = if (restriction != null) {
                    manaPool.addRestricted(color, 1, restriction)
                } else {
                    manaPool.add(color, 1)
                }
            }
            container.with(manaPool)
        }

        return EffectResult.success(newState)
    }

    /** Each hybrid symbol is a separate choice. Phyrexian symbols produce mana of their color. */
    private fun addSymbols(
        state: GameState,
        effect: AddOneManaOfEachColorAmongEffect,
        context: EffectContext,
        symbols: List<ManaSymbol>,
        includeGeneric: Boolean
    ): EffectResult {
        val production = symbols.mapNotNull { symbol ->
            if (includeGeneric && symbol is ManaSymbol.MonocolorHybrid) {
                val n = if (symbol.colorlessAlternative) 1 else symbol.generic
                return@mapNotNull Effects.ChooseAction(listOf(
                    EffectChoice("Add $n colorless mana", Effects.AddColorlessMana(n, effect.restriction)),
                    EffectChoice("Add ${symbol.color.name.lowercase()} mana", Effects.AddMana(symbol.color, restriction = effect.restriction))
                ))
            }
            val colors = symbol.colors
            when (colors.size) {
                0 -> if (includeGeneric && symbol.cmc > 0) Effects.AddColorlessMana(symbol.cmc, effect.restriction) else null
                1 -> Effects.AddMana(colors.single(), restriction = effect.restriction)
                else -> Effects.AddManaOfChoice(ManaColorSet.Specific(colors), restriction = effect.restriction)
            }
        }
        return if (production.isEmpty()) EffectResult.success(state)
        else executeEffect(state, CompositeEffect(production), context)
    }
}
