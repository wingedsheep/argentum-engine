package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lrw.cards.BoggartShenanigans
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TivadarOfThorn
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Tivadar of Thorn (TSP #44): "When Tivadar enters, destroy target Goblin."
 *
 * A bare "Goblin" is any Goblin permanent, whoever controls it, and the trigger is mandatory.
 */
class TivadarOfThornScenarioTest : FunSpec({

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(TivadarOfThorn, BoggartShenanigans))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to me
    }

    fun GameTestDriver.castTivadar(me: EntityId) {
        val tivadar = putCardInHand(me, "Tivadar of Thorn")
        giveMana(me, Color.WHITE, 3)
        castSpell(me, tivadar).error shouldBe null
        bothPass()
        assertPermanentExists(me, "Tivadar of Thorn")
    }

    test("it can destroy a noncreature Goblin permanent, and only Goblins are legal targets") {
        val (driver, me) = setup()
        val opponent = driver.getOpponent(me)
        val shenanigans = driver.putPermanentOnBattlefield(opponent, "Boggart Shenanigans")
        val theirScout = driver.putCreatureOnBattlefield(opponent, "Test Goblin Scout")
        val myScout = driver.putCreatureOnBattlefield(me, "Test Goblin Scout")
        driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        driver.castTivadar(me)
        val decision = driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.playerId shouldBe me
        decision.legalTargets.getValue(0) shouldContainExactlyInAnyOrder listOf(shenanigans, theirScout, myScout)

        driver.submitTargetSelection(me, listOf(shenanigans))
        driver.bothPass()
        driver.assertInGraveyard(opponent, "Boggart Shenanigans")
        driver.findPermanent(opponent, "Test Goblin Scout") shouldBe theirScout
        driver.findPermanent(me, "Test Goblin Scout") shouldBe myScout
    }

    test("it must destroy your own Goblin when that is the only one") {
        val (driver, me) = setup()
        val myScout = driver.putCreatureOnBattlefield(me, "Test Goblin Scout")

        driver.castTivadar(me)
        val decision = driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        withClue("the trigger is not optional") {
            decision.targetRequirements.single().minTargets shouldBe 1
            decision.canCancel shouldBe false
        }
        driver.submitTargetSelection(me, listOf(myScout))
        driver.bothPass()
        driver.assertInGraveyard(me, "Test Goblin Scout")
    }

    test("with no Goblin on the battlefield the trigger is removed and Tivadar stays") {
        val (driver, me) = setup()
        driver.putCreatureOnBattlefield(driver.getOpponent(me), "Savannah Lions")

        driver.castTivadar(me)
        driver.pendingDecision shouldBe null
        driver.state.stack.size shouldBe 0
        driver.assertPermanentExists(me, "Tivadar of Thorn")
    }
})
