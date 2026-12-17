package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.VesuvanShapeshifter
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The copy choice a permanent makes as it's turned face up (`EntersAsCopy.alsoAsTurnedFaceUp` —
 * Vesuvan Shapeshifter) is a new question inside the turn-up. The generic card-pick responder
 * answers it by simulating each pick: it copies the best creature on the board rather than
 * declining the optional choice or taking the first option.
 */
class TurnedFaceUpCopyAiTest : FunSpec({

    test("turning Vesuvan Shapeshifter face up, the AI copies the best creature on the battlefield") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + VesuvanShapeshifter)
            initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val courser = d.putCreatureOnBattlefield(opp, "Centaur Courser")
        val shifter = d.putCardInHand(me, VesuvanShapeshifter.name)
        d.giveColorlessMana(me, 3)
        d.submit(CastSpell(me, shifter, castFaceDown = true)).error shouldBe null
        d.bothPass()
        d.giveColorlessMana(me, 1)
        d.giveMana(me, Color.BLUE, 1)
        d.submit(TurnFaceUp(me, shifter)).error shouldBe null

        val simulator = GameSimulator(d.cardRegistry)
        val responder = DecisionResponder(simulator, AIPlayer.defaultEvaluator())
        simulator.decisionResolver = { state, next -> responder.respond(state, next, next.playerId) }

        val pick = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        val chosen = responder.respond(d.state, pick, me).shouldBeInstanceOf<CardsSelectedResponse>()
        chosen.selectedCards shouldBe listOf(courser)
        d.submitDecision(me, chosen).error shouldBe null
        d.state.getEntity(shifter)!!.get<CardComponent>()!!.name shouldBe "Centaur Courser"
    }
})
