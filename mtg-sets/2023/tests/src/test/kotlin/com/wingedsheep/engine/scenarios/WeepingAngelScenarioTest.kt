package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WeepingAngelScenarioTest : ScenarioTestBase() {
    init {
        test("casting an opposing creature leaves just the artifact until cleanup") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Weeping Angel")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val angel = game.findPermanent("Weeping Angel")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.isCreature(angel) shouldBe false
            game.state.projectedState.hasType(angel, "ARTIFACT") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.isCreature(angel) shouldBe true
        }

        test("first strike sends a blocker to its library without damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Weeping Angel")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Weeping Angel" to 2)).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Weeping Angel"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.findCardsInLibrary(2, "Hill Giant").size shouldBe 1
            game.isOnBattlefield("Weeping Angel") shouldBe true
        }
    }
}
