package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.FacelessDevourer
import com.wingedsheep.mtg.sets.definitions.tsp.cards.LooterIlKor
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ShadowSliver
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Faceless Devourer (TSP #108): two separate triggers, a mandatory "exile another target creature
 * with shadow" on entering and a linked return on leaving.
 */
class FacelessDevourerScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FacelessDevourer, LooterIlKor, ShadowSliver))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, me, driver.getOpponent(me))
    }

    /** Cast the Devourer and resolve it, leaving its enters trigger waiting for a target. */
    fun GameTestDriver.castDevourer(me: EntityId): EntityId {
        val devourer = putCardInHand(me, "Faceless Devourer")
        giveMana(me, Color.BLACK, 3)
        castSpell(me, devourer).error shouldBe null
        bothPass()
        return devourer
    }

    /** Kill [creature] with a Bolt, leaving whatever that triggers on the stack. */
    fun GameTestDriver.bolt(me: EntityId, creature: EntityId) {
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED, 1)
        castSpell(me, bolt, listOf(creature)).error shouldBe null
        bothPass()
        getGraveyard(me) shouldContain creature
    }

    test("the exiled creature returns under its owner's control when the Devourer dies") {
        val (driver, me, opponent) = setup()
        val looter = driver.putCreatureOnBattlefield(opponent, "Looter il-Kor")

        val devourer = driver.castDevourer(me)
        driver.submitTargetSelection(me, listOf(looter)).error shouldBe null
        driver.bothPass()
        driver.getExile(opponent) shouldContain looter

        driver.bolt(me, devourer)
        driver.bothPass()
        driver.getExile(opponent) shouldNotContain looter
        driver.state.getBattlefield(opponent) shouldContain looter
        driver.getController(looter) shouldBe opponent
    }

    test("if the Devourer leaves before its enters trigger resolves, the creature is exiled for good") {
        val (driver, me, opponent) = setup()
        val looter = driver.putCreatureOnBattlefield(opponent, "Looter il-Kor")

        val devourer = driver.castDevourer(me)
        driver.submitTargetSelection(me, listOf(looter)).error shouldBe null
        driver.bolt(me, devourer)
        withClue("the leaves trigger sits above the enters trigger") {
            driver.state.stack.size shouldBe 2
        }

        driver.bothPass()
        withClue("the leaves trigger finds nothing to return") {
            driver.state.stack.size shouldBe 1
            driver.state.getBattlefield(opponent) shouldContain looter
        }

        driver.bothPass()
        driver.state.stack.size shouldBe 0
        driver.getExile(opponent) shouldContain looter
        driver.state.getBattlefield(opponent) shouldNotContain looter
    }

    test("the target is mandatory and must be another creature that currently has shadow") {
        val (driver, me, opponent) = setup()
        val myLooter = driver.putCreatureOnBattlefield(me, "Looter il-Kor")
        // Shadow Sliver has shadow only through its own static ability.
        val sliver = driver.putCreatureOnBattlefield(opponent, "Shadow Sliver")
        driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        driver.castDevourer(me)
        val decision = driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.legalTargets.getValue(0) shouldContainExactlyInAnyOrder listOf(myLooter, sliver)
        decision.targetRequirements.single().minTargets shouldBe 1
    }

    test("with no other shadow creature the enters trigger is removed and the Devourer stays") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        val devourer = driver.castDevourer(me)
        driver.pendingDecision shouldBe null
        driver.state.stack.size shouldBe 0
        driver.state.getBattlefield(me) shouldContain devourer
        driver.state.getBattlefield(opponent) shouldContain courser
    }

    test("a Devourer exiled by a second one frees its captive, and is a new object when it returns") {
        val (driver, me, opponent) = setup()
        val looter = driver.putCreatureOnBattlefield(opponent, "Looter il-Kor")

        val first = driver.castDevourer(me)
        driver.submitTargetSelection(me, listOf(looter)).error shouldBe null
        driver.bothPass()
        driver.getExile(opponent) shouldContain looter

        val second = driver.castDevourer(me)
        driver.submitTargetSelection(me, listOf(first)).error shouldBe null
        driver.bothPass()
        driver.getExile(me) shouldContain first
        driver.bothPass()
        withClue("the first Devourer left, so its captive came back") {
            driver.state.getBattlefield(opponent) shouldContain looter
        }

        driver.bolt(me, second)
        driver.bothPass()
        driver.state.getBattlefield(me) shouldContain first
        withClue("the returned Devourer's enters trigger must take the Looter again") {
            driver.submitTargetSelection(me, listOf(looter)).error shouldBe null
        }
        driver.bothPass()
        driver.getExile(opponent) shouldContain looter
        driver.state.getBattlefield(me) shouldContain first
    }
})
