package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ViashinoHereticScenarioTest : ScenarioTestBase() {
    init {
        test("the damage goes to whoever last controlled the destroyed artifact, not its owner") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Viashino Heretic")
                .withCardOnBattlefield(1, "Thran War Machine")
                .withCardAttachedTo(2, "Control Magic", "Thran War Machine")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Viashino Heretic")!!,
                cardRegistry.getCard("Viashino Heretic")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Thran War Machine")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Thran War Machine") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
