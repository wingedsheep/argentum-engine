package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class CruelEntertainmentScenarioTest : ScenarioTestBase() {
    init {
        test("the two targets control each other on their respective next turns") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cruel Entertainment")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Cruel Entertainment").single(),
                listOf(ChosenTarget.Player(game.player1Id), ChosenTarget.Player(game.player2Id)),
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<PlayerTurnHijackedComponent>()!!.controllerId shouldBe game.player2Id
            game.state.getEntity(game.player2Id)!!.get<PlayerTurnHijackedComponent>()!!.controllerId shouldBe game.player1Id
        }

        test("the other player makes the decisions of the controlled turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cruel Entertainment")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInLibrary(1, "Swamp").withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp").withCardInLibrary(2, "Swamp")
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Cruel Entertainment").single(),
                listOf(ChosenTarget.Player(game.player1Id), ChosenTarget.Player(game.player2Id)),
            )).error shouldBe null
            game.resolveStack()

            fun controllerOfTurn(player: EntityId) = game.state.getEntity(player)!!.get<PlayerTurnHijackedComponent>()
                ?.takeIf { it.state == PlayerTurnHijackedComponent.HijackState.ACTIVE }?.controllerId

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id
            controllerOfTurn(game.player2Id) shouldBe game.player1Id

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player1Id
            controllerOfTurn(game.player1Id) shouldBe game.player2Id
            controllerOfTurn(game.player2Id) shouldBe null
        }
    }
}
