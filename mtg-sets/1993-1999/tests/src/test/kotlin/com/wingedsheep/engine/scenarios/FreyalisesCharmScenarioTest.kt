package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FreyalisesCharmScenarioTest : ScenarioTestBase() {
    init {
        test("may pay green mana when an opponent casts a black spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Freyalise's Charm")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInLibrary(2, "Plains")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInHand(1, "Dark Ritual")
                .build()

            game.castSpell(1, "Dark Ritual").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) {
                game.submitManaSourcesAutoPay().error shouldBe null
            }
            game.resolveStack()
            game.isInHand(2, "Plains") shouldBe true
        }
    }
}
