package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.bfz.cards.TurnAgainst
import com.wingedsheep.mtg.sets.definitions.plc.cards.FatalFrenzy
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Fatal Frenzy (PLC #98) — "Until end of turn, target creature you control gains trample and gets
 * +X/+0, where X is its power. Sacrifice it at the beginning of the next end step."
 *
 * The delayed sacrifice has to remember the targeted creature after the spell is gone, and per the
 * 2007-02-01 ruling it must not sacrifice a creature you no longer control at end of turn.
 */
class FatalFrenzyScenarioTest : FunSpec({

    data class Setup(val driver: GameTestDriver, val alice: EntityId, val bob: EntityId, val bears: EntityId)

    fun setup(): Setup {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FatalFrenzy, TurnAgainst))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        val alice = driver.activePlayer!!
        val bob = driver.getOpponent(alice)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bears = driver.putCreatureOnBattlefield(alice, "Grizzly Bears")
        return Setup(driver, alice, bob, bears)
    }

    fun Setup.castFrenzy() {
        driver.giveMana(alice, Color.RED, 3)
        driver.castSpell(alice, driver.putCardInHand(alice, "Fatal Frenzy"), listOf(bears)).error shouldBe null
        driver.bothPass()
    }

    test("doubles power and grants trample, then the creature is sacrificed at the next end step") {
        val s = setup()
        s.castFrenzy()
        val d = s.driver

        withClue("a 2/2 becomes a 4/2 with trample") {
            d.state.projectedState.getPower(s.bears) shouldBe 4
            d.state.projectedState.getToughness(s.bears) shouldBe 2
            d.state.projectedState.hasKeyword(s.bears, Keyword.TRAMPLE) shouldBe true
        }

        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("the sacrifice waits for the end step") {
            d.findPermanent(s.alice, "Grizzly Bears") shouldNotBe null
        }

        d.passPriorityUntil(Step.END)
        d.bothPass()
        d.findPermanent(s.alice, "Grizzly Bears") shouldBe null
        d.assertInGraveyard(s.alice, "Grizzly Bears")
    }

    test("a creature you no longer control at end of turn isn't sacrificed") {
        val s = setup()
        s.castFrenzy()
        val d = s.driver

        // Bob takes the frenzied Bears until end of turn — control still his when the end step begins.
        d.passPriority(s.alice)
        d.giveMana(s.bob, Color.RED, 5)
        d.castSpell(s.bob, d.putCardInHand(s.bob, "Turn Against"), listOf(s.bears)).error shouldBe null
        d.bothPass()
        d.state.projectedState.getController(s.bears) shouldBe s.bob

        d.passPriorityUntil(Step.END)
        d.bothPass()
        withClue("the delayed trigger's controller doesn't control the Bears, so nothing is sacrificed") {
            d.state.getBattlefield().contains(s.bears) shouldBe true
        }
    }

    test("can't target a creature an opponent controls") {
        val s = setup()
        val d = s.driver
        val theirBears = d.putCreatureOnBattlefield(s.bob, "Grizzly Bears")
        d.giveMana(s.alice, Color.RED, 3)
        d.castSpell(s.alice, d.putCardInHand(s.alice, "Fatal Frenzy"), listOf(theirBears)).error shouldNotBe null
    }
})
