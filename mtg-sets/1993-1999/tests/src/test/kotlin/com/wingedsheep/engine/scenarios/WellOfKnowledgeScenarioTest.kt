package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class WellOfKnowledgeScenarioTest : ScenarioTestBase() {
    init {
        test("only the active player can pay to draw in the draw step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Well of Knowledge")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Hill Giant")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Well of Knowledge")!!,
                cardRegistry.getCard("Well of Knowledge")!!.activatedAbilities[0].id
            )).error shouldNotBe null
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Well of Knowledge")!!,
                cardRegistry.getCard("Well of Knowledge")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Hill Giant") shouldBe true
            game.isInHand(1, "Hill Giant") shouldBe false
        }
    }
}
