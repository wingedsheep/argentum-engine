package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HeartlessHidetsuguScenarioTest : ScenarioTestBase() {

    init {
        test("damage uses each player’s separate life total rounded down") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Heartless Hidetsugu")
                .withLifeTotal(1, 15)
                .withLifeTotal(2, 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ogre = game.findPermanent("Heartless Hidetsugu")!!
            val ability = cardRegistry.getCard("Heartless Hidetsugu")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, ogre, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 8
            game.getLifeTotal(2) shouldBe 4
        }
    }
}
