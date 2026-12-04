package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m11.cards.DemonOfDeathsGate
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Demon of Death's Gate {6}{B}{B}{B} — Creature — Demon 9/9 (M11).
 *
 * "You may pay 6 life and sacrifice three black creatures rather than pay this spell's mana cost.
 *  Flying, trample"
 */
class DemonOfDeathsGateScenarioTest : FunSpec({

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(DemonOfDeathsGate))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun castForAlternativeCost(driver: GameTestDriver, player: EntityId, demon: EntityId, fodder: List<EntityId>) =
        driver.submit(
            CastSpell(
                playerId = player,
                cardId = demon,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder),
            )
        )

    test("paying 6 life and sacrificing three black creatures casts the Demon without mana") {
        val driver = newDriver()
        val me = driver.player1
        val fodder = List(3) { driver.putCreatureOnBattlefield(me, "Black Creature") }
        val demon = driver.putCardInHand(me, "Demon of Death's Gate")

        castForAlternativeCost(driver, me, demon, fodder).error shouldBe null
        withClue("both legs of the alternative cost were paid") {
            driver.getLifeTotal(me) shouldBe 14
            fodder.forEach { driver.state.getBattlefield().contains(it) shouldBe false }
        }
        driver.bothPass()

        driver.findPermanent(me, "Demon of Death's Gate") shouldNotBe null
    }

    test("two black creatures aren't enough to pay the alternative cost") {
        val driver = newDriver()
        val me = driver.player1
        val fodder = List(2) { driver.putCreatureOnBattlefield(me, "Black Creature") }
        val demon = driver.putCardInHand(me, "Demon of Death's Gate")

        castForAlternativeCost(driver, me, demon, fodder).error shouldNotBe null
        driver.getLifeTotal(me) shouldBe 20
        fodder.forEach { driver.state.getBattlefield().contains(it) shouldBe true }
    }

    test("non-black creatures can't be sacrificed for the alternative cost") {
        val driver = newDriver()
        val me = driver.player1
        val black = List(2) { driver.putCreatureOnBattlefield(me, "Black Creature") }
        val lions = driver.putCreatureOnBattlefield(me, "Savannah Lions")
        val demon = driver.putCardInHand(me, "Demon of Death's Gate")

        castForAlternativeCost(driver, me, demon, black + lions).error shouldNotBe null
        driver.state.getBattlefield().contains(lions) shouldBe true
    }
})
