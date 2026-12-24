package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ColdStorageScenarioTest : ScenarioTestBase() {
    init {
        test("linked cards survive the sacrifice cost and return to the battlefield") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cold Storage")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Cold Storage")!!,
                cardRegistry.getCard("Cold Storage")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Cold Storage")!!,
                cardRegistry.getCard("Cold Storage")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Cold Storage") shouldBe true
        }
    }
}
