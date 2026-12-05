package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Kabira Vindicator (ROE #28) — Level up {2}{W}; printed 2/4, LEVEL 2-4 3/6 and other creatures
 * you control get +1/+1, LEVEL 5+ 4/8 and other creatures you control get +2/+2.
 */
class KabiraVindicatorScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Kabira Vindicator")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Kabira Vindicator")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Plains", 3)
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
        fun TestGame.bears(playerId: EntityId) =
            findPermanents("Grizzly Bears").single { state.projectedState.getController(it) == playerId }

        test("level 0 and level 1: printed 2/4, no anthem") {
            val game = board()
            val vindicator = game.findPermanent("Kabira Vindicator")!!
            val myBears = game.bears(game.player1Id)
            game.pt(vindicator) shouldBe (2 to 4)
            game.pt(myBears) shouldBe (2 to 2)

            val result = game.execute(ActivateAbility(game.player1Id, vindicator, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(vindicator) shouldBe (2 to 4)
            game.pt(myBears) shouldBe (2 to 2)
        }

        test("levels 2-4: 3/6, other creatures you control get +1/+1, not the opponent's or its own") {
            val game = board()
            val vindicator = game.findPermanent("Kabira Vindicator")!!
            val myBears = game.bears(game.player1Id)
            val theirBears = game.bears(game.player2Id)

            game.addLevels(vindicator, 2)
            game.pt(vindicator) shouldBe (3 to 6)
            game.pt(myBears) shouldBe (3 to 3)
            game.pt(theirBears) shouldBe (2 to 2)

            game.addLevels(vindicator, 2)
            game.pt(vindicator) shouldBe (3 to 6)
            game.pt(myBears) shouldBe (3 to 3)
        }

        test("level 5+: 4/8, other creatures you control get +2/+2 (not stacked with +1/+1)") {
            val game = board()
            val vindicator = game.findPermanent("Kabira Vindicator")!!
            val myBears = game.bears(game.player1Id)
            val theirBears = game.bears(game.player2Id)

            game.addLevels(vindicator, 5)
            game.pt(vindicator) shouldBe (4 to 8)
            game.pt(myBears) shouldBe (4 to 4)
            game.pt(theirBears) shouldBe (2 to 2)
        }
    }
}
