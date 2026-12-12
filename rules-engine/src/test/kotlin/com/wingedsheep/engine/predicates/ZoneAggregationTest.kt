package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class ZoneAggregationTest : ScenarioTestBase() {
    init {
        test("the same cards give the same aggregates on the battlefield and in the graveyard") {
            val board = scenario().withPlayers("Alice", "Bob")
            for (card in listOf("Grizzly Bears", "Grizzly Bears", "Hill Giant")) {
                board.withCardOnBattlefield(1, card).withCardInGraveyard(1, card)
            }
            val game = board.build()
            val context = EffectContext(sourceId = null, controllerId = game.player1Id)
            val evaluator = services.predicateEvaluator.amounts
            for (aggregation in Aggregation.entries) {
                val expected = when (aggregation) {
                    Aggregation.COUNT -> 3
                    Aggregation.SUM -> 8
                    Aggregation.MAX -> 4
                    Aggregation.MIN, Aggregation.DISTINCT_VALUES, Aggregation.DISTINCT_COLORS,
                    Aggregation.DISTINCT_CREATURE_TYPES, Aggregation.DISTINCT_NAMES,
                    Aggregation.DISTINCT_MANA_COSTS, Aggregation.LARGEST_SAME_NAME_GROUP -> 2
                    Aggregation.DISTINCT_TYPES, Aggregation.DISTINCT_PERMANENT_TYPES -> 1
                    Aggregation.DISTINCT_BASIC_LAND_SUBTYPES, Aggregation.DISTINCT_PLANESWALKER_SUBTYPES,
                    Aggregation.DISTINCT_COLOR_PAIRS, Aggregation.DISTINCT_COUNTER_TYPES -> 0
                }
                val property = CardNumericProperty.MANA_VALUE
                for (filter in listOf(GameObjectFilter.Creature, GameObjectFilter.Land)) {
                    val result = if (filter == GameObjectFilter.Creature) expected else 0
                    val battlefield = DynamicAmount.AggregateBattlefield(Player.You, filter, aggregation, property)
                    val graveyard = DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD, filter, aggregation, property)
                    withClue("$aggregation over ${filter.description}") {
                        evaluator.evaluate(game.state, battlefield, context) shouldBe result
                        evaluator.evaluate(game.state, graveyard, context) shouldBe result
                    }
                }
            }
        }
    }
}
