package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * Ana Battlemage — "Kicker {2}{U} and/or {1}{B}" (two kicker abilities, CR 702.33b), each with its own
 * enters trigger: the {2}{U} kicker makes target player discard three cards, the {1}{B} kicker taps
 * target untapped creature and has it deal damage equal to its power to its controller.
 */
class AnaBattlemageScenarioTest : ScenarioTestBase() {

    private fun board(giantTapped: Boolean = false) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Ana Battlemage")
        .withLandsOnBattlefield(1, "Forest", 3)
        .withLandsOnBattlefield(1, "Island", 3)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardOnBattlefield(2, "Hill Giant", tapped = giantTapped)
        .withCardsInHand(2, "Plains", 4)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /**
     * Cast through the server-offered action for [variant] (null = unkicked), then resolve everything.
     * A player-target trigger aims at the opponent; a creature-target trigger aims at [creature]
     * (resolved lazily so Ana herself can be named once she is on the battlefield).
     */
    private fun TestGame.castAndResolve(
        variant: String?,
        onlyCreatureTarget: Boolean = false,
        creature: () -> EntityId?,
    ): Int {
        val cardId = findCardsInHand(1, "Ana Battlemage").single()
        val actions = getLegalActions(1).filter { (it.action as? CastSpell)?.cardId == cardId }
        val chosen = if (variant == null) {
            actions.single { it.actionType == "CastSpell" }
        } else {
            actions.single { it.actionType == "CastWithKicker" && it.description.endsWith("($variant)") }
        }
        execute(chosen.action).error shouldBe null
        var triggersTargeted = 0
        var guard = 0
        while (guard++ < 50) {
            when (val decision = getPendingDecision()) {
                is ChooseTargetsDecision -> {
                    val legal = decision.legalTargets.getValue(0)
                    val pick = if (player2Id in legal) {
                        player2Id
                    } else {
                        val c = creature()!!
                        if (onlyCreatureTarget) legal shouldContainExactly listOf(c) else legal.contains(c) shouldBe true
                        c
                    }
                    submitDecision(TargetsResponse(decision.id, mapOf(0 to listOf(pick)))).error shouldBe null
                    triggersTargeted++
                }
                is OrderObjectsDecision ->
                    submitDecision(OrderedResponse(decision.id, decision.objects)).error shouldBe null
                is SelectCardsDecision ->
                    selectCards(decision.options.take(decision.minSelections)).error shouldBe null
                null -> if (state.stack.isEmpty()) return triggersTargeted else passPriority().error shouldBe null
                else -> error("Unexpected decision $decision")
            }
        }
        error("stack did not settle")
    }

    private fun TestGame.isTapped(name: String): Boolean =
        state.getEntity(findPermanent(name)!!)!!.has<TappedComponent>()

    init {
        test("offers one kicked cast per kicker combination") {
            val game = board()
            game.getLegalActions(1).filter { it.actionType == "CastWithKicker" }.map { it.description } shouldContainExactly
                listOf(
                    "Cast Ana Battlemage (Kicked {2}{U})",
                    "Cast Ana Battlemage (Kicked {1}{B})",
                    "Cast Ana Battlemage (Kicked {2}{U} + {1}{B})",
                )
        }

        test("unkicked: neither trigger fires") {
            val game = board()
            game.castAndResolve(null) { game.findPermanent("Hill Giant") } shouldBe 0
            game.isOnBattlefield("Ana Battlemage") shouldBe true
            game.handSize(2) shouldBe 4
            game.isTapped("Hill Giant") shouldBe false
            game.getLifeTotal(2) shouldBe 20
        }

        test("kicked with {2}{U} only: target player discards three cards") {
            val game = board()
            game.castAndResolve("Kicked {2}{U}") { game.findPermanent("Hill Giant") } shouldBe 1
            game.handSize(2) shouldBe 1
            game.graveyardSize(2) shouldBe 3
            game.isTapped("Hill Giant") shouldBe false
            game.getLifeTotal(2) shouldBe 20
        }

        test("kicked with {1}{B} only: the creature is tapped and deals damage equal to its power to its controller") {
            val game = board()
            game.castAndResolve("Kicked {1}{B}") { game.findPermanent("Hill Giant") } shouldBe 1
            game.isTapped("Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
            game.handSize(2) shouldBe 4
        }

        test("kicked with both: both triggers fire") {
            val game = board()
            game.castAndResolve("Kicked {2}{U} + {1}{B}") { game.findPermanent("Hill Giant") } shouldBe 2
            game.handSize(2) shouldBe 1
            game.isTapped("Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 17
        }

        test("with no other untapped creature, the {1}{B} trigger must target Ana herself") {
            val game = board(giantTapped = true)
            game.castAndResolve("Kicked {1}{B}", onlyCreatureTarget = true) { game.findPermanent("Ana Battlemage") } shouldBe 1
            game.isTapped("Ana Battlemage") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
