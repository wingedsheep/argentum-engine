package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Shrine of Loyal Legions (NPH #155) — {2} Artifact.
 *
 *   {3}, {T}, Sacrifice this artifact: Create a 1/1 colorless Phyrexian Myr artifact creature token
 *   for each charge counter on this artifact.
 *
 * The Shrine is sacrificed as a cost, so the token count must come from its last-known charge counters.
 */
class ShrineOfLoyalLegionsScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificed Shrine creates a Myr for each of its last-known charge counters") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Shrine of Loyal Legions")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val shrine = game.findPermanent("Shrine of Loyal Legions")!!
            game.state = game.state.updateEntity(shrine) { c ->
                c.with(CountersComponent().withAdded(CounterType.CHARGE, 3))
            }

            val abilityId = cardRegistry.getCard("Shrine of Loyal Legions")!!.activatedAbilities.single().id
            val result = game.execute(ActivateAbility(game.player1Id, shrine, abilityId))
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.isInGraveyard(1, "Shrine of Loyal Legions") shouldBe true
            game.resolveStack()

            withClue("three last-known charge counters make three Phyrexian Myr tokens for Player1") {
                val myr = game.findPermanents("Phyrexian Myr Token")
                myr.size shouldBe 3
                myr.all { game.state.projectedState.getController(it) == game.player1Id } shouldBe true
            }
        }
    }
}
