package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SawhornNemesisScenarioTest : ScenarioTestBase() {

    init {
        test("damage aimed at the chosen player doubles") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sawhorn Nemesis")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sawhorn Nemesis").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            val opponent = game.state.activePlayers.indexOf(game.player2Id)
            game.submitDecision(OptionChosenResponse(choice.id, opponent)).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14
        }
    }
}
