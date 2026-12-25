package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.MartyrOfSands
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Reveal X white cards from your hand" costs nothing but information, so the AI shows every white
 * card it holds: read as an ordinary cost selection it would have picked the minimum, none, and
 * sacrificed Martyr of Sands for no life.
 */
class RevealForXAiTest : FunSpec({
    test("AI reveals every white card in hand to Martyr of Sands") {
        val driver = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(MartyrOfSands))
            initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val player = driver.player1
        val martyr = driver.putCreatureOnBattlefield(player, "Martyr of Sands")
        val white = List(3) { driver.putCardInHand(player, "Savannah Lions") }
        driver.giveMana(player, Color.WHITE, 1)
        driver.submit(ActivateAbility(player, martyr, MartyrOfSands.activatedAbilities.single().id))

        val answer = AIPlayer.create(driver.cardRegistry, player).respondToDecision(driver.state, driver.pendingDecision!!)
        (answer as CardsSelectedResponse).selectedCards shouldBe white
        driver.submitDecision(player, answer)
        driver.bothPass()
        driver.getLifeTotal(player) shouldBe 29
    }
})
