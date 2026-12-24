package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class BetrothedOfFireScenarioTest : ScenarioTestBase() {
    init {
        test("only sacrificing the enchanted creature pumps the rest of the team") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardAttachedTo(1, "Betrothed of Fire", "Hill Giant")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val activate = ActivateAbility(
                game.player1Id, game.findPermanent("Betrothed of Fire")!!,
                cardRegistry.getCard("Betrothed of Fire")!!.activatedAbilities.last().id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(giant))
            )
            game.execute(activate.copy(costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bear)))).error shouldNotBe null
            game.execute(activate).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.getPower(game.findPermanent("Llanowar Elves")!!) shouldBe 1
        }
    }
}
