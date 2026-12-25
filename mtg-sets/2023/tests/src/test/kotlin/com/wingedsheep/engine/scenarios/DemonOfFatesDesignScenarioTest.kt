package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DemonOfFatesDesignScenarioTest : ScenarioTestBase() {

    init {
        test("casting one enchantment for life consumes the permission for the turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Demon of Fate's Design")
                .withCardInHand(1, "Glorious Anthem")
                .withCardInHand(1, "Crusade")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val anthem = game.findCardsInHand(1, "Glorious Anthem").single()
            val crusade = game.findCardsInHand(1, "Crusade").single()
            val cast = CastSpell(game.player1Id, anthem, useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED)
            game.execute(cast).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Glorious Anthem") shouldBe true
            game.getLifeTotal(1) shouldBe 17
            game.getLegalActions(1).mapNotNull { it.action as? CastSpell }.none { it.cardId == crusade } shouldBe true
            (game.execute(cast.copy(cardId = crusade)).error != null) shouldBe true
            game.getLifeTotal(1) shouldBe 17
        }
    }
}
