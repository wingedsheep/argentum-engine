package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KrovikanVampireScenarioTest : ScenarioTestBase() {
    init {
        test("a slain blocker returns under the Vampire’s controller and dies when the Vampire leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Krovikan Vampire")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Llanowar Elves")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Krovikan Vampire" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Krovikan Vampire"))).error shouldBe null

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.castSpell(1, "Unsummon", game.findPermanent("Krovikan Vampire")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }

        test("the ability still returns the slain creature when the Vampire leaves in response") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Krovikan Vampire")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Llanowar Elves")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Krovikan Vampire" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Krovikan Vampire"))).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.stack.size shouldBe 1
            game.castSpell(1, "Unsummon", game.findPermanent("Krovikan Vampire")!!).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Krovikan Vampire") shouldBe true
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
        }
    }
}
