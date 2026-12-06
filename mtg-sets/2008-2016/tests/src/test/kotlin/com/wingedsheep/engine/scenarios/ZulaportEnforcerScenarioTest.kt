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
import io.kotest.matchers.shouldNotBe

/**
 * Zulaport Enforcer (ROE #133) — Level up {4}; printed 1/1, LEVEL 1-2 3/3,
 * LEVEL 3+ 5/5 and can't be blocked except by black creatures.
 */
class ZulaportEnforcerScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Zulaport Enforcer")!!.script.activatedAbilities.single().id

        fun board(blocker: String) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Zulaport Enforcer")
            .withCardOnBattlefield(2, blocker)
            .withLandsOnBattlefield(1, "Swamp", 4)
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(2, "Forest")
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

        fun TestGame.attackAndTryBlock(blocker: String) =
            run {
                passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                declareAttackers(mapOf("Zulaport Enforcer" to 2)).error shouldBe null
                passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                declareBlockers(mapOf(blocker to listOf("Zulaport Enforcer")))
            }

        test("one level up for {4} makes the printed 1/1 a 3/3; levels 2 and 3 step to 3/3 then 5/5") {
            val game = board("Grizzly Bears")
            val enforcer = game.findPermanent("Zulaport Enforcer")!!
            game.pt(enforcer) shouldBe (1 to 1)

            val result = game.execute(ActivateAbility(game.player1Id, enforcer, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()
            game.pt(enforcer) shouldBe (3 to 3)

            game.addLevels(enforcer, 1)
            game.pt(enforcer) shouldBe (3 to 3)

            game.addLevels(enforcer, 1)
            game.pt(enforcer) shouldBe (5 to 5)
        }

        test("at level 2 a nonblack creature can still block it") {
            val game = board("Grizzly Bears")
            game.addLevels(game.findPermanent("Zulaport Enforcer")!!, 2)
            game.attackAndTryBlock("Grizzly Bears").error shouldBe null
        }

        test("at level 3 a nonblack creature can't block it") {
            val game = board("Grizzly Bears")
            game.addLevels(game.findPermanent("Zulaport Enforcer")!!, 3)
            game.attackAndTryBlock("Grizzly Bears").error shouldNotBe null
        }

        test("at level 3 a black creature can block it") {
            val game = board("Walking Corpse")
            game.addLevels(game.findPermanent("Zulaport Enforcer")!!, 3)
            game.attackAndTryBlock("Walking Corpse").error shouldBe null
        }
    }
}
