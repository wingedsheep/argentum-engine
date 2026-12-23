package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class WitheringWispsScenarioTest : ScenarioTestBase() {
    init {
        test("one snow Swamp permits one activation irrespective of available black mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Withering Wisps")
                .withLandsOnBattlefield(1, "Snow-Covered Swamp", 1)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val source = game.findPermanent("Withering Wisps")!!
            val ability = cardRegistry.getCard("Withering Wisps")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id
            )).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 19
            (game.execute(ActivateAbility(game.player1Id, source, ability.id)).error != null) shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
