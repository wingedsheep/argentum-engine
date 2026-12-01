package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Power and toughness aggregated over a non-battlefield zone — `ZoneQuery.sumPower()` /
 * `sumToughness()` / `maxPower()`. A characteristic-defining ability functions in every zone
 * (CR 604.3), so a `*` creature card in a graveyard or exile counts what its CDA says there, not
 * its printed `0` (Sutured Ghoul's first ruling: an exiled Dungrove Elder counts its Forests).
 */
class ZoneStatAggregationTest : FunSpec({

    val you = EntityId.generate()

    /** "Its power and toughness are each equal to the number of cards in your graveyard." */
    val graveyardCount = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).count()

    fun graveyardOf(vararg stats: CreatureStats?): GameState {
        var state = GameState().withEntity(you, ComponentContainer())
        stats.forEachIndexed { i, s ->
            val id = EntityId.generate()
            val container = ComponentContainer()
                .with(
                    CardComponent(
                        cardDefinitionId = "card-$i",
                        name = "Card $i",
                        manaCost = ManaCost.parse("{1}"),
                        typeLine = TypeLine(cardTypes = setOf(if (s == null) CardType.SORCERY else CardType.CREATURE)),
                        baseStats = s,
                        ownerId = you
                    )
                )
                .with(OwnerComponent(you))
            state = state.withEntity(id, container).addToZone(ZoneKey(you, Zone.GRAVEYARD), id)
        }
        return state
    }

    val evaluator = PredicateEvaluator(cardRegistry = CardRegistry())
    val creatures = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature)
    fun GameState.read(amount: com.wingedsheep.sdk.scripting.values.DynamicAmount) =
        evaluator.amounts.evaluate(this, amount, EffectContext(sourceId = null, controllerId = you))

    test("sums printed power and toughness") {
        val state = graveyardOf(CreatureStats(2, 2), CreatureStats(3, 4), null)
        state.read(creatures.sumPower()) shouldBe 5
        state.read(creatures.sumToughness()) shouldBe 6
    }

    test("a star creature card counts its characteristic-defining ability, not its printed 0") {
        // Three cards in the graveyard, so the CDA card is a 3/4 there.
        val state = graveyardOf(CreatureStats(2, 2), CreatureStats(CharacteristicValue.dynamic(graveyardCount), CharacteristicValue.dynamic(graveyardCount, 1)), null)
        state.read(creatures.sumPower()) shouldBe 5
        state.read(creatures.sumToughness()) shouldBe 6
        state.read(creatures.maxPower()) shouldBe 3
    }

    test("an empty zone sums to zero") {
        graveyardOf().read(creatures.sumPower()) shouldBe 0
    }
})
