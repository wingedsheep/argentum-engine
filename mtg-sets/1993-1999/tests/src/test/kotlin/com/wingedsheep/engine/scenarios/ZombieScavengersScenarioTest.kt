package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ZombieScavengersScenarioTest : ScenarioTestBase() {
    init {
        test("only the newest creature card can be used even with noncreatures above it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Zombie Scavengers")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Swamp")
                .build()
            val activate = ActivateAbility(
                game.player1Id, game.findPermanent("Zombie Scavengers")!!,
                cardRegistry.getCard("Zombie Scavengers")!!.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(exiledCards = game.findCardsInGraveyard(1, "Hill Giant"))
            )
            game.execute(activate.copy(costPayment = AdditionalCostPayment(
                exiledCards = game.findCardsInGraveyard(1, "Grizzly Bears")
            ))).error shouldNotBe null
            game.execute(activate).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
        }
    }
}
