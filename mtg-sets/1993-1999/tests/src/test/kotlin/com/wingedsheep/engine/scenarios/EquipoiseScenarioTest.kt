package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EquipoiseScenarioTest : ScenarioTestBase() {
    init {
        test("phases out only the excess, counted type by type") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Equipoise")
                .withLandsOnBattlefield(2, "Plains", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(game.player1Id)).error shouldBe null
            game.resolveStack()
            val islands = game.findPermanents("Island")
            game.selectCards(islands.take(2)).error shouldBe null
            game.resolveStack()
            // The lone artifact is all of the excess; without it, one creature each is no excess.
            game.findPermanents("Island") shouldBe islands.drop(2)
            game.isOnBattlefield("Ornithopter") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
