package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KoskunFallsScenarioTest : ScenarioTestBase() {
    init {
        test("only creatures you control can be tapped to keep the Falls") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Koskun Falls")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).options.single() shouldBe bear
            game.selectCards(listOf(bear)).error shouldBe null
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe true
            game.isOnBattlefield("Koskun Falls") shouldBe true
        }

        test("with no creature to tap the Falls are sacrificed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Koskun Falls")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Koskun Falls") shouldBe true
        }
    }
}
