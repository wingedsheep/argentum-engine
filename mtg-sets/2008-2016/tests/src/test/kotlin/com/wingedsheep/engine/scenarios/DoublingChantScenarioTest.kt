package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.shouldBe

/**
 * Doubling Chant (M12 #170) — {5}{G} Sorcery.
 *
 *   For each creature you control, you may search your library for a creature card with the same
 *   name as that creature. Put those cards onto the battlefield, then shuffle.
 *
 * Proves each creature gets its own optional search, that a second same-named creature can't find
 * the card the first search already took (distinct finds), that a search only offers same-named
 * creature cards, and that declining every search puts nothing onto the battlefield.
 */
class DoublingChantScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Doubling Chant")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(1, "Hill Giant")
        .withLandsOnBattlefield(1, "Forest", 6)
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Doubling Chant") {

            test("each creature finds a distinct same-named creature card, all entering together") {
                val game = board()
                game.castSpell(1, "Doubling Chant").error shouldBe null
                game.resolveStack()

                val offered = mutableListOf<List<EntityId>>()
                val picked = mutableListOf<EntityId>()
                var prompts = 0
                while (game.hasPendingDecision()) {
                    when (val decision = game.getPendingDecision()) {
                        is YesNoDecision -> { prompts++; game.answerYesNo(true) }
                        is SelectCardsDecision -> {
                            offered += decision.options
                            val pick = decision.options.take(1)
                            picked += pick
                            game.selectCards(pick)
                        }
                        else -> error("unexpected decision $decision")
                    }
                }

                withClue("one optional search per creature you control") { prompts shouldBe 3 }
                withClue("only Grizzly Bears cards were ever offered, and the Hill Giant found nothing") {
                    offered.flatten().all { game.state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears" } shouldBe true
                    picked.size shouldBe 2
                }
                withClue("the second Bear's search no longer offered the card the first one found") {
                    val secondOffer = offered.drop(1).firstOrNull { it.isNotEmpty() }.orEmpty()
                    secondOffer shouldNotContainAnyOf listOf(picked.first())
                }
                withClue("two more Bears entered; one Bear stays in the library") {
                    game.findAllPermanents("Grizzly Bears").size shouldBe 4
                    game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
                    game.findAllPermanents("Hill Giant").size shouldBe 1
                }
            }

            test("declining every search puts nothing onto the battlefield") {
                val game = board()
                game.castSpell(1, "Doubling Chant").error shouldBe null
                game.resolveStack()

                while (game.hasPendingDecision()) {
                    withClue("only the per-creature may prompts appear") {
                        (game.getPendingDecision() is YesNoDecision) shouldBe true
                    }
                    game.answerYesNo(false)
                }

                game.findAllPermanents("Grizzly Bears").size shouldBe 2
                game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 3
                game.findCardsInLibrary(1, "Hill Giant").shouldBeEmpty()
                game.isInGraveyard(1, "Doubling Chant") shouldBe true
            }
        }
    }
}
