package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Apocalypse Hydra (CON #98) — {X}{R}{G} Creature — Hydra 0/0.
 *
 *   This creature enters with X +1/+1 counters on it. If X is 5 or more, it enters with an
 *   additional X +1/+1 counters on it.
 *   {1}{R}, Remove a +1/+1 counter from this creature: It deals 1 damage to any target.
 *
 * The threshold is the interesting part: X = 4 gives four counters, X = 5 gives ten (ruling).
 */
class ApocalypseHydraScenarioTest : ScenarioTestBase() {

    init {
        fun counters(game: TestGame, id: EntityId): Int =
            game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        context("Apocalypse Hydra") {

            test("X = 4 enters with exactly four +1/+1 counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Apocalypse Hydra")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castXSpell(1, "Apocalypse Hydra", 4).error shouldBe null
                game.resolveStack()

                val hydra = game.findPermanent("Apocalypse Hydra")!!
                withClue("below the threshold the bonus doesn't apply") { counters(game, hydra) shouldBe 4 }
            }

            test("X = 5 enters with ten counters, and each activation removes one to deal 1 damage") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Apocalypse Hydra")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withLandsOnBattlefield(1, "Forest", 4)
                    .withLifeTotal(2, 20)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castXSpell(1, "Apocalypse Hydra", 5).error shouldBe null
                game.resolveStack()

                val hydra = game.findPermanent("Apocalypse Hydra")!!
                withClue("X = 5 doubles: five plus an additional five") { counters(game, hydra) shouldBe 10 }

                val ability = cardRegistry.getCard("Apocalypse Hydra")!!.script.activatedAbilities[0]
                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = hydra,
                        abilityId = ability.id,
                        targets = listOf(entityIdToChosenTarget(game.state, game.player2Id))
                    )
                )
                withClue("activation pays {1}{R} and a counter: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                withClue("the opponent took 1 damage") { game.getLifeTotal(2) shouldBe 19 }
                withClue("one +1/+1 counter paid as cost") { counters(game, hydra) shouldBe 9 }
            }
        }
    }
}
