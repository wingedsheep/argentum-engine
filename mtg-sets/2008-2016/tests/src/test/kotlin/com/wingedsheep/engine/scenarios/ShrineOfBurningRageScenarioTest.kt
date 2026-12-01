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
 * Shrine of Burning Rage (NPH #153) — {2} Artifact.
 *
 *   At the beginning of your upkeep and whenever you cast a red spell, put a charge counter on this
 *   artifact.
 *   {3}, {T}, Sacrifice this artifact: It deals damage equal to the number of charge counters on it
 *   to any target.
 */
class ShrineOfBurningRageScenarioTest : ScenarioTestBase() {
    init {
        context("Shrine of Burning Rage") {
            test("casting a red spell charges it; sacrificing it deals damage equal to its charge counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Shrine of Burning Rage")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val shrine = game.findPermanent("Shrine of Burning Rage")!!

                val cast = game.castSpellTargetingPlayer(1, "Shock", 2)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 18
                withClue("one charge counter from the red spell") {
                    game.state.getEntity(shrine)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
                }

                val abilityId = cardRegistry.getCard("Shrine of Burning Rage")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(game.player1Id, shrine, abilityId, targets = listOf(ChosenTarget.Player(game.player2Id)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.isInGraveyard(1, "Shrine of Burning Rage") shouldBe true
                withClue("its last-known charge counter count is 1") { game.getLifeTotal(2) shouldBe 17 }
            }
        }
    }
}
