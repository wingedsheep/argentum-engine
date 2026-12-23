package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.UrborgSyphonMage
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Urborg Syphon-Mage — each other player loses 2 life, and you gain the life actually lost. */
class UrborgSyphonMageScenarioTest : FunSpec({

    val abilityId = UrborgSyphonMage.activatedAbilities.single().id

    fun newDriver() = GameTestDriver().apply { registerCards(TestCards.all) }

    fun decks(count: Int) = List(count) { Deck.of("Swamp" to 40) }

    /** Activates the Mage for [controller], checks the costs, and passes every seat once to resolve it. */
    fun GameTestDriver.activateMage(controller: EntityId, players: List<EntityId>) {
        val mage = putCreatureOnBattlefield(controller, "Urborg Syphon-Mage")
        removeSummoningSickness(mage)
        val fodder = putCardInHand(controller, "Swamp")
        giveMana(controller, Color.BLACK, 3)

        submitSuccess(
            ActivateAbility(
                playerId = controller,
                sourceId = mage,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
            )
        )
        isTapped(mage) shouldBe true
        getGraveyard(controller) shouldBe listOf(fodder)

        repeat(players.size) { passPriority(state.priorityPlayerId!!) }
    }

    test("in a two-player game the opponent loses 2 and you gain 2") {
        val driver = newDriver()
        val players = driver.initMultiplayer(decks(2))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.activateMage(players[0], players)

        players.map(driver::getLifeTotal) shouldBe listOf(22, 18)
    }

    test("in a three-player game each other player loses 2 and you gain 4") {
        val driver = newDriver()
        val players = driver.initMultiplayer(decks(3))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.activateMage(players[0], players)

        players.map(driver::getLifeTotal) shouldBe listOf(24, 18, 18)
    }

    test("a player who can't lose life adds nothing to the life gained") {
        val driver = newDriver()
        val players = driver.initMultiplayer(decks(3))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(players[1], "Platinum Emperion")

        driver.activateMage(players[0], players)

        players.map(driver::getLifeTotal) shouldBe listOf(22, 20, 18)
    }

    test("your teammate is another player and loses life too") {
        val driver = newDriver()
        val players = driver.initMultiplayer(
            decks = decks(4),
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 1), listOf(2, 3)),
        )
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.activateMage(players[0], players)

        players.map(driver::getLifeTotal) shouldBe listOf(26, 18, 18, 18)
    }
})
