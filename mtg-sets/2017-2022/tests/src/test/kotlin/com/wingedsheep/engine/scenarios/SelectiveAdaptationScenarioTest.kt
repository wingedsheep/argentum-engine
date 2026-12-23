package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class SelectiveAdaptationScenarioTest : ScenarioTestBase() {
    init {
        test("choose distinct qualifying cards then put exactly one onto the battlefield") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Selective Adaptation")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardInLibrary(1, "Serra Angel")
                .withCardInLibrary(1, "Wind Drake")
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpell(1, "Selective Adaptation").error shouldBe null
            game.resolveStack()
            val angel = game.findCardsInLibrary(1, "Serra Angel").single()
            game.selectCards(listOf(angel)).error shouldBe null
            game.resolveStack()
            game.findPermanent("Serra Angel") shouldNotBe null
            game.isInHand(1, "Wind Drake") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
        }
    }
}
