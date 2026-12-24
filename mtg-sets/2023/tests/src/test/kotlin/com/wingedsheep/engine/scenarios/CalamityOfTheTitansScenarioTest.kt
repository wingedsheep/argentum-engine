package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class CalamityOfTheTitansScenarioTest : ScenarioTestBase() {

    init {
        test("the reveal stays in hand and only strictly cheaper permanents are exiled") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Calamity of the Titans")
                .withCardInHand(1, "Yotian Soldier")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .withLandsOnBattlefield(1, "Wastes", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Calamity of the Titans").single()
            val reveal = game.findCardsInHand(1, "Yotian Soldier").single()
            game.execute(CastSpell(
                game.player1Id, card,
                additionalCostPayment = AdditionalCostPayment(revealedCards = listOf(reveal))
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Yotian Soldier") shouldBe true
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Ornithopter") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
