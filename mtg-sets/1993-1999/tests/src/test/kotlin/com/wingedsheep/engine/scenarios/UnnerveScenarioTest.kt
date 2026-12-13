package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class UnnerveScenarioTest : FunSpec({
    test("opponents choose in turn order before either discard, skipping the caster's teammate") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        val players = driver.initMultiplayer(
            decks = List(4) { Deck.of("Swamp" to 40) },
            startingPlayer = 1,
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(2, 0), listOf(1, 3))
        )
        val caster = players[1]
        val teammate = players[3]
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val before = players.associateWith(driver::getHand)
        val spell = driver.putCardInHand(caster, "Unnerve")
        driver.giveMana(caster, Color.BLACK, 4)
        driver.castSpell(caster, spell).outcome shouldBe Outcome.Done
        repeat(players.size) { driver.passPriority(driver.state.priorityPlayerId!!) }

        val opponents = listOf(players[2], players[0])
        for (opponent in opponents) {
            driver.pendingDecision?.playerId shouldBe opponent
            opponents.forEach { driver.getHand(it) shouldBe before.getValue(it) }
            driver.submitCardSelection(opponent, before.getValue(opponent).take(2))
        }
        driver.isPaused shouldBe false
        for (opponent in opponents) {
            driver.getHand(opponent) shouldBe before.getValue(opponent).drop(2)
            driver.getGraveyard(opponent).toSet() shouldBe before.getValue(opponent).take(2).toSet()
        }
        driver.getHand(caster) shouldBe before.getValue(caster)
        driver.getHand(teammate) shouldBe before.getValue(teammate)
    }
})
