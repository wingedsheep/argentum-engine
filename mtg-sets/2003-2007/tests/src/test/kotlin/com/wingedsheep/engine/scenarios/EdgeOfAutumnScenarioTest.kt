package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Edge of Autumn — ramps on four or fewer lands, and cycles by sacrificing a land the player picks. */
class EdgeOfAutumnScenarioTest : ScenarioTestBase() {

    private fun board(forests: Int, islands: Int = 0) = scenario().withPlayers()
        .withCardInHand(1, "Edge of Autumn")
        .withLandsOnBattlefield(1, "Forest", forests)
        .withLandsOnBattlefield(1, "Island", islands)
        .withCardInLibrary(1, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.offer() = getLegalActions(1).first { it.action is CycleCard }

    private fun TestGame.cycleSacrificing(lands: List<EntityId>) =
        execute((offer().action as CycleCard).copy(costPayment = AdditionalCostPayment(sacrificedPermanents = lands)))

    init {
        test("the spell fetches a basic with four lands, and does nothing with five") {
            val four = board(forests = 4).build()
            four.castSpell(1, "Edge of Autumn").error shouldBe null
            four.resolveStack()
            four.selectCards(four.state.pendingDecision.let { four.findCardsInLibrary(1, "Plains") })
            four.findPermanent("Plains") shouldNotBe null

            val five = board(forests = 5).build()
            five.castSpell(1, "Edge of Autumn").error shouldBe null
            five.resolveStack()
            five.hasPendingDecision() shouldBe false
            five.findPermanent("Plains") shouldBe null
        }

        test("cycling sacrifices the chosen land and draws, as a cycle") {
            val game = board(forests = 1, islands = 1).build()
            val offer = game.offer()
            offer.isAffordable shouldBe true
            offer.manaCostString shouldBe null
            offer.additionalCostInfo!!.validSacrificeTargets shouldContainExactlyInAnyOrder
                listOf(game.findPermanent("Forest")!!, game.findPermanent("Island")!!)

            val result = game.cycleSacrificing(listOf(game.findPermanent("Island")!!))
            result.error shouldBe null
            result.events.any { it is PermanentsSacrificedEvent } shouldBe true
            result.events.any { it is CardCycledEvent } shouldBe true
            game.findPermanent("Island") shouldBe null
            game.findPermanent("Forest") shouldNotBe null
            game.resolveStack()
            game.isInHand(1, "Plains") shouldBe true
        }

        test("a bare cycle asks which land when there is a choice, and takes the only one when there isn't") {
            val choice = board(forests = 1, islands = 1).build()
            choice.cycleCard(1, "Edge of Autumn").error shouldBe null
            choice.hasPendingDecision() shouldBe true
            choice.isInHand(1, "Edge of Autumn") shouldBe true
            choice.selectCards(listOf(choice.findPermanent("Forest")!!)).error shouldBe null
            choice.findPermanent("Forest") shouldBe null
            choice.isInGraveyard(1, "Edge of Autumn") shouldBe true
            choice.resolveStack()
            choice.isInHand(1, "Plains") shouldBe true

            val forced = board(forests = 1).build()
            forced.cycleCard(1, "Edge of Autumn").error shouldBe null
            forced.hasPendingDecision() shouldBe false
            forced.isInGraveyard(1, "Forest") shouldBe true
        }

        test("no land, a nonland or an opponent's land can't pay it") {
            val none = board(forests = 0).build()
            none.offer().isAffordable shouldBe false
            none.cycleCard(1, "Edge of Autumn").error shouldNotBe null

            val game = board(forests = 1).withCardOnBattlefield(1, "Grizzly Bears").withLandsOnBattlefield(2, "Swamp", 1).build()
            game.cycleSacrificing(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldNotBe null
            game.cycleSacrificing(listOf(game.findPermanent("Swamp")!!)).error shouldNotBe null
            val forest = game.findPermanent("Forest")!!
            game.cycleSacrificing(listOf(forest, forest)).error shouldNotBe null
            game.isInHand(1, "Edge of Autumn") shouldBe true
            game.findPermanent("Forest") shouldNotBe null
        }

        test("a land tapped for a tax on the ability can still be the one sacrificed") {
            val game = board(forests = 1).withCardOnBattlefield(2, "Tithe Taker")
                .withActivePlayer(2).withPriorityPlayer(1).build()
            game.offer().isAffordable shouldBe true
            game.cycleCard(1, "Edge of Autumn").error shouldBe null
            game.isInGraveyard(1, "Forest") shouldBe true
        }
    }
}
