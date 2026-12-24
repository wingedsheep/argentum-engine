package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class GhoulcallerGisaScenarioTest : ScenarioTestBase() {
    init {
        test("the number of Zombies uses the sacrificed creature power after buffs") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ghoulcaller Gisa")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Giant Growth", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Ghoulcaller Gisa")!!,
                cardRegistry.getCard("Ghoulcaller Gisa")!!.activatedAbilities[0].id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Zombie Token").size shouldBe 5
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
