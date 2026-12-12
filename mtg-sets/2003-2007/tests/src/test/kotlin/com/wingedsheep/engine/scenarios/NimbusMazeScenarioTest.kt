package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Nimbus Maze — Each colour needs the other colour's basic land type. */
class NimbusMazeScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Nimbus Maze")!!,
            cardRegistry.getCard("Nimbus Maze")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("with neither type it only makes colorless") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nimbus Maze")
                .withCardOnBattlefield(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 1).error shouldNotBe null
            game.activate(game.player1Id, 2).error shouldNotBe null
            game.activate(game.player1Id, 0).error shouldBe null
        }

        test("an Island turns on white, not blue") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nimbus Maze")
                .withCardOnBattlefield(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 2).error shouldNotBe null
            game.activate(game.player1Id, 1).error shouldBe null
        }

        test("a Plains turns on blue, not white") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nimbus Maze")
                .withCardOnBattlefield(1, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 1).error shouldNotBe null
            game.activate(game.player1Id, 2).error shouldBe null
        }
    }
}
