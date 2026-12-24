package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class KadenaSlinkingSorcererScenarioTest : ScenarioTestBase() {
    init {
        test("only the first face-down spell is free and its entry draws one card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kadena, Slinking Sorcerer")
                .withCardInHand(1, "Willbender")
                .withCardInHand(1, "Brine Elemental")
                .withCardInLibrary(1, "Island")
                .build()
            val first = game.findCardsInHand(1, "Willbender").single()
            val second = game.findCardsInHand(1, "Brine Elemental").single()
            game.execute(CastSpell(game.player1Id, first, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.execute(CastSpell(game.player1Id, second, castFaceDown = true)).error shouldNotBe null
        }
    }
}
