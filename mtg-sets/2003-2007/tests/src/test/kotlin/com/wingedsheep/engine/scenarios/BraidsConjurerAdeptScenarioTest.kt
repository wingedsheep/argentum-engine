package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Braids, Conjurer Adept (PLC) — {2}{U}{U} Legendary Creature — Human Wizard 2/2.
 *
 * "At the beginning of each player's upkeep, that player may put an artifact, creature, or land card
 * from their hand onto the battlefield."
 *
 * Pins that the upkeep player, not Braids's controller, chooses from their own hand and controls the
 * permanent, and that a land put in this way leaves the turn's land play available.
 */
class BraidsConjurerAdeptScenarioTest : FunSpec({

    fun driverWithBraids(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, driver.player1)
        driver.putCreatureOnBattlefield(driver.player1, "Braids, Conjurer Adept")
        return driver
    }

    /** Resolve the upkeep trigger up to its selection, which [chooser] must be the one making. */
    fun resolveToChoice(driver: GameTestDriver, chooser: EntityId): SelectCardsDecision {
        driver.stackSize shouldBe 1
        driver.bothPass()
        val decision = driver.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe chooser
        decision.minSelections shouldBe 0
        decision.maxSelections shouldBe 1
        return decision
    }

    test("on the opponent's upkeep, the opponent chooses from their own hand and controls the permanent") {
        val driver = driverWithBraids()
        val controller = driver.player1
        val opponent = driver.player2
        driver.passPriorityUntil(Step.UPKEEP, opponent)

        val creature = driver.putCardInHand(opponent, "Centaur Courser")
        val artifact = driver.putCardInHand(opponent, "Sol Ring")
        val enchantment = driver.putCardInHand(opponent, "Test Enchantment")
        val instant = driver.putCardInHand(opponent, "Lightning Bolt")
        val land = driver.findCardInHand(opponent, "Island")!!
        val controllersCreature = driver.putCardInHand(controller, "Centaur Courser")

        val options = resolveToChoice(driver, opponent).options
        options shouldContain creature
        options shouldContain artifact
        options shouldContain land
        options shouldNotContain enchantment
        options shouldNotContain instant
        options shouldNotContain controllersCreature

        driver.submitCardSelection(opponent, listOf(creature))

        driver.findPermanent(opponent, "Centaur Courser") shouldBe creature
        driver.getController(creature) shouldBe opponent
        driver.findPermanent(controller, "Centaur Courser") shouldBe null
        driver.getHand(controller) shouldContain controllersCreature
    }

    test("the upkeep player may decline") {
        val driver = driverWithBraids()
        val opponent = driver.player2
        driver.passPriorityUntil(Step.UPKEEP, opponent)
        val handBefore = driver.getHand(opponent)

        resolveToChoice(driver, opponent)
        driver.submitCardSelection(opponent, emptyList())

        driver.getHand(opponent) shouldBe handBefore
        driver.getPermanents(opponent) shouldBe emptyList()
    }

    test("a land put onto the battlefield this way doesn't use up the land play") {
        val driver = driverWithBraids()
        val controller = driver.player1
        driver.passPriorityUntil(Step.UPKEEP, driver.player2)
        driver.passPriorityUntil(Step.UPKEEP, controller)

        val (first, second) = driver.findCardsInHand(controller, "Island")
        resolveToChoice(driver, controller)
        driver.submitCardSelection(controller, listOf(first))
        driver.getLands(controller) shouldBe listOf(first)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.playLand(controller, second)
        driver.getLands(controller).toSet() shouldBe setOf(first, second)
    }
})
