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
import io.kotest.matchers.shouldNotBe

/**
 * Student of Warfare (ROE #47) — the leveler proof card for Level up (CR 702.87) and leveler
 * striations (CR 711.2): Level up {W} at sorcery speed, LEVEL 2-6 3/3 first strike, LEVEL 7+ 4/4
 * double strike, printed 1/1 below level 2 (CR 711.5).
 */
class StudentOfWarfareScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Student of Warfare")!!.script.activatedAbilities.single().id

        fun board(activePlayer: Int = 1) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Student of Warfare")
            .withLandsOnBattlefield(1, "Plains", 3)
            .withActivePlayer(activePlayer)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addCounters(id: EntityId, type: CounterType, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(type, n))
            }
        }

        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }
        fun TestGame.has(id: EntityId, k: Keyword) = state.projectedState.hasKeyword(id, k)

        test("level up puts a level counter on it; level 1 is still the printed 1/1") {
            val game = board()
            val student = game.findPermanent("Student of Warfare")!!

            val result = game.execute(ActivateAbility(game.player1Id, student, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.getEntity(student)!!.get<CountersComponent>()!!.getCount(CounterType.LEVEL) shouldBe 1
            game.pt(student) shouldBe (1 to 1)
            game.has(student, Keyword.FIRST_STRIKE) shouldBe false
        }

        test("two activations reach LEVEL 2-6: base 3/3 with first strike") {
            val game = board()
            val student = game.findPermanent("Student of Warfare")!!
            repeat(2) {
                game.execute(ActivateAbility(game.player1Id, student, levelUpId)).error shouldBe null
                game.resolveStack()
            }
            game.pt(student) shouldBe (3 to 3)
            game.has(student, Keyword.FIRST_STRIKE) shouldBe true
            game.has(student, Keyword.DOUBLE_STRIKE) shouldBe false
        }

        test("the upper bound of a range is inclusive and the next striation replaces it") {
            val game = board()
            val student = game.findPermanent("Student of Warfare")!!

            game.addCounters(student, CounterType.LEVEL, 6)
            game.pt(student) shouldBe (3 to 3)
            game.has(student, Keyword.FIRST_STRIKE) shouldBe true

            game.addCounters(student, CounterType.LEVEL, 1)
            withClue("LEVEL 7+: 4/4 double strike, and no longer the 2-6 first strike") {
                game.pt(student) shouldBe (4 to 4)
                game.has(student, Keyword.DOUBLE_STRIKE) shouldBe true
                game.has(student, Keyword.FIRST_STRIKE) shouldBe false
            }
        }

        test("+1/+1 counters apply on top of the striation's base power and toughness") {
            val game = board()
            val student = game.findPermanent("Student of Warfare")!!
            game.addCounters(student, CounterType.LEVEL, 7)
            game.addCounters(student, CounterType.PLUS_ONE_PLUS_ONE, 1)
            game.pt(student) shouldBe (5 to 5)
        }

        test("level up is sorcery speed: not on an opponent's turn") {
            val game = board(activePlayer = 2)
            val student = game.findPermanent("Student of Warfare")!!
            game.execute(ActivateAbility(game.player1Id, student, levelUpId)).error shouldNotBe null
        }
    }
}
