package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarchesasDecreeScenarioTest : ScenarioTestBase() {
    init {
        test("Marchesa's Decree makes its controller the monarch on entry") {
            val game = scenario()
                .withPlayers("Marchesa", "Rival")
                .withCardInHand(1, "Marchesa's Decree")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Marchesa's Decree").error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player1Id
        }

        test("each attack on you or your planeswalker costs the attacker life even after you lose the crown") {
            val game = scenario()
                .withPlayers("Marchesa", "Rival")
                .withCardOnBattlefield(1, "Marchesa's Decree")
                .withCardOnBattlefield(1, "Liliana Vess")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.state = game.state.copy(monarch = game.player2Id)

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackersWithPermanentTargets(
                playerAttackers = mapOf("Grizzly Bears" to 1),
                permanentAttackers = mapOf("Savannah Lions" to "Liliana Vess")
            ).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
