package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class FreyaliseSupplicantScenarioTest : ScenarioTestBase() {
    init {
        test("half of an odd power rounds down after sacrifice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Freyalise Supplicant")
                .withCardOnBattlefield(1, "Hill Giant")
                .build()

            val ability = cardRegistry.getCard("Freyalise Supplicant")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Freyalise Supplicant")!!, ability.id,
                targets = listOf(ChosenTarget.Player(game.player2Id)),
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }
    }
}
