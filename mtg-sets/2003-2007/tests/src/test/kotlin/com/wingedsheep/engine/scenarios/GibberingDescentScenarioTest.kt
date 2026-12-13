package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.GibberingDescent
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ParadoxHaze
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.ZoneKey
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Gibbering Descent (FUT #66) — {4}{B}{B} Enchantment
 *
 * "At the beginning of each player's upkeep, that player loses 1 life and discards a card.
 *  Hellbent — Skip your upkeep step if you have no cards in hand.
 *  Madness {2}{B}{B}"
 */
class GibberingDescentScenarioTest : FunSpec({

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(GibberingDescent, ParadoxHaze))
        driver.initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    /** Leaves [player] holding exactly [keep] cards; the rest go back to their library. */
    fun GameTestDriver.trimHand(player: EntityId, keep: Int) {
        val hand = ZoneKey(player, Zone.HAND)
        state.getHand(player).drop(keep).forEach { card ->
            replaceState(state.removeFromZone(hand, card).addToZone(ZoneKey(player, Zone.LIBRARY), card))
        }
    }

    test("each player loses 1 life and discards a card of their choice in their own upkeep") {
        val driver = newDriver()
        val me = driver.player1
        val opponent = driver.player2
        driver.putPermanentOnBattlefield(me, "Gibbering Descent")

        for (player in listOf(opponent, me)) {
            driver.passPriorityUntil(Step.UPKEEP, player)
            val life = driver.getLifeTotal(player)
            val hand = driver.getHandSize(player)
            driver.bothPass()
            val choice = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            choice.playerId shouldBe player
            driver.submitCardSelection(player, listOf(driver.state.getHand(player).first())).error shouldBe null
            driver.getLifeTotal(player) shouldBe life - 1
            driver.getHandSize(player) shouldBe hand - 1
        }
    }

    test("hellbent: with no cards in hand the controller's upkeep is skipped, and their draw is not") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Gibbering Descent")
        driver.trimHand(me, 0)
        val life = driver.getLifeTotal(me)

        driver.passPriorityUntil(Step.DRAW, me)

        withClue("no upkeep, so the life-loss ability never triggered") { driver.getLifeTotal(me) shouldBe life }
        driver.getHandSize(me) shouldBe 1
    }

    test("an opponent with no cards in hand still has an upkeep and loses 1 life") {
        val driver = newDriver()
        val opponent = driver.player2
        driver.putPermanentOnBattlefield(driver.player1, "Gibbering Descent")
        driver.trimHand(opponent, 0)
        val life = driver.getLifeTotal(opponent)

        driver.passPriorityUntil(Step.DRAW, opponent)

        driver.getLifeTotal(opponent) shouldBe life - 1
    }

    test("discarding the last card empties the hand too late for this upkeep, but skips Paradox Haze's extra one") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Gibbering Descent")
        val haze = driver.putPermanentOnBattlefield(me, "Paradox Haze")
        driver.replaceState(driver.state.updateEntity(haze) { it.with(AttachedToComponent(me)) })
        driver.trimHand(me, 1)
        val life = driver.getLifeTotal(me)

        driver.passPriorityUntil(Step.DRAW, me)

        withClue("one upkeep happened, not zero and not two") { driver.getLifeTotal(me) shouldBe life - 1 }
        withClue("the last card was discarded, then one drawn") { driver.getHandSize(me) shouldBe 1 }
    }
})
