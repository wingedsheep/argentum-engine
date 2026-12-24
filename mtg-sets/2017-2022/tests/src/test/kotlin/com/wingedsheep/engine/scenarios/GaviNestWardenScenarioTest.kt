package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class GaviNestWardenScenarioTest : ScenarioTestBase() {
    init {
        test("paying life voluntarily still uses the first cycle") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gavi, Nest Warden")
                .withCardInHand(1, "Street Wraith")
                .withCardInHand(1, "Lava Serpent")
                .withCardInLibrary(1, "Island")
                .build()
            val wraith = game.findCardsInHand(1, "Street Wraith").single()
            val choices = game.getLegalActions(1).mapNotNull { it.action as? CycleCard }.filter { it.cardId == wraith }
            choices.map { it.payPrintedCost }.toSet() shouldBe setOf(false, true)
            game.execute(choices.single { it.payPrintedCost }).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.cycleCard(1, "Lava Serpent").error shouldNotBe null
        }

        test("the free cycling permission is used by the first cycle of the turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gavi, Nest Warden")
                .withCardInHand(1, "Lava Serpent")
                .withCardInHand(1, "Drannith Stinger")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Plains")
                .build()
            game.cycleCard(1, "Lava Serpent").error shouldBe null
            game.resolveStack()
            game.cycleCard(1, "Drannith Stinger").error shouldNotBe null
            game.isInHand(1, "Drannith Stinger") shouldBe true
        }
    }
}
