package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Yavimaya Dryad (TSP #235) — forestwalk, and an enters trigger that may fetch a Forest card tapped
 * under target player's control.
 */
class YavimayaDryadScenarioTest : ScenarioTestBase() {

    private fun castingGame() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Yavimaya Dryad")
        .withLandsOnBattlefield(1, "Forest", 3)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Dryad Arbor")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Casts the Dryad, targets [player] with its trigger and stops at the "you may" question. */
    private fun TestGame.castTargeting(player: EntityId) {
        castSpell(1, "Yavimaya Dryad").error shouldBe null
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
        resolveStack()

        val targeting = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        targeting.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(player1Id, player2Id)
        selectTargets(listOf(player)).error shouldBe null
        resolveStack()

        getPendingDecision().shouldBeInstanceOf<YesNoDecision>().playerId shouldBe player1Id
    }

    private fun ExecutionResult.shuffledLibraries(): List<EntityId> =
        events.filterIsInstance<LibraryShuffledEvent>().map { it.playerId }

    init {
        test("the Forest enters tapped under the target opponent's control and stays owned by you") {
            val game = castingGame()
            val forest = game.findCardsInLibrary(1, "Forest").single()
            val arbor = game.findCardsInLibrary(1, "Dryad Arbor").single()
            game.castTargeting(game.player2Id)
            game.answerYesNo(true).error shouldBe null

            val search = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            search.playerId shouldBe game.player1Id
            search.options shouldContainExactlyInAnyOrder listOf(forest, arbor)
            val result = game.selectCards(listOf(forest))
            result.error shouldBe null

            game.findPermanents("Forest").contains(forest) shouldBe true
            game.state.projectedState.getController(forest) shouldBe game.player2Id
            game.state.getEntity(forest)!!.get<CardComponent>()!!.ownerId shouldBe game.player1Id
            game.state.getEntity(forest)!!.has<TappedComponent>() shouldBe true
            result.shuffledLibraries() shouldBe listOf(game.player1Id)
        }

        test("you can target yourself and find a nonbasic Forest") {
            val game = castingGame()
            val arbor = game.findCardsInLibrary(1, "Dryad Arbor").single()
            game.castTargeting(game.player1Id)
            game.answerYesNo(true).error shouldBe null
            game.selectCards(listOf(arbor)).error shouldBe null

            game.findPermanent("Dryad Arbor") shouldBe arbor
            game.state.projectedState.getController(arbor) shouldBe game.player1Id
            game.state.getEntity(arbor)!!.has<TappedComponent>() shouldBe true
        }

        test("declining the search neither moves a card nor shuffles") {
            val game = castingGame()
            val library = game.state.getLibrary(game.player1Id)
            game.castTargeting(game.player2Id)
            val result = game.answerYesNo(false)

            result.error shouldBe null
            result.shuffledLibraries() shouldBe emptyList()
            game.hasPendingDecision() shouldBe false
            game.state.getLibrary(game.player1Id) shouldBe library
        }

        test("searching and finding nothing still shuffles") {
            val game = castingGame()
            game.castTargeting(game.player2Id)
            game.answerYesNo(true).error shouldBe null
            val result = game.skipSelection()

            result.error shouldBe null
            result.shuffledLibraries() shouldBe listOf(game.player1Id)
            game.state.getLibrary(game.player1Id).size shouldBe 3
        }

        listOf("Forest" to false, "Island" to true).forEach { (land, blockable) ->
            test("a defender with ${if (blockable) "only an" else "a"} $land ${if (blockable) "can" else "can't"} block it") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Yavimaya Dryad")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, land)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Yavimaya Dryad" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

                val block = game.declareBlockers(mapOf("Grizzly Bears" to listOf("Yavimaya Dryad")))
                if (blockable) block.error shouldBe null else block.error shouldNotBe null
            }
        }
    }
}
