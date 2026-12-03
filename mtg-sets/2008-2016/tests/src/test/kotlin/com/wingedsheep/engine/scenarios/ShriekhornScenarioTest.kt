package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Shriekhorn (MBS #130) — {1} Artifact.
 *
 * "This artifact enters with three charge counters on it.
 *  {T}, Remove a charge counter from this artifact: Target player mills two cards."
 */
class ShriekhornScenarioTest : ScenarioTestBase() {

    init {
        context("Shriekhorn") {
            test("enters with three charge counters; spending one mills two cards") {
                val builder = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Shriekhorn")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(3) { builder.withCardInLibrary(2, "Forest") }
                val game = builder.build()

                game.castSpell(1, "Shriekhorn").error shouldBe null
                game.resolveStack()

                val horn = game.findPermanent("Shriekhorn")!!
                fun charge() = game.state.getEntity(horn)!!.get<CountersComponent>()
                    ?.getCount(CounterType.CHARGE) ?: 0
                withClue("it entered with three charge counters") { charge() shouldBe 3 }

                val ability = cardRegistry.getCard("Shriekhorn")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = horn,
                        abilityId = ability,
                        targets = listOf(entityIdToChosenTarget(game.state, game.player2Id))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                withClue("a charge counter was removed as the cost") { charge() shouldBe 2 }
                game.librarySize(2) shouldBe 1
                game.graveyardSize(2) shouldBe 2
            }

            test("with no charge counters it can't be activated") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Shriekhorn")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val horn = game.findPermanent("Shriekhorn")!!
                game.state = game.state.updateEntity(horn) { it.with(CountersComponent()) }
                val ability = cardRegistry.getCard("Shriekhorn")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = horn,
                        abilityId = ability,
                        targets = listOf(entityIdToChosenTarget(game.state, game.player2Id))
                    )
                )
                result.error shouldNotBe null
                game.librarySize(2) shouldBe 1
            }
        }
    }
}
