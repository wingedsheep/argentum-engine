package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class TidehollowScullerScenarioTest : ScenarioTestBase() {

    init {
        context("Tidehollow Sculler") {

            test("exiles a chosen nonland card and returns it to its owner's hand when Sculler leaves") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Tidehollow Sculler")
                    .withCardInHand(1, "Murder")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withLandsOnBattlefield(1, "Swamp", 3)
                    .withCardInHand(2, "Hill Giant")
                    .withCardInHand(2, "Forest")
                    .withCardInLibrary(1, "Swamp")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Tidehollow Sculler")
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id))
                game.resolveStack()

                val giantId = game.findCardsInHand(2, "Hill Giant").first()
                game.selectCards(listOf(giantId))

                withClue("the chosen nonland card is exiled and the land stays in hand") {
                    game.isInHand(2, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id).any { id ->
                        game.state.getEntity(id)?.get<CardComponent>()?.name == "Hill Giant"
                    } shouldBe true
                    game.isInHand(2, "Forest") shouldBe true
                }

                val scullerId = game.findPermanent("Tidehollow Sculler")!!
                game.castSpell(1, "Murder", scullerId).error shouldBe null
                game.resolveStack()

                withClue("the exiled card returns to its owner's hand") {
                    game.isOnBattlefield("Tidehollow Sculler") shouldBe false
                    game.isInHand(2, "Hill Giant") shouldBe true
                    game.isInHand(1, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id) shouldHaveSize 0
                }
            }

            test("leaving before the enters trigger resolves exiles the card indefinitely") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Tidehollow Sculler")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withCardInHand(2, "Murder")
                    .withCardInHand(2, "Hill Giant")
                    .withLandsOnBattlefield(2, "Swamp", 3)
                    .withCardInLibrary(1, "Swamp")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Tidehollow Sculler")
                game.passPriority()
                game.passPriority()
                val scullerId = game.findPermanent("Tidehollow Sculler")!!

                game.passPriority()
                game.castSpell(2, "Murder", scullerId).error shouldBe null
                game.resolveStack()

                withClue("Sculler died before its enters trigger resolved") {
                    game.isOnBattlefield("Tidehollow Sculler") shouldBe false
                    game.isInGraveyard(1, "Tidehollow Sculler") shouldBe true
                }

                val giantId = game.findCardsInHand(2, "Hill Giant").first()
                game.selectCards(listOf(giantId))
                game.resolveStack()

                withClue("the leaves trigger already resolved, so the card stays exiled") {
                    game.state.stack shouldHaveSize 0
                    game.isInHand(2, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id).any { id ->
                        game.state.getEntity(id)?.get<CardComponent>()?.name == "Hill Giant"
                    } shouldBe true
                }
            }
        }
    }
}
