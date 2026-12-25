package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NYamiClassMotherShipScenarioTest : ScenarioTestBase() {

    init {
        test("crewing on the turn it enters allows a vigilant attack and a nonpermanent goes to hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "N'Yami-Class Mother Ship")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Shock")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "N'Yami-Class Mother Ship").error shouldBe null
            game.resolveStack()
            val ship = game.findPermanent("N'Yami-Class Mother Ship")!!
            game.execute(CrewVehicle(
                game.player1Id, ship, listOf(game.findPermanent("Hill Giant")!!)
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("N'Yami-Class Mother Ship" to 2)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(ship)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 15
            game.isInHand(1, "Shock") shouldBe true
        }
    }
}
