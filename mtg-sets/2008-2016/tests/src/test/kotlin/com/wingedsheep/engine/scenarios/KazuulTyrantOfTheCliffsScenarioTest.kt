package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.KazuulTyrantOfTheCliffs
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Kazuul, Tyrant of the Cliffs — {3}{R}{R} Legendary Creature — Ogre Warrior 5/4.
 *   "Whenever a creature an opponent controls attacks, if you're the defending player, create a
 *    3/3 red Ogre creature token unless that creature's controller pays {3}."
 *
 * The payer is the *attacking creature's controller*, not Kazuul's controller, while the token
 * goes to Kazuul's controller. Covers both branches of that decision, one trigger per attacker,
 * and that Kazuul's own controller attacking doesn't trigger it.
 */
class KazuulTyrantOfTheCliffsScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(KazuulTyrantOfTheCliffs)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun ogreTokens(driver: GameTestDriver, player: EntityId): Int =
        driver.getCreatures(player).count { driver.state.projectedState.hasSubtype(it, "Ogre") } -
            // Kazuul itself is an Ogre Warrior.
            (if (driver.findPermanent(player, "Kazuul, Tyrant of the Cliffs") != null) 1 else 0)

    fun attack(driver: GameTestDriver, attacker: EntityId, attackers: List<EntityId>, defender: EntityId) {
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, attackers, defender)
        driver.bothPass()
    }

    test("the attacking player declines to pay: Kazuul's controller gets a 3/3 red Ogre") {
        val driver = createDriver()
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        driver.putCreatureOnBattlefield(defender, "Kazuul, Tyrant of the Cliffs")
        repeat(3) { driver.putLandOnBattlefield(attacker, "Mountain") }
        val courser = driver.putCreatureOnBattlefield(attacker, "Centaur Courser")
        driver.removeSummoningSickness(courser)

        attack(driver, attacker, listOf(courser), defender)

        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<YesNoDecision>()
        decision.playerId shouldBe attacker
        driver.submitYesNo(attacker, false)

        ogreTokens(driver, defender) shouldBe 1
        ogreTokens(driver, attacker) shouldBe 0
        val ogre = driver.getCreatures(defender).first { driver.findPermanent(defender, "Kazuul, Tyrant of the Cliffs") != it }
        driver.state.projectedState.getPower(ogre) shouldBe 3
        driver.state.projectedState.getToughness(ogre) shouldBe 3
    }

    test("the attacking player pays {3}: no Ogre, and the attacker's lands are tapped") {
        val driver = createDriver()
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        driver.putCreatureOnBattlefield(defender, "Kazuul, Tyrant of the Cliffs")
        val lands = List(3) { driver.putLandOnBattlefield(attacker, "Mountain") }
        val courser = driver.putCreatureOnBattlefield(attacker, "Centaur Courser")
        driver.removeSummoningSickness(courser)

        attack(driver, attacker, listOf(courser), defender)

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(attacker, true)
        // Saying yes opens the mana-source window; tap the three Mountains.
        val window = driver.pendingDecision
        window.shouldBeInstanceOf<SelectManaSourcesDecision>()
        driver.submitDecision(attacker, ManaSourcesSelectedResponse(window.id, selectedSources = lands))

        ogreTokens(driver, defender) shouldBe 0
        lands.all { driver.state.getEntity(it)?.has<TappedComponent>() == true } shouldBe true
    }

    test("it triggers once per attacking creature") {
        val driver = createDriver()
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        driver.putCreatureOnBattlefield(defender, "Kazuul, Tyrant of the Cliffs")
        val coursers = List(2) { driver.putCreatureOnBattlefield(attacker, "Centaur Courser") }
        coursers.forEach { driver.removeSummoningSickness(it) }

        attack(driver, attacker, coursers, defender)
        // The attacker has no lands, so neither {3} can be paid and both triggers create an Ogre.
        var guard = 0
        while (guard++ < 10 && (driver.state.stack.isNotEmpty() || driver.pendingDecision != null)) {
            if (driver.pendingDecision != null) driver.autoResolveDecision() else driver.bothPass()
        }

        ogreTokens(driver, defender) shouldBe 2
    }

    test("Kazuul's controller attacking doesn't trigger it") {
        val driver = createDriver()
        val attacker = driver.activePlayer!!
        val defender = driver.getOpponent(attacker)

        val kazuul = driver.putCreatureOnBattlefield(attacker, "Kazuul, Tyrant of the Cliffs")
        driver.removeSummoningSickness(kazuul)

        attack(driver, attacker, listOf(kazuul), defender)

        driver.pendingDecision shouldBe null
        ogreTokens(driver, attacker) shouldBe 0
        ogreTokens(driver, defender) shouldBe 0
    }
})
