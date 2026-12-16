package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Virulent Sliver.
 *
 * Oracle: "All Sliver creatures have poisonous 1. (Whenever a Sliver deals combat damage to a
 * player, that player gets a poison counter. A player with ten or more poison counters loses the
 * game.)"
 *
 * Covers what reading the script can't confirm: a combat-damage trigger granted by a lord fires on
 * the Sliver that carries it and poisons the damaged player, each Virulent Sliver grants its own
 * instance (poisonous stacks — "each triggers separately"), and blocked Slivers and non-Slivers
 * poison nobody.
 */
class VirulentSliverScenarioTest : ScenarioTestBase() {

    private fun poison(game: TestGame, playerId: EntityId): Int =
        game.state.getEntity(playerId)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    init {
        context("Virulent Sliver — all Sliver creatures have poisonous 1") {

            test("two Virulent Slivers make an unblocked Sliver give two poison counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Virulent Sliver")
                    .withCardOnBattlefield(1, "Virulent Sliver")
                    .withCardOnBattlefield(1, "Clot Sliver", summoningSickness = false)
                    .withActivePlayer(1)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Clot Sliver" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(emptyMap()).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.resolveStack()

                withClue("one poisonous instance per Virulent Sliver, each triggering separately") {
                    poison(game, game.player2Id) shouldBe 2
                }
                withClue("the attacking player is not poisoned") {
                    poison(game, game.player1Id) shouldBe 0
                }
            }

            test("a blocked Sliver and an unblocked non-Sliver poison nobody") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Virulent Sliver", summoningSickness = false)
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                    .withActivePlayer(1)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Virulent Sliver" to 2, "Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Virulent Sliver"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.resolveStack()

                withClue("Grizzly Bears is not a Sliver, and the blocked Sliver hit no player") {
                    poison(game, game.player2Id) shouldBe 0
                }
                withClue("the unblocked Bears still dealt their damage") {
                    game.getLifeTotal(2) shouldBe 18
                }
            }
        }
    }
}
