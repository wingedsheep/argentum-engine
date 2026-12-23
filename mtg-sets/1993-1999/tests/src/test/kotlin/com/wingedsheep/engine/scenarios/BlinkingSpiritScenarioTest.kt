package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BlinkingSpiritScenarioTest : ScenarioTestBase() {
    init {
        test("returns itself at no mana cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Blinking Spirit")
                .build()

            val ability = cardRegistry.getCard("Blinking Spirit")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Blinking Spirit")!!, ability.id
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Blinking Spirit") shouldBe true
        }
    }
}
