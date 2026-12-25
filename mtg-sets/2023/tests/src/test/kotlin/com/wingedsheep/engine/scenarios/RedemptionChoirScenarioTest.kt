package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RedemptionChoirScenarioTest : ScenarioTestBase() {

    init {
        test("the entering Choir supplies the third distinct power for coven") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Redemption Choir")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Redemption Choir").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(game.findCardsInGraveyard(1, "Forest")).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Forest") shouldBe true
        }
    }
}
