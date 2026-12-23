package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KaradorGhostChieftainScenarioTest : ScenarioTestBase() {
    init {
        test("creatures in the graveyard reduce the cost and only one can be cast per turn") {

            val game = scenario().withPlayers()
                .withCardInHand(1, "Karador, Ghost Chieftain")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Giant Spider")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Savannah Lions")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Karador, Ghost Chieftain").error shouldBe null
            game.resolveStack()
            game.castSpellFromGraveyard(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            (game.castSpellFromGraveyard(1, "Grizzly Bears").error != null) shouldBe true
        }
    }
}
