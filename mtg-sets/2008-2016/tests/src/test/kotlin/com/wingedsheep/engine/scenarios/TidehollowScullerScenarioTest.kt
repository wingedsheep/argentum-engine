package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Tidehollow Sculler (ALA #202) — {W}{B} Artifact Creature — Zombie, 2/2.
 *
 * "When this creature enters, target opponent reveals their hand and you choose a nonland card from it.
 *  Exile that card.
 *  When this creature leaves the battlefield, return the exiled card to its owner's hand."
 *
 * Two linked triggers rather than an "until" duration: killing the Sculler in response to its enter
 * trigger makes the leaves trigger resolve first with nothing to return, so the card is then exiled
 * indefinitely (2021-03-19 ruling).
 */
class TidehollowScullerScenarioTest : ScenarioTestBase() {

    init {
        context("Tidehollow Sculler") {

            test("exiles a chosen nonland card; it returns to its owner's hand when the Sculler dies") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardInHand(1, "Tidehollow Sculler")
                    .withCardInHand(1, "Murder")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withCardInHand(2, "Hill Giant")
                    .withCardInHand(2, "Forest")
                    .withCardInLibrary(1, "Swamp")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Tidehollow Sculler").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id))
                game.resolveStack()

                val giantId = game.findCardsInHand(2, "Hill Giant").first()
                game.selectCards(listOf(giantId))

                withClue("the chosen nonland card is exiled; the land stays in hand") {
                    game.isInHand(2, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id).map { id ->
                        game.state.getEntity(id)?.get<CardComponent>()?.name
                    } shouldBe listOf("Hill Giant")
                    game.isInHand(2, "Forest") shouldBe true
                }

                val scullerId = game.findPermanent("Tidehollow Sculler")
                scullerId shouldNotBe null
                game.castSpell(1, "Murder", scullerId!!).error shouldBe null
                game.resolveStack()

                withClue("the Sculler died and the card went back to its owner's hand") {
                    game.isInGraveyard(1, "Tidehollow Sculler") shouldBe true
                    game.isInHand(2, "Hill Giant") shouldBe true
                    game.isInHand(1, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id) shouldHaveSize 0
                }
            }

            test("killed with its enter trigger on the stack, the chosen card is exiled indefinitely") {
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

                game.castSpell(1, "Tidehollow Sculler").error shouldBe null
                game.passPriority()
                game.passPriority() // the Sculler resolves; its enter trigger goes on the stack
                val scullerId = game.findPermanent("Tidehollow Sculler")!!

                // The opponent kills the Sculler while its enter trigger is still on the stack.
                game.passPriority()
                game.castSpell(2, "Murder", scullerId).error shouldBe null
                game.resolveStack()

                withClue("the Sculler died before its enter trigger resolved") {
                    game.isOnBattlefield("Tidehollow Sculler") shouldBe false
                    game.isInGraveyard(1, "Tidehollow Sculler") shouldBe true
                }

                // The leaves trigger resolved first and did nothing; the enter trigger still lets us choose.
                val giantId = game.findCardsInHand(2, "Hill Giant").first()
                game.selectCards(listOf(giantId))
                game.resolveStack()

                withClue("the card is exiled and never comes back") {
                    game.isInHand(2, "Hill Giant") shouldBe false
                    game.state.getExile(game.player2Id).map { id ->
                        game.state.getEntity(id)?.get<CardComponent>()?.name
                    } shouldBe listOf("Hill Giant")
                }
            }
        }
    }
}
