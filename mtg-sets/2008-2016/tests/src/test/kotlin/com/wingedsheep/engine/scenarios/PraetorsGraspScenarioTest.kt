package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Praetor's Grasp (NPH #71) — "Search target opponent's library for a card and exile it face down.
 * Then that player shuffles. You may play that card for as long as it remains exiled."
 *
 * Ruling: other players, the owner included, can't look at the card, even one the owner already
 * knew from a scry or a reveal.
 */
class PraetorsGraspScenarioTest : ScenarioTestBase() {

    private fun TestGame.sees(player: EntityId, card: EntityId) =
        Visibility(cardRegistry, conditionEvaluator = PredicateEvaluator(cardRegistry = cardRegistry).conditions)
            .isCardIdentityVisibleTo(state, Zone.EXILE, card, player)

    private fun grasp(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Praetor's Grasp")
        .withLandsOnBattlefield(1, "Swamp", 3)
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Lightning Bolt")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Cast the Grasp and take [name], which [knownBy] already knew while it sat in the library. */
    private fun TestGame.take(name: String, knownBy: Set<EntityId> = emptySet()): EntityId {
        val card = state.getLibrary(player2Id).first { state.getEntity(it)?.get<CardComponent>()?.name == name }
        if (knownBy.isNotEmpty()) state = state.updateEntity(card) { it.with(RevealedToComponent(knownBy)) }
        castSpellTargetingPlayer(1, "Praetor's Grasp", 2).error shouldBe null
        resolveStack()
        val search = getPendingDecision()
        search.shouldBeInstanceOf<SelectCardsDecision>()
        search.playerId shouldBe player1Id
        search.minSelections shouldBe 1
        search.maxSelections shouldBe 1
        selectCards(listOf(card))
        resolveStack()
        state.getExile(player2Id).contains(card) shouldBe true
        return card
    }

    init {
        context("Praetor's Grasp") {

            test("only its controller sees the exiled card, even when its owner knew it before") {
                val game = grasp()
                val bolt = game.take("Lightning Bolt", knownBy = setOf(game.player1Id, game.player2Id))

                game.state.getEntity(bolt)!!.has<FaceDownComponent>() shouldBe true
                withClue("the searcher keeps looking at it") { game.sees(game.player1Id, bolt) shouldBe true }
                withClue("its owner doesn't") { game.sees(game.player2Id, bolt) shouldBe false }
            }

            test("you may cast the exiled card for its cost") {
                val game = grasp()
                val bolt = game.take("Lightning Bolt")

                val offered = game.getLegalActions(1).firstOrNull { (it.action as? CastSpell)?.cardId == bolt }
                offered shouldNotBe null
                offered!!.isAffordable shouldBe true
                game.execute(
                    CastSpell(
                        game.player1Id, bolt,
                        listOf(ChosenTarget.Player(game.player2Id)),
                    )
                ).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 17
            }

            test("you may play a land it exiled") {
                val game = grasp()
                val forest = game.take("Forest")

                game.execute(PlayLand(game.player1Id, forest)).error shouldBe null
                game.isOnBattlefield("Forest") shouldBe true
            }
        }
    }
}
