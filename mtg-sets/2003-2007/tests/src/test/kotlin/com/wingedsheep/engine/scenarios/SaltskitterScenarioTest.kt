package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.Saltskitter
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MomentaryBlink
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Saltskitter (FUT #14) — "Whenever another creature enters, exile this creature. Return this
 * creature to the battlefield under its owner's control at the beginning of the next end step."
 */
class SaltskitterScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(Saltskitter, MomentaryBlink))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    test("another creature entering exiles it, and it returns at the beginning of the next end step") {
        val d = driver()
        val p1 = d.player1
        val skitter = d.putCreatureOnBattlefield(p1, "Saltskitter")
        val bears = d.putCardInHand(p1, "Grizzly Bears")
        d.giveMana(p1, Color.GREEN, 2)

        d.castSpell(p1, bears).error shouldBe null
        d.bothPass() // Grizzly Bears resolves; Saltskitter's trigger goes on the stack
        d.findPermanent(p1, "Grizzly Bears") shouldNotBe null
        d.findPermanent(p1, "Saltskitter") shouldBe skitter

        d.bothPass() // the trigger resolves
        withClue("Saltskitter is exiled") {
            d.findPermanent(p1, "Saltskitter") shouldBe null
            d.getExileCardNames(p1) shouldContain "Saltskitter"
        }

        d.passPriorityUntil(Step.END)
        var guard = 0
        while (d.findPermanent(p1, "Saltskitter") == null && guard++ < 5) d.bothPass()

        withClue("Saltskitter is back on the battlefield under its owner's control") {
            d.findPermanent(p1, "Saltskitter") shouldNotBe null
            d.getExileCardNames(p1) shouldNotContain "Saltskitter"
        }
    }

    test("a Saltskitter blinked in response is a new object: it is not exiled and nothing returns") {
        val d = driver()
        val p1 = d.player1
        val skitter = d.putCreatureOnBattlefield(p1, "Saltskitter")
        val bears = d.putCardInHand(p1, "Grizzly Bears")
        d.giveMana(p1, Color.GREEN, 2)

        d.castSpell(p1, bears).error shouldBe null
        d.bothPass() // Grizzly Bears resolves; Saltskitter's trigger goes on the stack
        d.stackSize shouldBe 1

        val blink = d.putCardInHand(p1, "Momentary Blink")
        d.giveMana(p1, Color.WHITE, 2)
        d.castSpell(p1, blink, listOf(skitter)).error shouldBe null
        d.bothPass() // Momentary Blink resolves: Saltskitter leaves and returns as a new object
        withClue("Saltskitter entering does not trigger itself — only another creature does") {
            d.stackSize shouldBe 1
        }
        d.state.getBattlefield() shouldContain skitter

        d.bothPass() // the original trigger resolves, but its Saltskitter no longer exists
        d.state.stack.shouldBeEmpty()
        withClue("the returned Saltskitter is a new object, so the old trigger cannot exile it") {
            d.state.getBattlefield() shouldContain skitter
            d.getExileCardNames(p1) shouldNotContain "Saltskitter"
        }

        d.passPriorityUntil(Step.END)
        repeat(3) { if (d.state.stack.isNotEmpty()) d.bothPass() }
        withClue("nothing was exiled, so nothing returns and Saltskitter stays put") {
            d.state.getBattlefield() shouldContain skitter
            d.getExileCardNames(p1) shouldNotContain "Saltskitter"
        }
    }
})
