package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NecratogScenarioTest : ScenarioTestBase() {
    init {
        test("the top creature is exiled automatically below a land as an activation cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Necratog")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Necratog")!!,
                cardRegistry.getCard("Necratog")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Necratog")!!) shouldBe 3
        }
    }
}
