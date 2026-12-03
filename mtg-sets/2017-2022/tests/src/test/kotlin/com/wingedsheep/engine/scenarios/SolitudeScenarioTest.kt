package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class SolitudeScenarioTest : ScenarioTestBase() {

    private fun solitudeGame() = scenario()
        .withPlayers("Caster", "Defender")
        .withCardInHand(1, "Solitude")
        .withLandsOnBattlefield(1, "Plains", 5)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("exiles the targeted creature and its controller gains life equal to its power") {
            val game = solitudeGame()
            game.castSpell(1, "Solitude").error shouldBe null
            if (game.hasPendingDecision() && game.getPendingDecision() !is ChooseTargetsDecision) {
                game.submitManaSourcesAutoPay()
            }
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()

            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.getLifeTotal(2) shouldBe 22
            game.getLifeTotal(1) shouldBe 20
            game.isOnBattlefield("Solitude") shouldBe true
        }

        test("choosing no target resolves without effect") {
            val game = solitudeGame()
            game.castSpell(1, "Solitude").error shouldBe null
            if (game.hasPendingDecision() && game.getPendingDecision() !is ChooseTargetsDecision) {
                game.submitManaSourcesAutoPay()
            }
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) game.skipTargets().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Solitude") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
