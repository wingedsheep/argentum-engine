package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DeathMutationScenarioTest : ScenarioTestBase() {
    init {
        test("the token count uses the destroyed creature mana value") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Death Mutation")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.castSpell(1, "Death Mutation", game.findPermanent("Serra Angel")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Serra Angel") shouldBe true
            game.findPermanents("Saproling Token").size shouldBe 5
        }
    }
}
