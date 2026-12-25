package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class QuinjetTechnicianScenarioTest : ScenarioTestBase() {

    init {
        test("restricted mana pays a power-up but cannot cast a spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Quinjet Technician")
                .withCardOnBattlefield(1, "Molly Hayes, Runaway")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(1, "Shivan Dragon")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val technician = game.findPermanent("Quinjet Technician")!!
            val mana = cardRegistry.getCard("Quinjet Technician")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, technician, mana.id)).error shouldBe null
            game.resolveStack()
            (game.castSpell(1, "Shivan Dragon").error != null) shouldBe true
            val molly = game.findPermanent("Molly Hayes, Runaway")!!
            val powerUp = cardRegistry.getCard("Molly Hayes, Runaway")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, molly, powerUp.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(molly) shouldBe 5
        }
    }
}
