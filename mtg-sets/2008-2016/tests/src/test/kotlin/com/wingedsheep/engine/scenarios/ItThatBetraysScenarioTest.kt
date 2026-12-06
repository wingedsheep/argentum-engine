package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * It That Betrays (ROE #7) — {12} Creature — Eldrazi 11/11.
 *
 * "Annihilator 2. Whenever an opponent sacrifices a nontoken permanent, put that card onto the
 * battlefield under your control."
 */
class ItThatBetraysScenarioTest : ScenarioTestBase() {

    init {
        context("It That Betrays") {

            test("permanents sacrificed to annihilator come back under the attacker's control") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardOnBattlefield(1, "It That Betrays", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withLandsOnBattlefield(2, "Swamp", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val forest = game.findPermanent("Forest")!!

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("It That Betrays" to 2)).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                withClue("the defending player chooses") { decision.playerId shouldBe game.player2Id }

                game.selectCards(listOf(bears, forest)).error shouldBe null
                // Two steal triggers fire at once; their controller orders them.
                val order = game.state.pendingDecision
                if (order is OrderObjectsDecision) {
                    game.execute(SubmitDecision(order.playerId, OrderedResponse(order.id, order.objects))).error shouldBe null
                }
                game.resolveStack()

                withClue("one trigger per sacrificed permanent returns each card") {
                    val newBears = game.findPermanent("Grizzly Bears")!!
                    val newForest = game.findPermanent("Forest")!!
                    game.state.getEntity(newBears)!!.get<ControllerComponent>()!!.playerId shouldBe game.player1Id
                    game.state.getEntity(newForest)!!.get<ControllerComponent>()!!.playerId shouldBe game.player1Id
                }
                game.isInGraveyard(2, "Grizzly Bears") shouldBe false
                game.isInGraveyard(2, "Forest") shouldBe false
                withClue("the unsacrificed Swamp stays with its controller") {
                    game.state.getEntity(game.findPermanent("Swamp")!!)!!.get<ControllerComponent>()!!.playerId shouldBe game.player2Id
                }
            }

            test("a sacrificed token is not stolen") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardOnBattlefield(1, "It That Betrays", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Savannah Lions", summoningSickness = false, isToken = true)
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val lionsToken = game.findPermanent("Savannah Lions")!!
                val forest = game.findPermanent("Forest")!!

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("It That Betrays" to 2)).error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                game.selectCards(listOf(bears, lionsToken)).error shouldBe null
                game.resolveStack()

                withClue("the nontoken Bears are stolen") {
                    val newBears = game.findPermanent("Grizzly Bears")!!
                    game.state.getEntity(newBears)!!.get<ControllerComponent>()!!.playerId shouldBe game.player1Id
                }
                withClue("the token is gone for good") { game.findPermanent("Savannah Lions") shouldBe null }
                withClue("the unsacrificed Forest stays with its controller") {
                    game.state.getEntity(forest)!!.get<ControllerComponent>()!!.playerId shouldBe game.player2Id
                }
            }
        }
    }
}
