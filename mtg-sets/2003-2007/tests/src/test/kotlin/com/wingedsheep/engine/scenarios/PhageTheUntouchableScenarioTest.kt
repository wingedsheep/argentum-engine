package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lgn.cards.PhageTheUntouchable
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Phage the Untouchable (LGN #78) — "When Phage enters, if you didn't cast it from your hand, you lose
 * the game." "You" is whoever controls Phage as it enters, who may not have cast it.
 */
class PhageTheUntouchableScenarioTest : FunSpec({

    val steal = card("Steal Any Spell") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val spell = target(TargetFilter.SpellOnStack)
            effect = Effects.GainControl(spell)
        }
    }

    fun castPhage(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(PhageTheUntouchable, steal))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val phage = d.putCardInHand(d.player1, "Phage the Untouchable")
        d.giveMana(d.player1, Color.BLACK, 7)
        d.castSpell(d.player1, phage).error shouldBe null
        return d to phage
    }

    test("casting it from your hand is safe") {
        val (d, phage) = castPhage()
        d.bothPass()

        d.getController(phage) shouldBe d.player1
        d.state.stack.isEmpty() shouldBe true
        d.state.gameOver shouldBe false
    }

    test("a player who takes Phage on the stack didn't cast it and loses the game") {
        val (d, phage) = castPhage()
        d.passPriority(d.player1)
        val thief = d.putCardInHand(d.player2, "Steal Any Spell")
        d.giveMana(d.player2, Color.BLUE, 1)
        d.castSpellWithTargets(d.player2, thief, listOf(ChosenTarget.Spell(phage))).error shouldBe null
        d.bothPass() // the theft resolves
        d.bothPass() // Phage enters under its new controller
        d.bothPass() // its trigger resolves

        d.state.gameOver shouldBe true
        d.state.winnerId shouldBe d.player1
    }
})
