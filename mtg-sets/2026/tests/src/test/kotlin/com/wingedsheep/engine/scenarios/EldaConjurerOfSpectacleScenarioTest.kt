package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EldaConjurerOfSpectacleScenarioTest : ScenarioTestBase() {

    init {
        test("declining demonstrate consumes the first nonlegendary creature spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Elda, Conjurer of Spectacle")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.findPermanents("Grizzly Bears").size shouldBe 2
        }
    }
}
