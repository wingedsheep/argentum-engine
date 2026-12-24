package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class DurnanOfTheYawningPortalScenarioTest : ScenarioTestBase() {
    init {
        test("the attack grants an undaunted cast from exile while keeping the green pip") {
            val durnan = "Durnan of the Yawning Portal"
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, durnan, summoningSickness = false)
                .withCardInLibrary(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf(durnan to 2)).error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            val bear = decision.options.single()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id).contains(bear) shouldBe true

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpellFromExile(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldBe bear
        }
    }
}
