package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m12.cards.SundialOfTheInfinite
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Scenario tests for Sundial of the Infinite — the first *activated ability* lowered onto
 * [com.wingedsheep.sdk.dsl.Effects.EndTheTurn] (every earlier user is a spell). Pins that the
 * ability ends the turn while exiling the rest of the stack (CR 724.1b), and that "Activate only
 * during your turn" rejects an activation on the opponent's turn.
 */
class SundialOfTheInfiniteScenarioTest : ScenarioTestBase() {

    private val abilityId = SundialOfTheInfinite.script.activatedAbilities.first().id

    init {
        context("Sundial of the Infinite") {

            test("ends the turn, exiling a spell still on the stack") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Sundial of the Infinite")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withCardInHand(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = game.findPermanent("Sundial of the Infinite")!!,
                        abilityId = abilityId,
                    )
                ).error shouldBe null

                var guard = 0
                while (guard++ < 6 && game.state.stack.isNotEmpty()) game.passPriority()

                withClue("Grizzly Bears was exiled with the stack and never resolved") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe false
                    game.isInExile(1, "Grizzly Bears") shouldBe true
                }
                withClue("the turn ended into the opponent's turn") {
                    game.state.activePlayerId shouldBe game.player2Id
                }
            }

            test("cannot be activated during an opponent's turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Sundial of the Infinite")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withActivePlayer(2)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = game.findPermanent("Sundial of the Infinite")!!,
                        abilityId = abilityId,
                    )
                ).error shouldNotBe null
                game.state.activePlayerId shouldBe game.player2Id
            }
        }
    }
}
