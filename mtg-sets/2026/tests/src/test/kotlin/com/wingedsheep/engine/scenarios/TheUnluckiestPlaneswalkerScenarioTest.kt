package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheUnluckiestPlaneswalkerScenarioTest : ScenarioTestBase() {

    init {
        test("minus three counts each Aura twice after discarding the hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Unluckiest Planeswalker")
                .withCardInHand(1, "Forest")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("The Unluckiest Planeswalker")!!
            val ability = cardRegistry.getCard("The Unluckiest Planeswalker")!!.script.activatedAbilities.get(1)
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Forest") shouldBe true
            game.handSize(1) shouldBe 0
        }
    }
}
