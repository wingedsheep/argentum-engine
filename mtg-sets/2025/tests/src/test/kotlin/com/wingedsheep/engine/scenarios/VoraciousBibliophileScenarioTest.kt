package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.VoraciousBibliophile
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class VoraciousBibliophileScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + VoraciousBibliophile)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a nontargeted creature does not trigger but two targets draw two cards") {
        val d = game()
        val me = d.player1
        d.putCreatureOnBattlefield(me, VoraciousBibliophile.name)
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, d.putCardInHand(me, "Grizzly Bears")).error shouldBe null
        d.bothPass()

        val creatures = d.getCreatures(me)
        d.giveMana(me, Color.BLUE, 3)
        d.castSpell(me, d.putCardInHand(me, "Frost Breath"), creatures).error shouldBe null
        val start = d.getHandSize(me)
        d.stackSize shouldBe 2
        d.bothPass()
        d.getHandSize(me) shouldBe start + 2
        d.bothPass()
        creatures.all { d.isTapped(it) } shouldBe true
    }

    test("the draw still sees the targets of a countered spell") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        d.putCreatureOnBattlefield(me, VoraciousBibliophile.name)
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
        val spell = d.state.stack.first()
        val before = d.getHandSize(me)
        d.passPriority(me)
        d.giveMana(opp, Color.BLUE, 2)
        d.castSpellWithTargets(opp, d.putCardInHand(opp, "Counterspell"),
            listOf(ChosenTarget.Spell(spell))).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.getLifeTotal(opp) shouldBe 20
        d.getHandSize(me) shouldBe before + 1
    }
})
