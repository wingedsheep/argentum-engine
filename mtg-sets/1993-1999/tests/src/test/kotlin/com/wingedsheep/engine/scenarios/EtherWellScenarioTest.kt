package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class EtherWellScenarioTest : ScenarioTestBase() {
    init {
        fun cast(creature: String): Pair<TestGame, com.wingedsheep.sdk.model.EntityId> {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ether Well")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(2, creature)
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            val id = game.findPermanent(creature)!!
            game.castSpell(1, "Ether Well", id).error shouldBe null
            game.resolveStack()
            return game to id
        }

        test("the caster, not the owner, may put a red creature on the bottom") {
            val (game, giant) = cast("Hill Giant")
            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe game.player1Id
            game.submitDecision(OptionChosenResponse(choice.id, 1)).error shouldBe null
            game.state.getLibrary(game.player2Id).last() shouldBe giant
        }

        test("a nonred creature goes on top with no choice") {
            val (game, bears) = cast("Grizzly Bears")
            game.state.pendingDecision shouldBe null
            game.state.getLibrary(game.player2Id).first() shouldBe bears
        }
    }
}
