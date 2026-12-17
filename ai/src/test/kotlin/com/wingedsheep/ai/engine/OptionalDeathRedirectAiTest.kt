package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PulmonicSliver
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pulmonic Sliver's granted "If this permanent would be put into a graveyard, you may put it on top
 * of its owner's library instead": the AI reads it as recursion — each dying Sliver of ours comes
 * back as the next draw — and, asked as its Sliver dies, keeps the card.
 */
class OptionalDeathRedirectAiTest : FunSpec({
    test("the granted top-of-library death redirect reads as recursion") {
        val grant = PulmonicSliver.script.staticAbilities[1]
        CardIntentAnalyzer.staticTags(grant) shouldContain IntentTag.RECURSION
        val reading = AiReadingAudit.read(PulmonicSliver)
        withClue("$reading") { reading.readFully shouldBe true }
    }

    test("asked as its own Sliver is bolted, the AI puts it on top of its library") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + PulmonicSliver)
            initMirrorMatch(Deck.of("Mountain" to 30), skipMulligans = true)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val caster = d.activePlayer!!
        val ai = d.getOpponent(caster)
        val sliver = d.putCreatureOnBattlefield(ai, "Pulmonic Sliver")
        d.giveMana(caster, Color.RED, 1)
        d.castSpell(caster, d.putCardInHand(caster, "Lightning Bolt"), listOf(sliver)).error shouldBe null
        d.bothPass()

        val decision = d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        decision.playerId shouldBe ai
        val simulator = GameSimulator(d.cardRegistry)
        val responder = DecisionResponder(simulator, AIPlayer.defaultEvaluator())
        simulator.decisionResolver = { state, next -> responder.respond(state, next, next.playerId) }
        responder.respond(d.state, decision, ai).shouldBeInstanceOf<YesNoResponse>().choice shouldBe true
    }
})
