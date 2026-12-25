package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AbilityCost
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class LibraryCostAiTest : FunSpec({
    fun payer(name: String, price: AbilityCost) = card(name) {
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        activatedAbility {
            cost = price
            effect = Effects.GainLife(1)
        }
    }

    val recycler = payer("Graveyard payment", Costs.PutFromGraveyardOnBottomOfLibrary(2))

    test("a cost paid from the graveyard rewards stocking it") {
        GraveyardSynergy.isPayoff(recycler) shouldBe true
        GraveyardSynergy.isPayoff(payer("Hand payment", Costs.PutFromHandOnTopOfLibrary())) shouldBe false
    }

    test("with no lands in play, arrange to draw a land before the spell") {
        val game = GameTestDriver().apply {
            registerCards(TestCards.all + recycler)
            initMirrorMatch(Deck.of("Mountain" to 30))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = game.activePlayer!!
        val source = game.putCreatureOnBattlefield(me, recycler.name)
        val spell = game.putCardInGraveyard(me, "Lightning Bolt")
        val land = game.putCardInGraveyard(me, "Mountain")
        game.submit(ActivateAbility(me, source, recycler.activatedAbilities.single().id)).error shouldBe null
        val ai = DecisionResponder(GameSimulator(game.cardRegistry), AIPlayer.defaultEvaluator())
        val answer = ai.respond(game.state, game.pendingDecision!!, me) as OrderedResponse
        answer.orderedObjects shouldBe listOf(land, spell)
    }
})
