package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.CathedralMembrane
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Cathedral Membrane — "When this creature dies during combat, it deals 6 damage to each creature
 * it blocked this combat."
 */
class CathedralMembraneScenarioTest : FunSpec({

    fun newDriver() = GameTestDriver().apply {
        registerCards(TestCards.all + CathedralMembrane)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 20) bothPass()
    }

    test("dying to combat damage, it deals 6 to the creature it blocked and not to an unblocked attacker") {
        val driver = newDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val courser = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        val bears = driver.putCreatureOnBattlefield(you, "Grizzly Bears")
        driver.removeSummoningSickness(courser)
        driver.removeSummoningSickness(bears)
        val membrane = driver.putCreatureOnBattlefield(opponent, "Cathedral Membrane")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(you, listOf(courser, bears), opponent).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(membrane to listOf(courser))).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)
        driver.resolveStack()

        driver.getGraveyardCardNames(opponent) shouldContain "Cathedral Membrane"
        driver.getGraveyardCardNames(you) shouldContain "Centaur Courser"
        driver.findPermanent(you, "Grizzly Bears") shouldNotBe null
    }

    test("any death during combat counts: killed by a spell after blocking, it still punishes the attacker") {
        val driver = newDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val courser = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        driver.removeSummoningSickness(courser)
        val membrane = driver.putCreatureOnBattlefield(opponent, "Cathedral Membrane")
        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(you, listOf(courser), opponent).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(membrane to listOf(courser))).outcome shouldBe Outcome.Done
        driver.passPriority(you)
        // The attacker has passed; the defender kills its own wall with a Bolt.
        driver.state.priorityPlayerId shouldBe opponent

        driver.giveMana(opponent, Color.RED, 1)
        driver.castSpell(opponent, bolt, listOf(membrane)).outcome shouldBe Outcome.Done
        driver.resolveStack()

        driver.getGraveyardCardNames(opponent) shouldContain "Cathedral Membrane"
        driver.getGraveyardCardNames(you) shouldContain "Centaur Courser"
    }

    test("dying outside combat deals no damage, even to a creature it blocked earlier this turn") {
        val driver = newDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val courser = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        driver.removeSummoningSickness(courser)
        val membrane = driver.putCreatureOnBattlefield(opponent, "Cathedral Membrane")
        val bears = driver.putCreatureOnBattlefield(you, "Grizzly Bears")
        driver.removeSummoningSickness(bears)
        val bolt = driver.putCardInHand(you, "Lightning Bolt")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(you, listOf(bears), opponent).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(membrane to listOf(bears))).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        driver.giveMana(you, Color.RED, 1)
        driver.castSpell(you, bolt, listOf(membrane)).outcome shouldBe Outcome.Done
        driver.resolveStack()

        driver.getGraveyardCardNames(opponent) shouldContain "Cathedral Membrane"
        driver.getGraveyardCardNames(you) shouldNotContain "Grizzly Bears"
        driver.getGraveyardCardNames(you) shouldNotContain "Centaur Courser"
    }
})
