package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class ShatteredCryptScenarioTest : ScenarioTestBase() {
    init {
        test("returning two creatures loses two life") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Shattered Crypt")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .build()
            val cards = game.state.getGraveyard(game.player1Id)
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Shattered Crypt").single(),
                cards.map { ChosenTarget.Card(it, game.player1Id, Zone.GRAVEYARD) }, xValue = 2
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Hill Giant") shouldBe true
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
