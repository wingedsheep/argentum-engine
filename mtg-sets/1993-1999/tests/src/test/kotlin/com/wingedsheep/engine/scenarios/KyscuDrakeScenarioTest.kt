package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.vis.cards.KyscuDrake
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class KyscuDrakeScenarioTest : ScenarioTestBase() {

    init {
        test("the named Drake and the source are separate sacrifices paid before the search") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Kyscu Drake")
                .withCardOnBattlefield(1, "Spitting Drake")
                .withCardOnBattlefield(1, "Tempest Drake")
                .withCardInLibrary(1, "Viashivan Dragon")
                .withCardInLibrary(1, "Forest")
                .build()

            fun combineWith(name: String) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Kyscu Drake")!!,
                    abilityId = KyscuDrake.activatedAbilities.last().id,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent(name)!!))
                )
            )

            combineWith("Tempest Drake").error shouldNotBe null
            combineWith("Spitting Drake").error shouldBe null
            game.isInGraveyard(1, "Kyscu Drake") shouldBe true
            game.isInGraveyard(1, "Spitting Drake") shouldBe true
            game.isOnBattlefield("Tempest Drake") shouldBe true

            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Viashivan Dragon")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Viashivan Dragon") shouldBe true
        }
    }
}
