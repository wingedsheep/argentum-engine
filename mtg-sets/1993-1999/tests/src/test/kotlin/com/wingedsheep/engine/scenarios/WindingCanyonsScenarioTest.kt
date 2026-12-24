package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class WindingCanyonsScenarioTest : ScenarioTestBase() {
    init {
        test("the flash permission survives the activation on an opponent's turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Winding Canyons")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldNotBe null
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Winding Canyons")!!,
                cardRegistry.getCard("Winding Canyons")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.resolveStack()
            game.passPriority().error shouldBe null
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
