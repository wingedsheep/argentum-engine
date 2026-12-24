package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OrzhovAdvokistScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent who takes the counters can't attack you until your next turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orzhov Advokist")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
                .withActivePlayer(1).inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.state.activePlayerId shouldBe game.player2Id
            game.getLegalActions(2).none { it.actionType == "DeclareAttackers" && it.validAttackers.orEmpty().isNotEmpty() } shouldBe true
        }
    }
}
