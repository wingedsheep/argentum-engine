package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class ShadowgrangeArchfiendScenarioTest : ScenarioTestBase() {
    init {
        test("discarding to a spell lets its controller pay three mana and eight life") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all)
            driver.initMirrorMatch(Deck.of("Swamp" to 40), startingLife = 20)
            val player = driver.activePlayer!!
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val demon = driver.putCardInHand(player, "Shadowgrange Archfiend")
            val voice = driver.putCardInHand(player, "Tormenting Voice")
            driver.giveMana(player, Color.RED, 2)
            driver.submitSuccess(
                CastSpell(
                    playerId = player,
                    cardId = voice,
                    additionalCostPayment = AdditionalCostPayment(discardedCards = listOf(demon)),
                    paymentStrategy = PaymentStrategy.FromPool
                )
            )

            driver.giveMana(player, Color.BLACK, 3)
            driver.bothPass()
            driver.submitYesNo(player, true)
            driver.getLifeTotal(player) shouldBe 12
            driver.bothPass()
            driver.findPermanent(player, "Shadowgrange Archfiend") shouldBe demon
        }

        test("paying the normal mana cost skips the life payment and sacrifices the largest creature") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Shadowgrange Archfiend")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Shadowgrange Archfiend").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.selectCards(listOf(giant))

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
