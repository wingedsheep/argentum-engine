package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SpinningDarknessScenarioTest : ScenarioTestBase() {
    init {
        test("the alternate cost takes exactly the three uppermost black cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Spinning Darkness")
                .withCardInGraveyard(1, "Dark Ritual")
                .withCardInGraveyard(1, "Terror")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Duress")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Drudge Skeletons")
                .build()
            cardRegistry.getCard("Spinning Darkness")!!.readsGraveyardOrder shouldBe true
            val black = listOf("Dark Ritual", "Terror", "Duress", "Drudge Skeletons").map {
                game.findCardsInGraveyard(1, it).single()
            }
            val cast = CastSpell(
                game.player1Id, game.findCardsInHand(1, "Spinning Darkness").single(),
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)),
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(exiledCards = black.takeLast(3))
            )
            game.execute(cast.copy(additionalCostPayment = AdditionalCostPayment(exiledCards = black.take(3)))).error shouldNotBe null
            game.execute(cast).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Dark Ritual") shouldBe true
            game.isInExile(1, "Terror") shouldBe true
            game.isInExile(1, "Drudge Skeletons") shouldBe true
            game.isInExile(1, "Duress") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
