package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SapphireCharmScenarioTest : ScenarioTestBase() {
    init {
        test("the next upkeep draw remembers the targeted player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island")
                .withCardInHand(1, "Sapphire Charm")
                .withCardInLibrary(2, "Forest")
                .build()
            val targets = listOf(ChosenTarget.Player(game.player2Id))
            game.execute(CastSpell(
                game.player1Id,
                game.findCardsInHand(1, "Sapphire Charm").single(),
                targets,
                chosenModes = listOf(0),
                modeTargetsOrdered = listOf(targets)
            )).error shouldBe null
            game.resolveStack()
            game.handSize(2) shouldBe 0
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(2, "Forest") shouldBe true
        }
    }
}
