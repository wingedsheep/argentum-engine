package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * With several permanents each granting an alternative cost, the player chooses which one to pay
 * (CR 118.9a: only one applies): each is its own legal cast, and the cast pays the one it names.
 */
class GrantedAlternativeCostChoiceTest : ScenarioTestBase() {
    private fun granter(name: String, cost: String) = card(name) {
        manaCost = "{3}"
        typeLine = "Artifact"
        staticAbility { ability = GrantAlternativeCastingCost(cost = cost) }
    }

    init {
        cardRegistry.register(granter("Red Granter", "{R}"))
        cardRegistry.register(granter("Red Granter Twin", "{R}"))
        cardRegistry.register(granter("Two Mana Granter", "{2}"))

        fun board(vararg granters: String, mountains: Int = 0, wastes: Int = 0): TestGame {
            var s = scenario().withPlayers().withCardInHand(1, "Hill Giant")
            granters.forEach { s = s.withCardOnBattlefield(1, it) }
            if (mountains > 0) s = s.withLandsOnBattlefield(1, "Mountain", mountains)
            if (wastes > 0) s = s.withLandsOnBattlefield(1, "Forest", wastes)
            return s.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
        }

        fun TestGame.offers() = getLegalActions(1).filter { it.actionType == "CastWithAlternativeCost" }

        test("each granted cost is offered, and the chosen one is what gets paid") {
            val game = board("Two Mana Granter", "Red Granter", mountains = 2)
            game.offers().map { it.manaCostString } shouldContainExactlyInAnyOrder listOf("{2}", "{R}")

            val cheap = game.offers().single { it.manaCostString == "{R}" }.action as CastSpell
            cheap.alternativeCostSource shouldBe game.findPermanent("Red Granter")
            game.execute(cheap).error shouldBe null
            game.state.getBattlefield().count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 1
        }

        test("a grant that can't be paid doesn't hide one that can") {
            val game = board("Red Granter", "Two Mana Granter", wastes = 2)
            game.offers().map { it.manaCostString } shouldBe listOf("{2}")
            game.execute(game.offers().single().action).error shouldBe null
        }

        test("a cost with nothing to select is still named on the button") {
            cardRegistry.register(card("Energy Granter") {
                manaCost = "{3}"
                typeLine = "Artifact"
                staticAbility {
                    ability = GrantAlternativeCastingCost(
                        cost = "{0}",
                        additionalCosts = listOf(Costs.additional.PayPlayerCounters(CounterType.ENERGY, 1)),
                    )
                }
            })
            val game = board("Energy Granter")
            game.state = game.state.updateEntity(game.player1Id) { it.with(CountersComponent(mapOf(CounterType.ENERGY to 1))) }
            game.offers().single().description shouldBe "Cast Hill Giant (pay {E})"
        }

        test("two sources of the same cost are one offer") {
            board("Red Granter", "Red Granter Twin", mountains = 1).offers().size shouldBe 1
        }

        test("evoke and an ordinary grant at the same price stay distinct") {
            cardRegistry.register(card("Evoke Granter") {
                manaCost = "{3}"
                typeLine = "Artifact"
                staticAbility { ability = GrantAlternativeCastingCost(cost = "{R}", asEvokeFromHand = true) }
            })
            val game = board("Red Granter", "Evoke Granter", mountains = 1)
            val offers = game.offers()
            offers.map { (it.action as CastSpell).alternativeCostSource } shouldContainExactlyInAnyOrder
                listOf(game.findPermanent("Red Granter"), game.findPermanent("Evoke Granter"))
            val evoke = offers.single { "evoke" in it.description }.action as CastSpell
            evoke.alternativeCostSource shouldBe game.findPermanent("Evoke Granter")
            game.execute(evoke).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }

        test("naming a permanent that grants nothing is refused") {
            val game = board("Red Granter", mountains = 1)
            val cast = game.offers().single().action as CastSpell
            game.execute(cast.copy(alternativeCostSource = game.findPermanent("Mountain"))).error shouldNotBe null
        }
    }
}
