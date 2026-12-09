package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Rendclaw Trow (EVE #127) — {2}{B/G} Creature — Troll 2/2.
 *
 *   Wither
 *   Persist
 *
 * Blocked by a 3/3, it deals its damage as two -1/-1 counters, dies to the 3 damage back, and
 * persists back as a 1/1.
 */
class RendclawTrowScenarioTest : ScenarioTestBase() {

    init {
        test("withers its blocker and persists back with a -1/-1 counter") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Rendclaw Trow")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val courser = game.findPermanent("Centaur Courser")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Rendclaw Trow" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Centaur Courser" to listOf("Rendclaw Trow"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            withClue("wither: the Courser has two -1/-1 counters and is a 1/1") {
                game.state.getEntity(courser)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
                game.state.projectedState.getPower(courser) shouldBe 1
            }
            val returned = game.findPermanent("Rendclaw Trow")
            withClue("persist returns the Trow with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 1
            }
        }
    }
}
