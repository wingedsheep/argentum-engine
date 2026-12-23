package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class WordOfUndoingScenarioTest : ScenarioTestBase() {
    init {
        test("return only the white Aura owned by the caster along with the creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Pacifism", "Grizzly Bears")
                .withCardAttachedTo(1, "Flight", "Grizzly Bears")
                .withCardAttachedTo(2, "Holy Strength", "Grizzly Bears")
                .withCardInHand(1, "Word of Undoing")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.castSpell(1, "Word of Undoing", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Pacifism") shouldBe true
            game.isInGraveyard(1, "Flight") shouldBe true
            game.isInGraveyard(2, "Holy Strength") shouldBe true
        }
    }
}
