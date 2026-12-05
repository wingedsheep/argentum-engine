package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Halimar Wavewatch (ROE #72) — Level up {2}; printed 0/3, LEVEL 1-4 0/6, LEVEL 5+ 6/6 islandwalk.
 */
class HalimarWavewatchScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Halimar Wavewatch")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Halimar Wavewatch")
            .withLandsOnBattlefield(1, "Island", 2)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addLevels(id: EntityId, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }
        fun TestGame.islandwalk(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.ISLANDWALK)

        test("printed 0/3; one level up for {2} makes it a 0/6") {
            val game = board()
            val wavewatch = game.findPermanent("Halimar Wavewatch")!!
            game.pt(wavewatch) shouldBe (0 to 3)

            val result = game.execute(ActivateAbility(game.player1Id, wavewatch, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(wavewatch) shouldBe (0 to 6)
            game.islandwalk(wavewatch) shouldBe false
        }

        test("level 4 is still 0/6; level 5 becomes 6/6 with islandwalk") {
            val game = board()
            val wavewatch = game.findPermanent("Halimar Wavewatch")!!

            game.addLevels(wavewatch, 4)
            game.pt(wavewatch) shouldBe (0 to 6)
            game.islandwalk(wavewatch) shouldBe false

            game.addLevels(wavewatch, 1)
            game.pt(wavewatch) shouldBe (6 to 6)
            game.islandwalk(wavewatch) shouldBe true
        }
    }
}
