package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ReunionOfTheHouse
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ReunionOfTheHouseScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ReunionOfTheHouse)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the target cap is the combined power of all chosen creatures") {
        val d = game()
        val me = d.player1
        val spell = d.putCardInHand(me, ReunionOfTheHouse.name)
        val targets = listOf("Craw Wurm", "Grizzly Bears", "Grizzly Bears", "Savannah Lions").map {
            ChosenTarget.Card(d.putCardInGraveyard(me, it), me, Zone.GRAVEYARD)
        }
        d.giveMana(me, Color.WHITE, 7)
        (d.castSpellWithTargets(me, spell, targets).error != null) shouldBe true
        d.castSpellWithTargets(me, spell, targets.take(3)).error shouldBe null
        d.bothPass()
        d.getCreatures(me).toSet() shouldBe targets.take(3).map { it.cardId }.toSet()
        d.getGraveyard(me) shouldBe listOf(targets.last().cardId)
        d.getExile(me) shouldBe listOf(spell)
    }

    test("zero targets are legal and the spell still exiles itself") {
        val d = game()
        val me = d.player1
        val spell = d.putCardInHand(me, ReunionOfTheHouse.name)
        d.giveMana(me, Color.WHITE, 7)
        d.castSpell(me, spell).error shouldBe null
        d.bothPass()
        d.getExile(me) shouldBe listOf(spell)
    }
})
