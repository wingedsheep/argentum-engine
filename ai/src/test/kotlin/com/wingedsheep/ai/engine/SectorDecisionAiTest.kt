package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SectorDecisionAiTest : FunSpec({
    test("spread against a sector wipe, then group allies in a sector without blockers") {
        val sculptor = card("Sector test") {
            typeLine = "Enchantment"
            manaCost = "{0}"
            keywords(Keyword.SPACE_SCULPTOR)
        }
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + sculptor)
        driver.initMirrorMatch(Deck.of("Forest" to 30))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(2) {
            driver.putCreatureOnBattlefield(driver.player1, "Grizzly Bears")
            driver.putCreatureOnBattlefield(driver.player2, "Grizzly Bears")
        }
        driver.castSpell(driver.player1, driver.putCardInHand(driver.player1, sculptor.name)).error shouldBe null
        driver.bothPass()
        fun assign(): String {
            val asked = driver.pendingDecision as ChooseOptionDecision
            val ai = AIPlayer.create(driver.cardRegistry, asked.playerId)
            val answer = ai.respondToDecision(driver.state, asked) as OptionChosenResponse
            driver.submitDecision(asked.playerId, answer).error shouldBe null
            return asked.options[answer.optionIndex]
        }
        List(4) { assign() } shouldBe listOf("Alpha", "Beta", "Gamma", "Gamma")
    }
})
