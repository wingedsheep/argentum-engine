package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.NornsAnnex
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Norn's Annex (NPH #17): "Creatures can't attack you or planeswalkers you control unless their
 * controller pays {W/P} for each of those creatures." Each attacker owes a Phyrexian white pip,
 * payable with {W} or 2 life (CR 107.4f) at the attack-tax prompt.
 */
class NornsAnnexScenarioTest : FunSpec({

    fun setup(plains: Int, life: Int = 20): Triple<GameTestDriver, List<EntityId>, List<EntityId>> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + NornsAnnex)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 30, "Forest" to 30), startingLife = life)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)
        driver.putPermanentOnBattlefield(defender, "Norn's Annex")
        val creatures = List(2) {
            driver.putCreatureOnBattlefield(attacker, "Centaur Courser").also { driver.removeSummoningSickness(it) }
        }
        val lands = List(plains) { driver.putPermanentOnBattlefield(attacker, "Plains") }
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        return Triple(driver, creatures, lands)
    }

    fun GameTestDriver.attacking(id: EntityId) = state.getEntity(id)?.has<AttackingComponent>() == true

    test("each attacker owes {W/P}; life covers what the Plains can't") {
        val (driver, creatures, lands) = setup(plains = 1)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val decision = driver.declareAttackers(attacker, creatures, defender)
            .newState.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
        decision.requiredCost shouldBe "{W/P}{W/P}"
        decision.suggestedPhyrexianLifePayments shouldBe listOf(Color.WHITE)
        decision.autoPaySuggestion shouldBe lands

        driver.submitDecision(
            attacker,
            ManaSourcesSelectedResponse(decision.id, selectedSources = lands, phyrexianLifePayments = listOf(Color.WHITE)),
        ).error shouldBe null

        driver.getLifeTotal(attacker) shouldBe 18
        driver.isTapped(lands.single()) shouldBe true
        creatures.forEach { driver.attacking(it) shouldBe true }
    }

    test("with no white mana, both pips are paid with 4 life") {
        val (driver, creatures, _) = setup(plains = 0)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val decision = driver.declareAttackers(attacker, creatures, defender)
            .newState.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
        decision.suggestedPhyrexianLifePayments shouldBe listOf(Color.WHITE, Color.WHITE)

        driver.submitDecision(
            attacker,
            ManaSourcesSelectedResponse(decision.id, phyrexianLifePayments = listOf(Color.WHITE, Color.WHITE)),
        ).error shouldBe null

        driver.getLifeTotal(attacker) shouldBe 16
        creatures.forEach { driver.attacking(it) shouldBe true }
    }

    test("auto-pay spends mana before life") {
        val (driver, creatures, lands) = setup(plains = 2)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val decision = driver.declareAttackers(attacker, creatures, defender)
            .newState.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
        decision.suggestedPhyrexianLifePayments shouldBe emptyList()

        driver.submitDecision(attacker, ManaSourcesSelectedResponse(decision.id, autoPay = true)).error shouldBe null

        driver.getLifeTotal(attacker) shouldBe 20
        lands.forEach { driver.isTapped(it) shouldBe true }
        creatures.forEach { driver.attacking(it) shouldBe true }
    }

    test("life can't pay a pip the player doesn't have the life for (CR 119.4)") {
        val (driver, creatures, _) = setup(plains = 0, life = 3)
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val decision = driver.declareAttackers(attacker, creatures, defender)
            .newState.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()

        driver.submitDecision(
            attacker,
            ManaSourcesSelectedResponse(decision.id, phyrexianLifePayments = listOf(Color.WHITE, Color.WHITE)),
        ).error shouldNotBe null
        driver.getLifeTotal(attacker) shouldBe 3
    }

    test("an attack on a planeswalker the Annex's controller controls is taxed too") {
        val walker = card("Test Walker") {
            manaCost = "{3}"
            typeLine = "Legendary Planeswalker — Test"
            startingLoyalty = 3
            oracleText = ""
        }
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + NornsAnnex + walker)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 30, "Forest" to 30))
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)
        driver.putPermanentOnBattlefield(defender, "Norn's Annex")
        val pw = driver.putPermanentOnBattlefield(defender, "Test Walker")
        driver.replaceState(driver.state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 3)) })
        val courser = driver.putCreatureOnBattlefield(attacker, "Centaur Courser").also { driver.removeSummoningSickness(it) }
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)

        driver.declareAttackers(attacker, mapOf(courser to pw))
            .newState.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
            .requiredCost shouldBe "{W/P}"
    }

    test("the Annex doesn't tax its own controller's attacks") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + NornsAnnex)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 30, "Forest" to 30))
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)
        // The Annex is the attacker's own: it taxes attacks on them, not theirs.
        driver.putPermanentOnBattlefield(attacker, "Norn's Annex")
        val courser = driver.putCreatureOnBattlefield(attacker, "Centaur Courser").also { driver.removeSummoningSickness(it) }
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)

        val result = driver.declareAttackers(attacker, listOf(courser), defender)
        result.error shouldBe null
        (result.newState.pendingDecision is SelectManaSourcesDecision) shouldBe false
        driver.attacking(courser) shouldBe true
    }
})
