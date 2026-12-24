package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CarpetOfFlowersScenarioTest : ScenarioTestBase() {
    init {
        test("declining in the first main phase preserves the postcombat opportunity") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Carpet of Flowers")
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInLibrary(1, "Swamp")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val color = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(color.id, Color.GREEN)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.green shouldBe 2
        }

        test("adding mana in the first main phase suppresses the postcombat trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Carpet of Flowers")
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInLibrary(1, "Swamp")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val color = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(color.id, Color.RED)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.red shouldBe 2
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.hasPendingDecision() shouldBe false
            game.state.stack.size shouldBe 0
        }
    }
}
