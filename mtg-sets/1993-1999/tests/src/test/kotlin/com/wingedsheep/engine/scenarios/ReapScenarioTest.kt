package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class ReapScenarioTest : ScenarioTestBase() {
    init {
        test("the chosen opponent determines the target limit") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Black Knight")
                .withCardInHand(1, "Reap")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .build()
            val opponent = ChosenTarget.Player(game.player2Id)
            val cards = game.findCardsInGraveyard(1, "Forest").map { ChosenTarget.Card(it, game.player1Id, Zone.GRAVEYARD) }
            val reap = CastSpell(game.player1Id, game.findCardsInHand(1, "Reap").single(), listOf(opponent) + cards)
            game.execute(reap).error shouldNotBe null
            game.execute(reap.copy(targets = listOf(opponent, cards.first()))).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Forest").size shouldBe 1
        }
    }
}
