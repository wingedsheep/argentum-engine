package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tor.cards.AmbassadorLaquatus
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Ambassador Laquatus (Torment #23).
 *
 * Oracle: "{3}: Target player mills three cards."
 */
class AmbassadorLaquatusScenarioTest : ScenarioTestBase() {

    private val abilityId = AmbassadorLaquatus.activatedAbilities.first().id

    init {
        context("Ambassador Laquatus — {3}: target player mills three cards") {

            fun setup(): TestGame = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Ambassador Laquatus")
                .withLandsOnBattlefield(1, "Island", 6)
                .apply {
                    repeat(5) {
                        withCardInLibrary(1, "Forest")
                        withCardInLibrary(2, "Forest")
                    }
                }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("the targeted opponent mills three cards") {
                val game = setup()

                game.activate(game.player2Id).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()

                withClue("three cards moved from the opponent's library to their graveyard") {
                    game.librarySize(2) shouldBe 2
                    game.graveyardSize(2) shouldBe 3
                }
                withClue("the activator's own library is untouched") {
                    game.librarySize(1) shouldBe 5
                }
            }

            test("it can target its controller and be activated repeatedly") {
                val game = setup()

                game.activate(game.player1Id).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()
                game.activate(game.player1Id).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()

                withClue("two activations mill six — the library only had five") {
                    game.librarySize(1) shouldBe 0
                    game.graveyardSize(1) shouldBe 5
                }
                game.librarySize(2) shouldBe 5
            }
        }
    }

    private fun TestGame.activate(player: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Ambassador Laquatus")!!,
            abilityId = abilityId,
            targets = listOf(ChosenTarget.Player(player))
        )
    )

    private fun TestGame.autoPayIfAsked() {
        while (getPendingDecision() is SelectManaSourcesDecision) {
            submitManaSourcesAutoPay()
        }
    }
}
