package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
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

    test("a blocked Battlefield Scrounger recycles three Forests and keeps lethal trample") {
        val game = GameTestDriver().apply {
            registerCards(TestCards.all)
            initMirrorMatch(Deck.of("Forest" to 30))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = game.player1
        val opponent = game.player2
        game.setLifeTotal(opponent, 5)
        for (land in game.getHand(me)) {
            game.replaceState(game.state.moveToZone(land, ZoneKey(me, Zone.HAND), ZoneKey(me, Zone.BATTLEFIELD)))
        }
        val scrounger = game.cardRegistry.requireCard("Battlefield Scrounger")
        val attacker = game.putCreatureOnBattlefield(me, scrounger.name)
        game.removeSummoningSickness(attacker)
        val blocker = game.putCreatureOnBattlefield(opponent, "Raging Goblin")
        game.putCardInGraveyard(me, "Brawn")
        val forests = List(6) { game.putCardInGraveyard(me, "Forest") }
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        game.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
        game.passPriorityUntil(Step.DECLARE_BLOCKERS)
        game.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).error shouldBe null
        game.submit(ActivateAbility(me, attacker, scrounger.activatedAbilities.single().id)).error shouldBe null

        val ai = AIPlayer.create(game.cardRegistry, me, AiProfile.LIVE)
        val pick = ai.respondToDecision(game.state, game.pendingDecision!!) as CardsSelectedResponse
        pick.selectedCards shouldBe forests.take(3)
        game.submitDecision(me, pick).error shouldBe null
        val order = ai.respondToDecision(game.state, game.pendingDecision!!) as OrderedResponse
        order.orderedObjects shouldBe pick.selectedCards
        game.submitDecision(me, order).error shouldBe null
        game.state.getLibrary(me).takeLast(3) shouldBe order.orderedObjects
        game.assertInGraveyard(me, "Brawn")
        game.bothPass().error shouldBe null
        game.state.projectedState.getPower(attacker) shouldBe 6
        game.state.projectedState.hasKeyword(attacker, Keyword.TRAMPLE) shouldBe true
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
