package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hada Spy Patrol (ROE #71) — Level up {2}{U}; printed 1/1, LEVEL 1-2 2/2 can't be blocked,
 * LEVEL 3+ 3/3 shroud and can't be blocked.
 */
class HadaSpyPatrolScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Hada Spy Patrol")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Hada Spy Patrol")
            .withLandsOnBattlefield(1, "Island", 3)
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
        fun TestGame.unblockable(id: EntityId) = state.projectedState.hasKeyword(id, AbilityFlag.CANT_BE_BLOCKED)
        fun TestGame.shroud(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.SHROUD)

        test("printed 1/1 and blockable; one level up for {2}{U} makes it an unblockable 2/2 without shroud") {
            val game = board()
            val spy = game.findPermanent("Hada Spy Patrol")!!
            game.pt(spy) shouldBe (1 to 1)
            game.unblockable(spy) shouldBe false

            val result = game.execute(ActivateAbility(game.player1Id, spy, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(spy) shouldBe (2 to 2)
            game.unblockable(spy) shouldBe true
            game.shroud(spy) shouldBe false
        }

        test("level 2 is still 2/2; level 3 becomes 3/3 with shroud and still can't be blocked") {
            val game = board()
            val spy = game.findPermanent("Hada Spy Patrol")!!

            game.addLevels(spy, 2)
            game.pt(spy) shouldBe (2 to 2)
            game.shroud(spy) shouldBe false

            game.addLevels(spy, 1)
            game.pt(spy) shouldBe (3 to 3)
            game.shroud(spy) shouldBe true
            game.unblockable(spy) shouldBe true
        }
    }
}
