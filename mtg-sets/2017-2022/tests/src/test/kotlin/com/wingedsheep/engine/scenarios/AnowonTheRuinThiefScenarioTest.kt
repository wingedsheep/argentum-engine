package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AnowonTheRuinThiefScenarioTest : ScenarioTestBase() {

    private fun attack(millCard: String): TestGame {
        val game = scenario()
            .withPlayers("Attacker", "Defender")
            .withCardOnBattlefield(1, "Anowon, the Ruin Thief")
            .withCardOnBattlefield(1, "Prickly Boggart")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Swamp")
            .apply { repeat(6) { withCardInLibrary(2, millCard) } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(
            mapOf("Anowon, the Ruin Thief" to 2, "Prickly Boggart" to 2, "Grizzly Bears" to 2)
        ).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers().error shouldBe null
        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        return game
    }

    init {
        test("two Rogues mill for their combined damage and draw once for multiple creatures") {
            val game = attack("Walking Corpse")
            game.getLifeTotal(2) shouldBe 14
            // Two damage each from Anowon and the boosted Boggart. Bears adds no mill.
            game.findCardsInGraveyard(2, "Walking Corpse").size shouldBe 4
            game.handSize(1) shouldBe 1
        }

        test("milling only lands gives no draw") {
            val game = attack("Forest")
            game.findCardsInGraveyard(2, "Forest").size shouldBe 4
            game.handSize(1) shouldBe 0
        }
    }
}
