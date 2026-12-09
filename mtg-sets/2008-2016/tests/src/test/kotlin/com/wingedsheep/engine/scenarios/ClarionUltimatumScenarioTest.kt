package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Clarion Ultimatum (ALA #163) — {G}{G}{W}{W}{W}{U}{U} Sorcery.
 *
 *   Choose five permanents you control. For each of those permanents, you may search your library
 *   for a card with the same name as that permanent. Put those cards onto the battlefield tapped,
 *   then shuffle.
 *
 * The spell is paid from a pre-filled mana pool so the board holds only the permanents the test
 * means to choose among. Proves that two chosen permanents sharing a name find two *different*
 * copies, that the found cards enter tapped, that a search can be declined, that an unchosen
 * permanent gets no search, and that with fewer than five permanents every one is chosen.
 */
class ClarionUltimatumScenarioTest : ScenarioTestBase() {

    private fun TestGame.fillPool() {
        state = state.updateEntity(player1Id) { it.with(ManaPoolComponent(white = 3, blue = 2, green = 2)) }
    }

    private fun TestGame.nameOf(id: EntityId): String? = state.getEntity(id)?.get<CardComponent>()?.name

    private fun TestGame.isTappedNow(id: EntityId): Boolean = state.getEntity(id)?.has<TappedComponent>() == true

    init {
        context("Clarion Ultimatum") {

            test("two same-named permanents find two different copies; found cards enter tapped; a search can be declined") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Clarion Ultimatum")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(1, "Plains")
                    .withCardOnBattlefield(1, "Island")
                    .withCardOnBattlefield(1, "Forest")
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.fillPool()
                val bearsBefore = game.findAllPermanents("Grizzly Bears").toSet()
                val plainsBefore = game.findAllPermanents("Plains").toSet()

                game.castSpell(1, "Clarion Ultimatum").error shouldBe null
                game.resolveStack()

                // First decision: choose five of the six permanents — leave the Forest out.
                val choose = game.getPendingDecision()
                withClue("five of six permanents must be chosen") {
                    (choose is SelectCardsDecision) shouldBe true
                }
                choose as SelectCardsDecision
                choose.minSelections shouldBe 5
                choose.maxSelections shouldBe 5
                val chosen = choose.options.filter { game.nameOf(it) != "Forest" }
                chosen.size shouldBe 5
                game.selectCards(chosen)

                val bearOffers = mutableListOf<List<EntityId>>()
                val bearPicks = mutableListOf<EntityId>()
                val offeredNames = mutableSetOf<String>()
                while (game.hasPendingDecision()) {
                    val decision = game.getPendingDecision() as? SelectCardsDecision
                        ?: error("unexpected decision ${game.getPendingDecision()}")
                    val names = decision.options.mapNotNull { game.nameOf(it) }.toSet()
                    offeredNames += names
                    when {
                        names == setOf("Grizzly Bears") -> {
                            bearOffers += decision.options
                            val pick = decision.options.first()
                            bearPicks += pick
                            game.selectCards(listOf(pick))
                        }
                        names == setOf("Plains") -> game.selectCards(decision.options.take(1))
                        // Decline the Island's search, and the Hill Giant's empty one.
                        else -> game.selectCards(emptyList())
                    }
                }

                withClue("the unchosen Forest got no search") { offeredNames.contains("Forest") shouldBe false }
                withClue("each search offered only cards named like its permanent") {
                    offeredNames shouldBe setOf("Grizzly Bears", "Plains", "Island")
                }
                withClue("the second Bear's search no longer offered the card the first one found") {
                    bearOffers.size shouldBe 2
                    bearOffers[1] shouldNotContain bearPicks[0]
                }

                val newBears = game.findAllPermanents("Grizzly Bears").toSet() - bearsBefore
                val newPlains = game.findAllPermanents("Plains").toSet() - plainsBefore
                withClue("two more Bears and one more Plains entered, all tapped") {
                    newBears.size shouldBe 2
                    newPlains.size shouldBe 1
                    (newBears + newPlains).all { game.isTappedNow(it) } shouldBe true
                }
                withClue("the declined Island search left the Island in the library") {
                    game.findAllPermanents("Island").size shouldBe 1
                    game.findCardsInLibrary(1, "Island").size shouldBe 1
                    game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
                    game.findCardsInLibrary(1, "Forest").size shouldBe 1
                }
                game.isInGraveyard(1, "Clarion Ultimatum") shouldBe true
            }

            test("with fewer than five permanents, every permanent is chosen") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Clarion Ultimatum")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Plains")
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.fillPool()

                game.castSpell(1, "Clarion Ultimatum").error shouldBe null
                game.resolveStack()

                val searchedFor = mutableListOf<String>()
                while (game.hasPendingDecision()) {
                    val decision = game.getPendingDecision() as? SelectCardsDecision
                        ?: error("unexpected decision ${game.getPendingDecision()}")
                    withClue("no choose-five prompt: both permanents are chosen automatically") {
                        decision.options.all { game.state.getBattlefield().contains(it) } shouldBe false
                    }
                    searchedFor += decision.options.mapNotNull { game.nameOf(it) }
                    game.selectCards(decision.options.take(1))
                }

                withClue("both permanents got their search") {
                    searchedFor.toSet() shouldBe setOf("Grizzly Bears", "Plains")
                }
                game.findAllPermanents("Grizzly Bears").size shouldBe 2
                game.findAllPermanents("Plains").size shouldBe 2
                game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 0
                game.findCardsInLibrary(1, "Plains").size shouldBe 0
            }
        }
    }
}
