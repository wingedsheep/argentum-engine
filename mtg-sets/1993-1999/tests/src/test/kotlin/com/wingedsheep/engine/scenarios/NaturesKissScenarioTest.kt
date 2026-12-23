package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class NaturesKissScenarioTest : ScenarioTestBase() {
    init {
        test("the Aura consumes the top card and pumps only its host") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Forest")
                .withCardAttachedTo(1, "Nature's Kiss", "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Nature's Kiss")!!,
                cardRegistry.getCard("Nature's Kiss")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Forest") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }
    }
}
