package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JinxScenarioTest : ScenarioTestBase() {
    init {
        test("the land changes for this turn and the caster draws in the opponent's upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Mountain")
                .withCardInHand(1, "Jinx")
                .withCardInLibrary(1, "Forest")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val land = game.findPermanent("Mountain")!!
            game.castSpell(1, "Jinx", land).error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Plains"))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getSubtypes(land) shouldBe setOf("Plains")
            game.isInHand(1, "Forest") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.projectedState.getSubtypes(land) shouldBe setOf("Mountain")
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
