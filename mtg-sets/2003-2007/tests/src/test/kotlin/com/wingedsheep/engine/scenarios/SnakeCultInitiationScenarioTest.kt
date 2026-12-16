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
 * Scenario tests for Snake Cult Initiation.
 *
 * Oracle: "Enchant creature / Enchanted creature has poisonous 3. (Whenever it deals combat damage
 * to a player, that player gets three poison counters. …)"
 *
 * Covers what reading the script can't confirm: the Aura grants the combat-damage trigger to the
 * enchanted creature, it gives three counters to the player that creature damaged — not the Aura's
 * controller, even when the Aura sits on an opponent's creature — and a blocked creature poisons
 * nobody.
 */
class SnakeCultInitiationScenarioTest : ScenarioTestBase() {

    private fun poison(game: TestGame, playerId: EntityId): Int =
        game.state.getEntity(playerId)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    init {
        context("Snake Cult Initiation — enchanted creature has poisonous 3") {

            test("the enchanted creature's unblocked hit gives the defending player three poison counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardAttachedTo(1, "Snake Cult Initiation", "Grizzly Bears")
                    .withActivePlayer(1)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(emptyMap()).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.resolveStack()

                withClue("poisonous 3: three counters, regardless of the two damage dealt") {
                    poison(game, game.player2Id) shouldBe 3
                }
                withClue("the attacking player is not poisoned") {
                    poison(game, game.player1Id) shouldBe 0
                }
            }

            test("on an opponent's creature it poisons the player that creature damages") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .withCardAttachedTo(1, "Snake Cult Initiation", "Grizzly Bears")
                    .withActivePlayer(2)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(emptyMap()).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.resolveStack()

                withClue("the Aura's own controller took the hit, so they get the counters") {
                    poison(game, game.player1Id) shouldBe 3
                }
                poison(game, game.player2Id) shouldBe 0
            }

            test("a blocked enchanted creature poisons nobody") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                    .withCardAttachedTo(1, "Snake Cult Initiation", "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                    .withActivePlayer(1)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.resolveStack()

                withClue("damage went to the blocker, so no player was dealt damage") {
                    poison(game, game.player2Id) shouldBe 0
                }
            }
        }
    }
}
