package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wth.cards.BogardanFirefiend
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Bogardan Firefiend (WTH #91): "When this creature dies, it deals 2 damage to target creature."
 */
class BogardanFirefiendScenarioTest : FunSpec({

    test("when it dies it deals 2 damage to target creature") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(BogardanFirefiend)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val you = driver.player1
        val opponent = driver.getOpponent(you)
        val firefiend = driver.putCreatureOnBattlefield(you, "Bogardan Firefiend")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = driver.putCardInHand(you, "Lightning Bolt")
        driver.giveMana(you, Color.RED, 1)
        driver.castSpell(you, bolt, listOf(firefiend)).error shouldBe null
        driver.bothPass()

        driver.getGraveyardCardNames(you).contains("Bogardan Firefiend") shouldBe true
        driver.isPaused shouldBe true
        driver.submitTargetSelection(you, listOf(bears)).error shouldBe null
        driver.bothPass()

        driver.getGraveyardCardNames(opponent).contains("Grizzly Bears") shouldBe true
    }
})
