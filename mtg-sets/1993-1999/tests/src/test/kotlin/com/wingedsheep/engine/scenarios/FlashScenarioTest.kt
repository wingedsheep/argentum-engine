package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FlashScenarioTest : ScenarioTestBase() {
    init {
        for (canPay in listOf(false, true)) {
            test("Flash reduces only generic mana, remaining green mana available = $canPay") {
                val game = scenario().withPlayers()
                    .withCardInHand(1, "Flash")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Island")
                    .withCardOnBattlefield(1, "Island")
                    .withCardOnBattlefield(1, if (canPay) "Forest" else "Island")
                    .build()
                val bears = game.findCardsInHand(1, "Grizzly Bears").single()
                game.castSpell(1, "Flash").error shouldBe null
                game.resolveStack()
                game.selectCards(listOf(bears)).error shouldBe null
                if (canPay) {
                    if (game.state.pendingDecision is YesNoDecision) game.answerYesNo(true)
                    if (game.state.pendingDecision != null) game.submitManaSourcesAutoPay()
                }
                game.resolveStack()
                game.state.pendingDecision shouldBe null
                game.isInGraveyard(1, "Grizzly Bears") shouldBe !canPay
                (game.findPermanent("Grizzly Bears") != null) shouldBe canPay
            }
        }

        test("a creature card with no mana cost can't be paid for") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Flash")
                .withCardInHand(1, "Dryad Arbor")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val arbor = game.findCardsInHand(1, "Dryad Arbor").single()
            game.castSpell(1, "Flash").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(arbor)).error shouldBe null
            game.state.pendingDecision shouldBe null
            game.isInGraveyard(1, "Dryad Arbor") shouldBe true
        }
    }
}
