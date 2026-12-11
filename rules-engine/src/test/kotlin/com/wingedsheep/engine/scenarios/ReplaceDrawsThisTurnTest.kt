package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `Effects.ReplaceDrawsThisTurn(effect, player)` — the turn-long draw replacement
 * (`DrawReplacementSpan.EACH_DRAW_THIS_TURN`): "Until end of turn, if target player would draw a
 * card, instead that player skips that draw and you draw a card" (Plagiarize).
 *
 * Pins: every draw the named player would make this turn is replaced, not only the next one; a
 * multi-card draw is that many individual draws (CR 121.2), each replaced; the replacement stays
 * the caster's ("you" draws), and the caster's own draws are untouched; aimed at the caster, the
 * replacement draw isn't re-replaced by the same shield (CR 614.5), so it is a plain draw with no
 * loop; and the shield ends with the turn.
 */
class ReplaceDrawsThisTurnTest : FunSpec({

    val plagiarizeLike = card("Turn-Long Draw Theft") {
        manaCost = "{0}"; typeLine = "Instant"
        spell {
            val p = target(Targets.Player)
            effect = Effects.ReplaceDrawsThisTurn(Effects.DrawCards(1), player = p)
        }
    }
    val drawTwoEach = card("Each Player Draws Two") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.DrawCards(2, EffectTarget.PlayerRef(Player.Each)) }
    }
    val drawOneEach = card("Each Player Draws One") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(plagiarizeLike, drawTwoEach, drawOneEach))
        initMirrorMatch(Deck.of("Forest" to 40)); passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.cast(p: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        castSpell(p, putCardInHand(p, name), targets).error shouldBe null
        bothPass()
    }

    test("every draw the named player would make this turn goes to the caster instead") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.cast(me, plagiarizeLike.name, listOf(opp))
        val (myHand, oppHand) = d.getHandSize(me) to d.getHandSize(opp)

        d.cast(me, drawOneEach.name)
        withClue("first draw: the opponent skips it and I draw instead, on top of my own draw") {
            d.getHandSize(opp) shouldBe oppHand
            d.getHandSize(me) shouldBe myHand + 2
        }

        d.cast(me, drawOneEach.name)
        withClue("the shield isn't spent: the opponent's second draw is replaced too") {
            d.getHandSize(opp) shouldBe oppHand
            d.getHandSize(me) shouldBe myHand + 4
        }
    }

    test("a multi-card draw is that many draws, each replaced (CR 121.2)") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.cast(me, plagiarizeLike.name, listOf(opp))
        val (myHand, oppHand) = d.getHandSize(me) to d.getHandSize(opp)

        d.cast(me, drawTwoEach.name)
        d.getHandSize(opp) shouldBe oppHand
        d.getHandSize(me) shouldBe myHand + 4
    }

    test("aimed at the caster, the replacement draw isn't replaced again (CR 614.5)") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.cast(me, plagiarizeLike.name, listOf(me))
        val (myHand, oppHand) = d.getHandSize(me) to d.getHandSize(opp)

        d.cast(me, drawOneEach.name)
        d.getHandSize(me) shouldBe myHand + 1
        d.getHandSize(opp) shouldBe oppHand + 1
    }

    test("the shield ends with the turn: the opponent's next draw step draw is their own") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.cast(me, plagiarizeLike.name, listOf(opp))
        val (myHand, oppHand) = d.getHandSize(me) to d.getHandSize(opp)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.getHandSize(opp) shouldBe oppHand + 1
        d.getHandSize(me) shouldBe myHand
    }
})
