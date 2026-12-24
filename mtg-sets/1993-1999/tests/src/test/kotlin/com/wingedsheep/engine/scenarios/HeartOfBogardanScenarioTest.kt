package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import io.kotest.matchers.shouldBe

class HeartOfBogardanScenarioTest : ScenarioTestBase() {
    init {
        cardRegistry.register(card("Animated Walker") {
            typeLine = "Creature Planeswalker — Test"
            power = 5
            toughness = 5
            startingLoyalty = 5
        })

        test("paying the upkeep ages the enchantment without creating a damage trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Heart of Bogardan")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val source = game.findPermanent("Heart of Bogardan")!!
            game.state.getEntity(source)!!.get<CountersComponent>()!!.getCount(CounterType.AGE) shouldBe 1
            game.getPendingDecision() shouldBe null
        }

        test("an unpaid second upkeep sacrifices before targeting and deals two to the player and their team") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Heart of Bogardan")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .build()
            val source = game.findPermanent("Heart of Bogardan")!!
            game.state = game.state.updateEntity(source) {
                it.with(CountersComponent(mapOf(CounterType.AGE to 1)))
            }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.isInGraveyard(2, "Heart of Bogardan") shouldBe true
            game.selectTargets(listOf(game.player1Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }

        test("a targeted planeswalker that is also a creature is dealt the damage once, with its controller's team") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Animated Walker")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Heart of Bogardan")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .build()
            val source = game.findPermanent("Heart of Bogardan")!!
            game.state = game.state.updateEntity(source) {
                it.with(CountersComponent(mapOf(CounterType.AGE to 1)))
            }
            val walker = game.findPermanent("Animated Walker")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectTargets(listOf(walker)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(walker)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY) shouldBe 3
            game.getLifeTotal(1) shouldBe 20
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
