package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class AminatousAuguryScenarioTest : ScenarioTestBase() {
    init {
        test("a multitype spell leaves room for one more creature but not a third") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Aminatou's Augury")
                .withLandsOnBattlefield(1, "Island", 8)
                .withCardInLibrary(1, "Ornithopter")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.castSpell(1, "Aminatou's Augury").error shouldBe null
            game.resolveStack()
            game.castSpellFromExile(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.castSpellFromExile(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.castSpellFromExile(1, "Hill Giant").error shouldNotBe null
            game.isInExile(1, "Hill Giant") shouldBe true
        }
    }
}
