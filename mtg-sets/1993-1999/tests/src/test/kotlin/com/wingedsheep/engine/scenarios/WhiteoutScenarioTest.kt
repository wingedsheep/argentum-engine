package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class WhiteoutScenarioTest : ScenarioTestBase() {
    init {
        test("removes flying then returns from the graveyard for a snow land") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Snow-Covered Forest", 1)
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Whiteout")
                .withCardOnBattlefield(2, "Scryb Sprites")
                .build()

            game.castSpell(1, "Whiteout").error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Scryb Sprites")!!, Keyword.FLYING) shouldBe false
            val ability = cardRegistry.getCard("Whiteout")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findCardsInGraveyard(1, "Whiteout").single(), ability.id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Snow-Covered Forest")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Whiteout") shouldBe true
            game.isInGraveyard(1, "Snow-Covered Forest") shouldBe true
        }
    }
}
