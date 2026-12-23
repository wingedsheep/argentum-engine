package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GangrenousZombiesScenarioTest : ScenarioTestBase() {
    init {
        test("the activating player’s snow Swamp raises damage to all players and creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gangrenous Zombies")
                .withLandsOnBattlefield(1, "Snow-Covered Swamp", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val source = game.findPermanent("Gangrenous Zombies")!!
            val ability = cardRegistry.getCard("Gangrenous Zombies")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id
            )).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Gangrenous Zombies") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
