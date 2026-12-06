package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Coralhelm Commander (ROE #57) — Level up {1}; printed 2/2, LEVEL 2-3 3/3 flying, LEVEL 4+ 4/4
 * flying and other Merfolk creatures you control get +1/+1. The lord only exists in the top band,
 * and only reaches your *other* Merfolk.
 */
class CoralhelmCommanderScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Coralhelm Commander")
            .withCardOnBattlefield(1, "Coral Merfolk")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Coral Merfolk")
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
        fun TestGame.merfolk(playerId: EntityId) =
            findPermanents("Coral Merfolk").single { state.projectedState.getController(it) == playerId }

        test("levels 2-3: 3/3 flying, no lord yet") {
            val game = board()
            val commander = game.findPermanent("Coralhelm Commander")!!
            game.state.projectedState.hasKeyword(commander, Keyword.FLYING) shouldBe false

            game.addLevels(commander, 2)
            game.pt(commander) shouldBe (3 to 3)
            game.state.projectedState.hasKeyword(commander, Keyword.FLYING) shouldBe true
            game.pt(game.merfolk(game.player1Id)) shouldBe (2 to 1)
        }

        test("level 4+: 4/4 flying, other Merfolk you control get +1/+1 — not non-Merfolk or the opponent's") {
            val game = board()
            val commander = game.findPermanent("Coralhelm Commander")!!

            game.addLevels(commander, 4)
            game.pt(commander) shouldBe (4 to 4)
            game.state.projectedState.hasKeyword(commander, Keyword.FLYING) shouldBe true
            game.pt(game.merfolk(game.player1Id)) shouldBe (3 to 2)
            game.pt(game.merfolk(game.player2Id)) shouldBe (2 to 1)
            game.pt(game.findPermanent("Grizzly Bears")!!) shouldBe (2 to 2)
        }
    }
}
