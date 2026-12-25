package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HorizonOfProgressScenarioTest : ScenarioTestBase() {

    init {
        test("sacrificing the land draws one card without paying life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Horizon of Progress")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Horizon of Progress")!!
            val ability = cardRegistry.getCard("Horizon of Progress")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Horizon of Progress") shouldBe true
            game.handSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
