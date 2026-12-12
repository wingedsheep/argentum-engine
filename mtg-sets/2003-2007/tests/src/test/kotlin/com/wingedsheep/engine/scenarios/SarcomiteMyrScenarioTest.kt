package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/** Sarcomite Myr — Two ways to spend {2}: fly, or cash in for a card. */
class SarcomiteMyrScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Sarcomite Myr")!!,
            cardRegistry.getCard("Sarcomite Myr")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("{2} gives flying until end of turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sarcomite Myr")
                .withLandsOnBattlefield(1, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Sarcomite Myr")!!, Keyword.FLYING) shouldBe true
        }

        test("{2} and a sacrifice draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sarcomite Myr")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 1).error shouldBe null
            game.isInGraveyard(1, "Sarcomite Myr") shouldBe true
            game.resolveStack()
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
