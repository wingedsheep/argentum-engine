package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Surge Node (NPH #160) — {1} Artifact.
 *
 *   This artifact enters with six charge counters on it.
 *   {1}, {T}, Remove a charge counter from this artifact: Put a charge counter on target artifact.
 */
class SurgeNodeScenarioTest : ScenarioTestBase() {
    init {
        context("Surge Node") {
            test("enters with six charge counters and moves one onto another artifact") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Surge Node")
                    .withCardOnBattlefield(1, "Darksteel Relic")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Surge Node").error shouldBe null
                game.resolveStack()
                val node = game.findPermanent("Surge Node")!!
                val relic = game.findPermanent("Darksteel Relic")!!
                fun charge(id: com.wingedsheep.sdk.model.EntityId) =
                    game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) ?: 0
                charge(node) shouldBe 6

                val abilityId = cardRegistry.getCard("Surge Node")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(game.player1Id, node, abilityId, targets = listOf(ChosenTarget.Permanent(relic)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                charge(node) shouldBe 5
                charge(relic) shouldBe 1
            }
        }
    }
}
