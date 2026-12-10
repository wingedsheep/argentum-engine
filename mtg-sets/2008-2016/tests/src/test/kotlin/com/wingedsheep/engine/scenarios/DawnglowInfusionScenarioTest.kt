package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.DawnglowInfusion
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Dawnglow Infusion (SHM #225) — {X}{G/W} Sorcery.
 *
 *   You gain X life if {G} was spent to cast this spell and X life if {W} was spent to cast this
 *   spell. (Do both if {G}{W} was spent.)
 *
 * Each colour adds X once, read off the whole cost's payment; spending both gains X + X as a single
 * life-gain event.
 */
class DawnglowInfusionScenarioTest : FunSpec({

    fun castWith(green: Int, white: Int, x: Int): GameTestDriver {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(DawnglowInfusion))
            initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val infusion = d.putCardInHand(d.player1, "Dawnglow Infusion")
        if (green > 0) d.giveMana(d.player1, Color.GREEN, green)
        if (white > 0) d.giveMana(d.player1, Color.WHITE, white)
        d.castXSpell(d.player1, infusion, x).error shouldBe null
        d.bothPass().error shouldBe null
        return d
    }

    test("{G} only — gains X life") {
        val d = castWith(green = 4, white = 0, x = 3)
        d.getLifeTotal(d.player1) shouldBe 23
    }

    test("{W} only — gains X life") {
        val d = castWith(green = 0, white = 4, x = 3)
        d.getLifeTotal(d.player1) shouldBe 23
    }

    test("{G}{W} spent (the {G} on generic) — gains X + X life as one life-gain event") {
        val d = castWith(green = 1, white = 3, x = 3)
        d.getLifeTotal(d.player1) shouldBe 26
        d.events.filterIsInstance<LifeChangedEvent>().count { it.playerId == d.player1 } shouldBe 1
    }
})
