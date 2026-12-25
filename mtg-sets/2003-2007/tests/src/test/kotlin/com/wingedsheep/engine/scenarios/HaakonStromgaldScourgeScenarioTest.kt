package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HaakonStromgaldScourgeScenarioTest : ScenarioTestBase() {

    init {
        test("only the graveyard allows the cast and the battlefield grants Knight spells that permission") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Haakon, Stromgald Scourge")
                .withCardInGraveyard(1, "Haakon, Stromgald Scourge")
                .withCardInGraveyard(1, "Black Knight")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            (game.castSpell(1, "Haakon, Stromgald Scourge").error != null) shouldBe true
            game.isInHand(1, "Haakon, Stromgald Scourge") shouldBe true
            game.castSpellFromGraveyard(1, "Haakon, Stromgald Scourge").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Haakon, Stromgald Scourge") shouldBe true
            game.castSpellFromGraveyard(1, "Black Knight").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Black Knight") shouldBe true
        }
    }
}
