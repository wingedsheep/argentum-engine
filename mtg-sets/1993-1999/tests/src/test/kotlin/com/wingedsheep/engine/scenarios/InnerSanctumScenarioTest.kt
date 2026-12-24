package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InnerSanctumScenarioTest : ScenarioTestBase() {
    init {
        test("upkeep costs two life for the first age counter and prevention protects only your creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Inner Sanctum")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardsInHand(1, "Lightning Bolt", 2)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            for (name in listOf("Grizzly Bears", "Hill Giant")) {
                game.castSpell(1, "Lightning Bolt", game.findPermanent(name)!!).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
