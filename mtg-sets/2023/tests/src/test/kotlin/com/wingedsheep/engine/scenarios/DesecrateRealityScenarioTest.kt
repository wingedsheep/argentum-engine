package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DesecrateRealityScenarioTest : ScenarioTestBase() {

    init {
        test("spending colorless mana returns the odd permanent while exiling the even target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Desecrate Reality")
                .withLandsOnBattlefield(1, "Wastes", 7)
                .withCardInGraveyard(1, "Centaur Courser")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val target = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Desecrate Reality", target).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Centaur Courser") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
