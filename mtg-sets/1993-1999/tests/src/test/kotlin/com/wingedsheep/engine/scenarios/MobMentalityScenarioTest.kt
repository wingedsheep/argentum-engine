package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MobMentalityScenarioTest : ScenarioTestBase() {

    init {
        test("all non-Walls attacking produces one boost and ignores a Wall staying back") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Wall of Wood")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Mob Mentality")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Mob Mentality", bears).error shouldBe null
            game.resolveStack()
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
        }

        test("one non-Wall creature staying back means no boost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Mob Mentality")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Mob Mentality", bears).error shouldBe null
            game.resolveStack()
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 2
        }
    }
}
