package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Strangling Soot — destroy target creature with toughness 3 or less; flashback {5}{R}.
 */
class StranglingSootScenarioTest : ScenarioTestBase() {
    init {
        test("destroys a small creature, then again from the graveyard via flashback") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Strangling Soot")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            game.castSpell(1, "Strangling Soot", wurm).error.shouldNotBeNull()

            game.castSpell(1, "Strangling Soot", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Strangling Soot") shouldBe true

            game.castSpellFromGraveyard(1, "Strangling Soot", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Strangling Soot") shouldBe true
            game.isOnBattlefield("Craw Wurm") shouldBe true
        }
    }
}
