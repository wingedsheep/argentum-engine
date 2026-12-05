package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.DevastatingSummons
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Devastating Summons {R} — "As an additional cost to cast this spell, sacrifice X lands. Create
 * two X/X red Elemental creature tokens."
 *
 * X isn't in the mana cost: the sacrifice cost announces it, and the tokens read that cost-defined
 * X at resolution for their size.
 */
class DevastatingSummonsScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, com.wingedsheep.sdk.model.EntityId, com.wingedsheep.sdk.model.EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(DevastatingSummons)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val caster = driver.activePlayer!!
        val spell = driver.putCardInHand(caster, "Devastating Summons")
        driver.giveMana(caster, Color.RED, 1)
        return Triple(driver, caster, spell)
    }

    fun elementals(driver: GameTestDriver, caster: com.wingedsheep.sdk.model.EntityId) =
        driver.getPermanents(caster).filter { driver.getCardName(it) == "Elemental Token" }

    test("sacrificing three lands creates two red 3/3 Elementals") {
        val (driver, caster, spell) = setup()
        val lands = List(4) { driver.putLandOnBattlefield(caster, "Mountain") }

        val offer = driver.legalActions(caster).single { (it.action as? CastSpell)?.cardId == spell }
        offer.hasXCost shouldBe true
        offer.maxAffordableX shouldBe 4

        fun cast(sacrificed: Int) = driver.submit(
            CastSpell(
                playerId = caster,
                cardId = spell,
                xValue = 3,
                paymentStrategy = PaymentStrategy.FromPool,
                additionalCostPayment = AdditionalCostPayment(variableCostPermanents = lands.take(sacrificed)),
            )
        )

        // X = 3 needs exactly three lands sacrificed.
        cast(sacrificed = 2).error shouldNotBe null
        cast(sacrificed = 3).error shouldBe null

        lands.take(3).none { it in driver.state.getBattlefield() } shouldBe true
        driver.bothPass()

        val tokens = elementals(driver, caster)
        tokens shouldHaveSize 2
        val projected = driver.state.projectedState
        tokens.forEach { token ->
            projected.getPower(token) shouldBe 3
            projected.getToughness(token) shouldBe 3
            projected.getColors(token) shouldBe setOf(Color.RED.name)
            projected.hasSubtype(token, "Elemental") shouldBe true
        }
        (lands[3] in driver.state.getBattlefield()) shouldBe true
    }

    test("with X = 0 the two 0/0 Elementals die to state-based actions") {
        val (driver, caster, spell) = setup()
        val land = driver.putLandOnBattlefield(caster, "Mountain")

        driver.submit(
            CastSpell(
                playerId = caster,
                cardId = spell,
                xValue = 0,
                paymentStrategy = PaymentStrategy.FromPool,
                additionalCostPayment = AdditionalCostPayment(variableCostPermanents = emptyList()),
            )
        ).error shouldBe null
        driver.bothPass()

        elementals(driver, caster) shouldHaveSize 0
        (land in driver.state.getBattlefield()) shouldBe true
    }
})
