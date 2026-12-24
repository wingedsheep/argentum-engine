package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AllianceOfArmsScenarioTest : ScenarioTestBase() {
    init {
        test("a single contribution supplies both armies") {

            val game = scenario().withPlayers()
                .withCardInHand(1, "Alliance of Arms")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(2, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Alliance of Arms").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.answerYesNo(true).error shouldBe null
            game.chooseNumber(2).error shouldBe null
            val soldiers = game.findAllPermanents("Soldier Token")
            soldiers.groupingBy { game.state.projectedState.getController(it) }.eachCount() shouldBe
                mapOf(game.player1Id to 2, game.player2Id to 2)
        }
    }
}
