package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.blb.cards.OsteomancerAdept
import com.wingedsheep.mtg.sets.definitions.stx.cards.BayouGroff
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Until end of turn, you may cast creature spells from your graveyard by foraging" (Osteomancer
 * Adept) is spent in the turn it is granted: with the grant live, the AI casts the creature card it
 * makes castable from its graveyard, paying the forage and the creature's own costs. That is the
 * timing reading the audit credits, and the effect reads as recursion.
 */
class ForageGraveyardCastAiTest : FunSpec({

    test("with the forage grant live, the AI casts Bayou Groff from its graveyard and pays forage and the sacrifice") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(OsteomancerAdept, BayouGroff, PredefinedTokens.Food))
            initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val food = d.putPermanentOnBattlefield(d.player1, "Food")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val groff = d.putCardInGraveyard(d.player1, "Bayou Groff")
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        d.giveMana(d.player1, Color.GREEN, 2)

        // A land drop may come first; the cast is what the grant is for.
        val ai = AIPlayer.create(d.cardRegistry, d.player1, AiProfile.LIVE)
        var action = ai.chooseAction(d.state)
        if (action is PlayLand) {
            d.submitSuccess(action)
            action = ai.chooseAction(d.state)
        }
        withClue("chose $action") { (action as? CastSpell)?.cardId shouldBe groff }
        val result = d.submit(action)
        withClue("cast failed: ${result.error}") { result.outcome shouldBe Outcome.Done }
        d.getGraveyard(d.player1) shouldContain food
        d.getGraveyard(d.player1) shouldContain bears
    }

    test("Osteomancer Adept's grant reads as recursion, and the audit knows when to spend it") {
        val registry = GameTestDriver().apply { registerCards(TestCards.all + OsteomancerAdept) }.cardRegistry
        val adept = registry.requireCard("Osteomancer Adept")
        CardIntentAnalyzer.analyze(adept).tags shouldContain IntentTag.RECURSION
        val reading = AiReadingAudit.read(adept)
        withClue("$reading") { reading.flags.none { it.key.startsWith("timing") || it.key.startsWith("intent") } shouldBe true }
    }
})
