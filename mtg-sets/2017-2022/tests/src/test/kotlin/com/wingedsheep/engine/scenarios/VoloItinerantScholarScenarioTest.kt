package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.VoloItinerantScholar
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class VoloItinerantScholarScenarioTest : FunSpec({
    val wizard = card("Test Journal Wizard") {
        manaCost = "{U}"
        typeLine = "Creature — Human Wizard"
        power = 1
        toughness = 1
    }

    test("notes are restricted to the spell's types and belong to the targeted Journal") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(VoloItinerantScholar, PredefinedTokens.VolosJournal, wizard))
        d.initMirrorMatch(Deck.of("Island" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val volo = d.putCardInHand(me, VoloItinerantScholar.name)
        d.giveMana(me, Color.BLUE, 3)
        d.castSpell(me, volo).error shouldBe null
        d.bothPass()
        d.bothPass()
        val journal = d.findPermanent(me, "Volo's Journal")!!
        d.removeSummoningSickness(volo)

        for (type in listOf("Wizard", "Human")) {
            d.giveMana(me, Color.BLUE)
            d.castSpell(me, d.putCardInHand(me, wizard.name)).error shouldBe null
            d.bothPass()
            val pick = d.pendingDecision as ChooseOptionDecision
            pick.options.toSet() shouldBe if (type == "Wizard") setOf("Human", "Wizard") else setOf("Human")
            d.submitDecision(me, OptionChosenResponse(pick.id, pick.options.indexOf(type)))
            d.bothPass()
        }
        val before = d.getHandSize(me)
        d.giveColorlessMana(me, 2)
        d.submit(ActivateAbility(
            me, volo, VoloItinerantScholar.script.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Permanent(journal))
        )).error shouldBe null
        d.bothPass()
        d.getHandSize(me) shouldBe before + 2
    }
})
