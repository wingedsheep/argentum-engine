package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DecompositionScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature's controller pays cumulative upkeep or sacrifices it and loses life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Scathe Zombies")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Decomposition")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(1, "Island")
                .build()
            val zombies = game.findPermanent("Scathe Zombies")!!
            game.castSpell(1, "Decomposition", zombies).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.state.getEntity(zombies)!!.get<CountersComponent>()!!.getCount(CounterType.AGE) shouldBe 1
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Scathe Zombies") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
