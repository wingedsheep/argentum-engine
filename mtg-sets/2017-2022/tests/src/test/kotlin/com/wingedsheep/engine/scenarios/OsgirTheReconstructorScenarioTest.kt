package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class OsgirTheReconstructorScenarioTest : ScenarioTestBase() {
    init {
        test("the announced X must match the artifact paid for and creates two copies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Osgir, the Reconstructor")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInGraveyard(1, "Sol Ring")
                .build()
            val relic = game.findCardsInGraveyard(1, "Sol Ring").single()
            val activation = ActivateAbility(
                game.player1Id, game.findPermanent("Osgir, the Reconstructor")!!,
                cardRegistry.getCard("Osgir, the Reconstructor")!!.activatedAbilities[1].id,
                xValue = 0,
                costPayment = AdditionalCostPayment(exiledCards = listOf(relic)),
            )
            game.execute(activation).error shouldNotBe null
            game.execute(activation.copy(xValue = 1)).error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Sol Ring").size shouldBe 2
            game.isInExile(1, "Sol Ring") shouldBe true
        }
    }
}
