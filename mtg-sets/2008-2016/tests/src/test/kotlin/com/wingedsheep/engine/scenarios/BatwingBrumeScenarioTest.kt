package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.eve.cards.BatwingBrume
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Batwing Brume (EVE #81) — {1}{W/B} Instant.
 *
 *   Prevent all combat damage that would be dealt this turn if {W} was spent to cast this spell.
 *   Each player loses 1 life for each attacking creature they control if {B} was spent to cast this
 *   spell. (Do both if {W}{B} was spent.)
 *
 * Player 1 attacks with two of three Bears, then casts the Brume paid from the pool with the given
 * colours. The life loss counts each player's *own attackers* (Player 1's held-back Bear and Player 2's
 * empty board count nothing), and the fog gates on {W} independently of the loss gating on {B}.
 */
class BatwingBrumeScenarioTest : FunSpec({

    data class Case(val label: String, val white: Int, val black: Int)

    fun run(case: Case): Pair<Int, Int> {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(BatwingBrume))
            initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val attackers = List(2) { d.putCreatureOnBattlefield(d.player1, "Grizzly Bears") }
        attackers.forEach { d.removeSummoningSickness(it) }
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears") // stays home
        val brume = d.putCardInHand(d.player1, "Batwing Brume")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, attackers, d.player2).error shouldBe null

        if (case.white > 0) d.giveMana(d.player1, Color.WHITE, case.white)
        if (case.black > 0) d.giveMana(d.player1, Color.BLACK, case.black)
        d.castSpell(d.player1, brume).error shouldBe null
        d.bothPass().error shouldBe null
        d.getGraveyardCardNames(d.player1).contains("Batwing Brume") shouldBe true

        val p1AfterBrume = d.getLifeTotal(d.player1)
        d.getLifeTotal(d.player2) shouldBe 20 // no attackers of their own: loses nothing either way

        d.passPriorityUntil(Step.END_COMBAT)
        return p1AfterBrume to d.getLifeTotal(d.player2)
    }

    test("{W} only — combat damage is prevented and nobody loses life") {
        run(Case("white", white = 2, black = 0)) shouldBe (20 to 20)
    }

    test("{B} only — the attacker's controller loses 1 per attacking creature, combat damage is dealt") {
        run(Case("black", white = 0, black = 2)) shouldBe (18 to 16)
    }

    test("{W}{B} — both halves happen") {
        run(Case("both", white = 1, black = 1)) shouldBe (18 to 20)
    }
})
