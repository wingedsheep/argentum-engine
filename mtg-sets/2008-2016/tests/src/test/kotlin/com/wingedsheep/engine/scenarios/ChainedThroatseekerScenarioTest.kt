package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Chained Throatseeker (NPH #30): "Infect. This creature can't attack unless defending player is
 * poisoned."
 *
 * The restriction reads the *defending player's* poison counters at declaration — the attacker's
 * own poison counters don't unlock it.
 */
class ChainedThroatseekerScenarioTest : ScenarioTestBase() {

    private fun poison(game: TestGame, playerId: EntityId) {
        game.state = game.state.updateEntity(playerId) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.POISON, 1))
        }
    }

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Chained Throatseeker", summoningSickness = false)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Chained Throatseeker — the attack restriction") {

            test("can't attack a defending player with no poison counters") {
                val game = board()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Chained Throatseeker" to 2)).error shouldNotBe null
            }

            test("the attacking player's own poison counters don't count") {
                val game = board()
                poison(game, game.player1Id)
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Chained Throatseeker" to 2)).error shouldNotBe null
            }

            test("can attack a poisoned defending player, dealing infect damage as poison") {
                val game = board()
                poison(game, game.player2Id)
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Chained Throatseeker" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                game.getLifeTotal(2) shouldBe 20
                game.state.getEntity(game.player2Id)?.get<CountersComponent>()
                    ?.getCount(CounterType.POISON) shouldBe 6
            }
        }
    }
}
