package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CardMeasure
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [DynamicAmount.SumOfCollection] — a per-card [CardMeasure] summed over a pipeline collection.
 * The default measure is mana value (Palantír of Orthanc); [CardMeasure.ColoredManaSymbols] is
 * chroma over a chosen or revealed pile (Phosphorescent Feast, Sanity Grinding), whose rulings say
 * only mana costs count and hybrid symbols count for each of their colours.
 */
class CollectionSumMeasureTest : FunSpec({

    val you = EntityId.generate()

    fun stateWith(costs: List<String>): Pair<GameState, List<EntityId>> {
        var state = GameState().withEntity(you, ComponentContainer())
        val ids = costs.map { cost ->
            val id = EntityId.generate()
            state = state.withEntity(
                id,
                ComponentContainer()
                    .with(CardComponent(cardDefinitionId = cost, name = cost, manaCost = ManaCost.parse(cost),
                        typeLine = TypeLine(cardTypes = setOf(CardType.SORCERY)), ownerId = you))
                    .with(OwnerComponent(you))
            ).addToZone(ZoneKey(you, Zone.HAND), id)
            id
        }
        return state to ids
    }

    /** Evaluates [amount] with the cards at [chosen] (default: all of [costs]) stored as "revealed". */
    fun eval(costs: List<String>, amount: DynamicAmount, chosen: List<Int> = costs.indices.toList()): Int {
        val (state, ids) = stateWith(costs)
        val context = EffectContext(
            sourceId = null,
            controllerId = you,
            pipeline = PipelineState(storedCollections = mapOf("revealed" to chosen.map { ids[it] })),
        )
        return PredicateEvaluator(cardRegistry = CardRegistry()).amounts.evaluate(state, amount, context)
    }

    val greenPips = DynamicAmounts.manaSymbolsIn("revealed", Color.GREEN)

    test("the default measure is still the total mana value") {
        eval(listOf("{2}{G}", "{X}{R}", "{5}"), DynamicAmounts.manaValueSumOf("revealed")) shouldBe 9
        DynamicAmount.SumOfCollection("revealed").measure shouldBe CardMeasure.ManaValue
    }

    test("chroma sums the coloured pips of every card in the collection, hybrid included") {
        eval(listOf("{2}{G}{G}{G}", "{1}{B/G}{B/G}{B/G}", "{G/P}"), greenPips) shouldBe 7
    }

    test("generic, {X} and other colours count for nothing") {
        eval(listOf("{X}{4}", "{U}{U}", ""), greenPips) shouldBe 0
    }

    test("only cards in the collection are weighed") {
        eval(listOf("{G}", "{G}{G}", "{G}{G}{G}"), greenPips, chosen = listOf(0, 2)) shouldBe 4
        eval(listOf("{G}", "{G}{G}"), greenPips, chosen = emptyList()) shouldBe 0
    }

    test("a collection that was never stored is zero") {
        val (state, _) = stateWith(listOf("{G}"))
        PredicateEvaluator(cardRegistry = CardRegistry()).amounts
            .evaluate(state, greenPips, EffectContext(sourceId = null, controllerId = you)) shouldBe 0
    }
})
