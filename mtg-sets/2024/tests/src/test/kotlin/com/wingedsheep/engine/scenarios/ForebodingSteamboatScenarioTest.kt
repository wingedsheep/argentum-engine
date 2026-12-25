package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ForebodingSteamboatScenarioTest : ScenarioTestBase() {

    init {
        test("each player exiles an available nontoken creature until the Vehicle leaves") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Foreboding Steamboat")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Foreboding Steamboat").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            while (game.getPendingDecision() is SelectCardsDecision) {
                val choice = game.getPendingDecision() as SelectCardsDecision
                game.selectCards(choice.options).error shouldBe null
                game.resolveStack()
            }
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
        }
    }
}
