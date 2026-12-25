package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class BloodthirsterScenarioTest : ScenarioTestBase() {
    init {
        test("damage untaps Bloodthirster and opens a combat where only the other creature can attack that player") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Bloodthirster")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bloodthirster" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 14
            val demon = game.findPermanent("Bloodthirster")!!
            game.state.getEntity(demon)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.state.activePlayerId shouldBe game.player1Id
            game.declareAttackers(mapOf("Bloodthirster" to 2)).error shouldNotBe null
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        }
    }
}
