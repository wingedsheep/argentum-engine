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
 * Champion's Drake (ROE #56) — 1/1 flier that gets +3/+3 as long as you control a creature with
 * three or more level counters on it.
 */
class ChampionsDrakeScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Student of Warfare")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Champion's Drake")
            .withCardOnBattlefield(1, "Student of Warfare")
            .withCardOnBattlefield(2, "Student of Warfare")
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
        fun TestGame.student(playerId: EntityId) =
            findPermanents("Student of Warfare").single { state.projectedState.getController(it) == playerId }

        test("printed 1/1 flier with no leveler at three or more") {
            val game = board()
            val drake = game.findPermanent("Champion's Drake")!!
            game.pt(drake) shouldBe (1 to 1)
            game.state.projectedState.hasKeyword(drake, Keyword.FLYING) shouldBe true
        }

        test("two level counters isn't enough; the third level-up turns the bonus on") {
            val game = board()
            val drake = game.findPermanent("Champion's Drake")!!
            val student = game.student(game.player1Id)

            game.addLevels(student, 2)
            game.pt(drake) shouldBe (1 to 1)

            val result = game.execute(ActivateAbility(game.player1Id, student, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.getEntity(student)!!.get<CountersComponent>()!!.getCount(CounterType.LEVEL) shouldBe 3
            game.pt(drake) shouldBe (4 to 4)
        }

        test("an opponent's creature with three or more level counters doesn't count") {
            val game = board()
            val drake = game.findPermanent("Champion's Drake")!!
            game.addLevels(game.student(game.player2Id), 5)
            game.pt(drake) shouldBe (1 to 1)
        }
    }
}
