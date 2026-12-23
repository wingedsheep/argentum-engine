package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class ReinforcementsScenarioTest : ScenarioTestBase() {
    init {
        test("the caster orders the targeted creatures when the spell resolves") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Reinforcements")
                .withCardOnBattlefield(1, "Plains")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .build()
            val cards = game.state.getGraveyard(game.player1Id)
            val targets = cards.map { ChosenTarget.Card(it, game.player1Id, Zone.GRAVEYARD) }
            game.execute(CastSpell(game.player1Id, game.state.getHand(game.player1Id).single(), targets)).error shouldBe null
            game.resolveStack()
            val order = game.getPendingDecision() as ReorderLibraryDecision
            order.playerId shouldBe game.player1Id
            game.submitDecision(OrderedResponse(order.id, cards.reversed())).error shouldBe null
            game.state.getLibrary(game.player1Id).take(2) shouldBe cards.reversed()
        }
    }
}
