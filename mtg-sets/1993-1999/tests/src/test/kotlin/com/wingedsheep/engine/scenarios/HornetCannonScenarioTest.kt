package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class HornetCannonScenarioTest : ScenarioTestBase() {
    init {
        test("The delayed trigger destroys the new token at the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hornet Cannon")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Hornet Cannon")!!,
                cardRegistry.getCard("Hornet Cannon")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.findPermanent("Hornet") shouldNotBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanent("Hornet") shouldBe null
        }
    }
}
