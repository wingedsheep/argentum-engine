package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ForetellCard
import com.wingedsheep.engine.state.components.identity.ForetoldComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EtherealValkyrieScenarioTest : FunSpec({
    test("becoming foretold preserves both costs and does not spend a foretell action") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        val valkyrie = d.putCardInHand(p, "Ethereal Valkyrie")
        // Its printed foretell cost is {2}{W}, distinct from {2}{W}{W} reduced by {2}.
        val protector = d.putCardInHand(p, "Glorious Protector")
        d.giveMana(p, Color.WHITE, 5)
        d.giveMana(p, Color.BLUE)
        d.castSpell(p, valkyrie).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.submitCardSelection(p, listOf(protector)).error shouldBe null
        d.state.getEntity(protector)!!.has<ForetoldComponent>() shouldBe true
        d.giveMana(p, Color.WHITE, 3)
        d.submitExpectFailure(CastSpell(p, protector))
        d.putCreatureOnBattlefield(p, "Ranar the Ever-Watchful")
        val other = d.putCardInHand(p, "Cosmic Intervention")
        d.legalActions(p).single { it.action == ForetellCard(p, other) }.manaCostString shouldBe "{0}"
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opp)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p)
        d.giveMana(p, Color.WHITE, 3)
        val casts = d.legalActions(p).filter { (it.action as? CastSpell)?.cardId == protector }
        casts.map { it.manaCostString }.toSet() shouldBe setOf("{W}{W}", "{2}{W}")
        d.submitSuccess(casts.single { it.manaCostString == "{W}{W}" }.action)
    }
})
