package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.Firespout
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Firespout (SHM #205) — {2}{R/G} Sorcery.
 *
 *   Firespout deals 3 damage to each creature without flying if {R} was spent to cast this spell and
 *   3 damage to each creature with flying if {G} was spent to cast this spell. (Do both if {R}{G} was
 *   spent.)
 *
 * Each half reads the whole cost's payment, so {G} spent on the generic part still counts.
 */
class FirespoutScenarioTest : FunSpec({

    fun castWith(red: Int, green: Int): GameTestDriver {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(Firespout))
            initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        d.putCreatureOnBattlefield(d.player2, "Birds of Paradise")
        val firespout = d.putCardInHand(d.player1, "Firespout")
        if (red > 0) d.giveMana(d.player1, Color.RED, red)
        if (green > 0) d.giveMana(d.player1, Color.GREEN, green)
        d.castSpell(d.player1, firespout).error shouldBe null
        d.bothPass().error shouldBe null
        return d
    }

    test("{R} only — damages only creatures without flying") {
        val d = castWith(red = 3, green = 0)
        d.findPermanent(d.player2, "Centaur Courser") shouldBe null
        d.findPermanent(d.player2, "Birds of Paradise") shouldNotBe null
    }

    test("{G} only — damages only creatures with flying") {
        val d = castWith(red = 0, green = 3)
        d.findPermanent(d.player2, "Centaur Courser") shouldNotBe null
        d.findPermanent(d.player2, "Birds of Paradise") shouldBe null
    }

    test("{R}{G} spent (the {G} on generic) — damages both groups") {
        val d = castWith(red = 1, green = 2)
        d.findPermanent(d.player2, "Centaur Courser") shouldBe null
        d.findPermanent(d.player2, "Birds of Paradise") shouldBe null
    }
})
