package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.bbd.cards.ArcaneArtisan
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ArcaneArtisanScenarioTest : FunSpec({
    test("the chosen player creates the copy and it leaves only at the end step after the Artisan dies") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        val artisan = d.putCreatureOnBattlefield(p, "Arcane Artisan")
        val bear = d.putCardInHand(opp, "Grizzly Bears")
        d.removeSummoningSickness(artisan)
        d.giveMana(p, Color.BLUE, 3)
        d.submitSuccess(ActivateAbility(
            p, artisan, ArcaneArtisan.activatedAbilities.single().id, targets = listOf(ChosenTarget.Player(opp)),
        ))
        d.bothPass()
        d.submitCardSelection(opp, listOf(bear)).error shouldBe null
        (bear in d.getExile(opp)) shouldBe true
        val token = d.getCreatures(opp).single()
        d.getCardName(token) shouldBe "Grizzly Bears"
        d.giveMana(p, Color.RED)
        d.castSpell(p, d.putCardInHand(p, "Lightning Bolt"), listOf(artisan)).error shouldBe null
        d.bothPass()
        d.bothPass()
        (token in d.getCreatures(opp)) shouldBe true
        d.passPriorityUntil(Step.END)
        d.bothPass()
        (token in d.getCreatures(opp)) shouldBe false
    }
})
