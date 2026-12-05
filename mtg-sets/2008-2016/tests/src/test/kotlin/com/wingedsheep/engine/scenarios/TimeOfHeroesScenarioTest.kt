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
 * Time of Heroes (ROE #49) — each creature you control with a level counter on it gets +2/+2.
 */
class TimeOfHeroesScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Student of Warfare")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Time of Heroes")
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

        test("a leveler with no level counters gets nothing") {
            val game = board()
            game.pt(game.student(game.player1Id)) shouldBe (1 to 1)
        }

        test("your creature gets +2/+2 once it has a level counter") {
            val game = board()
            val student = game.student(game.player1Id)

            val result = game.execute(ActivateAbility(game.player1Id, student, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            withClue("level 1 Student of Warfare is printed 1/1, +2/+2") { game.pt(student) shouldBe (3 to 3) }

            game.addLevels(student, 1)
            withClue("level 2 is a 3/3 striation, +2/+2 — the bonus doesn't scale with counters") {
                game.pt(student) shouldBe (5 to 5)
            }
        }

        test("an opponent's creature with a level counter doesn't get the bonus") {
            val game = board()
            val theirs = game.student(game.player2Id)
            game.addLevels(theirs, 1)
            game.pt(theirs) shouldBe (1 to 1)
        }
    }
}
