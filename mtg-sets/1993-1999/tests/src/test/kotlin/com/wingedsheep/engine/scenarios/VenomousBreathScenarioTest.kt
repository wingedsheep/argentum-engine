package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VenomousBreathScenarioTest : ScenarioTestBase() {
    init {
        test("destroys a surviving combat partner at the end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wall of Wood")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Venomous Breath")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Wood" to listOf("Grizzly Bears"))).error shouldBe null
            game.passPriority()
            game.castSpell(1, "Venomous Breath", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Wall of Wood") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.isInGraveyard(2, "Wall of Wood") shouldBe true
        }
    }
}
