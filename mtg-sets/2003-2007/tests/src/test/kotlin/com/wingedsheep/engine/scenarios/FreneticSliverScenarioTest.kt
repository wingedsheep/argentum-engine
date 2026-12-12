package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CoinFlipEvent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.FreneticSliver
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MomentaryBlink
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Frenetic Sliver (PLC #157) — All Slivers have "{0}: If this permanent is on the battlefield, flip
 * a coin. If you win the flip, exile this permanent and return it to the battlefield under its
 * owner's control at the beginning of the next end step. If you lose the flip, sacrifice it."
 */
class FreneticSliverScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(FreneticSliver, MomentaryBlink))
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.activate(sliver: EntityId) {
        val ability = legalActions(player1).map { it.action }
            .filterIsInstance<ActivateAbility>().first { it.sourceId == sliver }
        submit(ability).error shouldBe null
    }

    test("activated twice in response to itself, it flips one coin: a win blinks it, a loss sacrifices it") {
        val seen = mutableSetOf<Boolean>()
        var games = 0
        while (seen.size < 2 && games++ < 64) {
            val d = driver()
            val sliver = d.putCreatureOnBattlefield(d.player1, "Frenetic Sliver")
            d.activate(sliver)
            d.activate(sliver)

            val flips = d.bothPass().events.filterIsInstance<CoinFlipEvent>()
            flips.size shouldBe 1
            val won = flips.single().won
            seen += won
            withClue("the Sliver is gone, so the older activation flips nothing") {
                d.bothPass().events.filterIsInstance<CoinFlipEvent>().shouldBeEmpty()
            }

            d.state.getBattlefield() shouldNotContain sliver
            if (won) {
                d.getExile(d.player1) shouldContain sliver
                d.passPriorityUntil(Step.END)
                d.bothPass()
                withClue("it returns at the beginning of the next end step") {
                    d.state.getBattlefield() shouldContain sliver
                }
            } else {
                d.getGraveyard(d.player1) shouldContain sliver
            }
        }
        withClue("both outcomes of the flip were exercised") {
            seen shouldContainExactlyInAnyOrder setOf(true, false)
        }
    }

    test("a Sliver blinked in response is a new object, so no coin is flipped for it") {
        val d = driver()
        val sliver = d.putCreatureOnBattlefield(d.player1, "Frenetic Sliver")
        d.activate(sliver)

        val blink = d.putCardInHand(d.player1, "Momentary Blink")
        d.giveMana(d.player1, Color.WHITE, 2)
        d.castSpell(d.player1, blink, listOf(sliver)).error shouldBe null
        d.bothPass()
        d.state.getBattlefield() shouldContain sliver

        d.bothPass().events.filterIsInstance<CoinFlipEvent>().shouldBeEmpty()
        d.state.stack.shouldBeEmpty()
        d.state.getBattlefield() shouldContain sliver
    }
})
