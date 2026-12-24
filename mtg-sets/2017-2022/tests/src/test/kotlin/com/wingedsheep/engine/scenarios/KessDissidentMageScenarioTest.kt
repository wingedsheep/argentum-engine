package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class KessDissidentMageScenarioTest : ScenarioTestBase() {
    init {
        test("a graveyard spell is exiled and the second cast is refused") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kess, Dissident Mage")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInGraveyard(1, "Divination")
                .withCardInGraveyard(1, "Divination")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Llanowar Elves")
                .build()
            game.castSpellFromGraveyard(1, "Divination").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Divination") shouldBe true
            game.castSpellFromGraveyard(1, "Divination").error shouldNotBe null
        }
    }
}
