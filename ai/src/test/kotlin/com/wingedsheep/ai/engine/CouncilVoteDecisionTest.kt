package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CouncilVoteDecisionTest : FunSpec({
    test("with votes still to come, the AI votes for what it wants to happen") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all)
            initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val (caster, ai) = d.player1 to d.player2
        d.putPermanentOnBattlefield(ai, "Serra Angel")
        val elves = d.putPermanentOnBattlefield(ai, "Llanowar Elves")
        val judgment = d.putCardInHand(caster, "Council's Judgment")
        d.giveMana(caster, Color.WHITE, 3)
        d.castSpell(caster, judgment).error shouldBe null
        d.bothPass()

        // The caster votes first; answer that ballot as if the AI sat in the caster's seat.
        val responder = DecisionResponder(GameSimulator(d.cardRegistry), AIPlayer.defaultEvaluator())
        val ballot = d.pendingDecision!!
        val angel = d.findPermanent(ai, "Serra Angel")!!
        responder.respond(d.state, ballot, caster) shouldBe CardsSelectedResponse(ballot.id, listOf(angel))

        d.submitDecision(caster, CardsSelectedResponse(ballot.id, listOf(angel)))
        val own = d.pendingDecision!!
        own.playerId shouldBe ai
        responder.respond(d.state, own, ai) shouldBe CardsSelectedResponse(own.id, listOf(elves))
    }
})
