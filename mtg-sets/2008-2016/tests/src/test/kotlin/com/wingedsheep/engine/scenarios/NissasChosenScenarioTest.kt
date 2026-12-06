package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.zen.cards.NissasChosen
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Nissa's Chosen (ZEN #171) — "If this creature would die, put it on the bottom of its owner's
 * library instead."
 *
 * Destroyed or dealt lethal damage, it goes under its owner's library rather than to the graveyard.
 */
class NissasChosenScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(NissasChosen))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.library(player: EntityId) = state.getZone(ZoneKey(player, Zone.LIBRARY))

    fun GameTestDriver.cast(caster: EntityId, spell: String, color: Color, mana: Int, target: EntityId) {
        giveMana(caster, color, mana)
        val card = putCardInHand(caster, spell)
        castSpellWithTargets(caster, card, listOf(ChosenTarget.Permanent(target))).error shouldBe null
        var guard = 0
        while (stackSize > 0 && guard++ < 20) bothPass()
    }

    test("destroyed, it goes to the bottom of its owner's library instead of the graveyard") {
        val d = newGame()
        val you = d.activePlayer!!
        val chosen = d.putCreatureOnBattlefield(you, "Nissa's Chosen")
        val before = d.library(you)

        d.cast(you, "Doom Blade", Color.BLACK, 2, chosen)

        d.getGraveyard(you) shouldNotContain chosen
        withClue("bottom of the owner's library, under every card already there") {
            d.library(you).last() shouldBe chosen
            d.library(you).dropLast(1) shouldBe before
        }
    }

    test("lethal damage puts it on the bottom as well") {
        val d = newGame()
        val you = d.activePlayer!!
        val chosen = d.putCreatureOnBattlefield(you, "Nissa's Chosen")

        d.cast(you, "Lightning Bolt", Color.RED, 1, chosen)

        d.getGraveyard(you) shouldNotContain chosen
        d.library(you).last() shouldBe chosen
    }
})
