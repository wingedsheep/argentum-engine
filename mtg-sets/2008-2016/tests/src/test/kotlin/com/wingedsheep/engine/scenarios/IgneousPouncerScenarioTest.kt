package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.IgneousPouncer
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Igneous Pouncer — Swampcycling {2}, mountaincycling {2}: two typecycling abilities, each offered as
 * its own action and each searching only for its own land type.
 */
class IgneousPouncerScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(IgneousPouncer)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("both typecycling abilities are offered, one action each") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val card = driver.putCardInHand(me, "Igneous Pouncer")
        driver.giveColorlessMana(me, 2)

        val typecycles = driver.legalActions(me)
            .filter { (it.action as? TypecycleCard)?.cardId == card }
        typecycles.map { it.description } shouldContainExactly listOf("Swampcycling Igneous Pouncer", "Mountaincycling Igneous Pouncer")
        typecycles.map { (it.action as TypecycleCard).variantIndex } shouldContainExactly listOf(0, 1)
    }

    test("Mountaincycling searches for a Mountain and not a Swamp") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val card = driver.putCardInHand(me, "Igneous Pouncer")
        val first = driver.putCardOnTopOfLibrary(me, "Swamp")
        val second = driver.putCardOnTopOfLibrary(me, "Mountain")
        driver.giveColorlessMana(me, 2)

        driver.submit(TypecycleCard(playerId = me, cardId = card, variantIndex = 1)).error.shouldBeNull()
        driver.getGraveyardCardNames(me) shouldContain "Igneous Pouncer"

        driver.bothPass()
        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options shouldContain second
        decision.options shouldNotContain first
        driver.submitDecision(me, CardsSelectedResponse(decision.id, listOf(second)))
        driver.findCardInHand(me, "Mountain") shouldBe second
    }

    test("Swampcycling searches for a Swamp and not a Mountain") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val card = driver.putCardInHand(me, "Igneous Pouncer")
        val first = driver.putCardOnTopOfLibrary(me, "Swamp")
        val second = driver.putCardOnTopOfLibrary(me, "Mountain")
        driver.giveColorlessMana(me, 2)

        driver.submit(TypecycleCard(playerId = me, cardId = card, variantIndex = 0)).error.shouldBeNull()

        driver.bothPass()
        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options shouldContain first
        decision.options shouldNotContain second
    }
})
