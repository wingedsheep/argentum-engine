package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dichotomancy (PLC #38) — {7}{U}{U} Sorcery, Suspend 3—{1}{U}{U}.
 *
 *   For each tapped nonland permanent target opponent controls, search that player's library for a
 *   card with the same name as that permanent. Put those cards onto the battlefield under your
 *   control, then that player shuffles.
 *
 * Proves one find per tapped nonland permanent (distinct cards for same-named permanents), that the
 * caster searches and gets control, that the opponent shuffles even when nothing is found, and the
 * ruling that an Aura found this way can't enchant a permanent entering with it.
 */
class DichotomancyScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Dichotomancy")
        .withLandsOnBattlefield(1, "Island", 9)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.names(ids: List<EntityId>) =
        ids.map { state.getEntity(it)?.get<CardComponent>()?.name }

    private fun TestGame.enteredUnderMyControl(name: String): List<EntityId> =
        findAllPermanents(name).filter { state.projectedState.getController(it) == player1Id }

    private fun List<ExecutionResult>.shuffledPlayers() =
        flatMap { it.events }.filterIsInstance<LibraryShuffledEvent>().map { it.playerId }

    /** Cast at the opponent, answer every search with [pick], and return all results in order. */
    private fun TestGame.castAndSearch(
        offers: MutableList<List<EntityId>> = mutableListOf(),
        pick: (List<EntityId>) -> List<EntityId>
    ): List<ExecutionResult> {
        castSpellTargetingPlayer(1, "Dichotomancy", 2).error shouldBe null
        val results = resolveStack().toMutableList()
        while (getPendingDecision() is SelectCardsDecision) {
            val decision = getPendingDecision() as SelectCardsDecision
            withClue("the caster searches, not the library's owner") { decision.playerId shouldBe player1Id }
            offers += decision.options
            val result = selectCards(pick(decision.options))
            result.error shouldBe null
            results += result
        }
        return results
    }

    init {
        context("Dichotomancy") {

            test("finds one card per tapped nonland permanent the opponent controls") {
                val game = board()
                    .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withCardOnBattlefield(2, "Forest", tapped = true)
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Hill Giant")
                    .withCardInLibrary(2, "Savannah Lions")
                    .withCardInLibrary(2, "Centaur Courser")
                    .withCardInLibrary(2, "Forest")
                    .build()

                val offers = mutableListOf<List<EntityId>>()
                val results = game.castAndSearch(offers) { it.take(1) }

                withClue("the second Bears' search no longer offers the card the first one took") {
                    offers.map { game.names(it) } shouldContainExactlyInAnyOrder listOf(
                        listOf("Grizzly Bears", "Grizzly Bears", "Grizzly Bears"),
                        listOf("Grizzly Bears", "Grizzly Bears"),
                        listOf("Hill Giant")
                    )
                }
                withClue("two Bears and a Giant entered under the caster's control, owned by the opponent") {
                    val entered = game.enteredUnderMyControl("Grizzly Bears") + game.enteredUnderMyControl("Hill Giant")
                    game.names(entered) shouldContainExactly listOf("Grizzly Bears", "Grizzly Bears", "Hill Giant")
                    entered.all { game.state.getEntity(it)?.get<OwnerComponent>()?.playerId == game.player2Id } shouldBe true
                }
                withClue("an untapped creature, a tapped land and the caster's own permanents found nothing") {
                    game.enteredUnderMyControl("Centaur Courser").shouldBeEmpty()
                    game.findAllPermanents("Forest").size shouldBe 1
                    game.findAllPermanents("Savannah Lions").size shouldBe 1
                }
                game.findCardsInLibrary(2, "Grizzly Bears").size shouldBe 1
                game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
                withClue("only the searched opponent shuffles, once") {
                    results.shuffledPlayers() shouldContainExactly listOf(game.player2Id)
                }
            }

            test("a search may fail to find, and the opponent still shuffles") {
                val game = board()
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Forest")
                    .build()

                val results = game.castAndSearch { emptyList() }

                game.enteredUnderMyControl("Grizzly Bears").shouldBeEmpty()
                game.findCardsInLibrary(2, "Grizzly Bears").size shouldBe 1
                results.shuffledPlayers() shouldContainExactly listOf(game.player2Id)
            }

            test("an Aura found this way can enchant only a permanent already on the battlefield") {
                val game = board()
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardAttachedTo(2, "Holy Strength", "Grizzly Bears")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Holy Strength")
                    .build()
                val oldBears = game.findPermanent("Grizzly Bears")!!
                val oldAura = game.findPermanent("Holy Strength")!!
                game.state = game.state.updateEntity(oldAura) { it.with(TappedComponent) }

                game.castAndSearch { it.take(1) }

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("the Bears entering alongside the Aura is not a legal host") {
                    decision.legalTargets[0].orEmpty() shouldContainExactly listOf(oldBears)
                }
                val results = listOf(game.selectTargets(listOf(oldBears)))

                game.enteredUnderMyControl("Holy Strength").size shouldBe 1
                game.enteredUnderMyControl("Grizzly Bears").size shouldBe 1
                withClue("the shuffle still follows the Aura's choice") {
                    results.shuffledPlayers() shouldContainExactly listOf(game.player2Id)
                }
            }

            test("an Aura with nothing it can enchant stays in the opponent's library") {
                // "Enchant creature you control": the caster's only creature enters with the Aura.
                val game = board()
                    .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                    .withCardAttachedTo(2, "With Great Power . . .", "Grizzly Bears")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .withCardInLibrary(2, "With Great Power . . .")
                    .build()
                val oldAura = game.findPermanent("With Great Power . . .")!!
                game.state = game.state.updateEntity(oldAura) { it.with(TappedComponent) }

                val results = game.castAndSearch { it.take(1) }

                game.hasPendingDecision() shouldBe false
                game.enteredUnderMyControl("Grizzly Bears").size shouldBe 1
                game.findAllPermanents("With Great Power . . .") shouldContainExactly listOf(oldAura)
                game.findCardsInLibrary(2, "With Great Power . . .").size shouldBe 1
                results.shuffledPlayers() shouldContainExactly listOf(game.player2Id)
            }
        }
    }
}
