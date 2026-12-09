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
 * Lingering Tormentor (EVE #36) — {3}{B} Creature — Spirit 2/2.
 *
 *   Fear
 *   Persist
 */
class LingeringTormentorScenarioTest : ScenarioTestBase() {

    init {
        test("a nonblack, nonartifact creature can't block it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Lingering Tormentor")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Lingering Tormentor" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Lingering Tormentor"))).error shouldNotBe null
        }

        test("a black blocker trades with it, and it persists back as a 1/1") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Lingering Tormentor")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Lingering Tormentor" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Walking Corpse" to listOf("Lingering Tormentor"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            game.isInGraveyard(2, "Walking Corpse") shouldBe true
            val returned = game.findPermanent("Lingering Tormentor")
            withClue("persist returns it with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 1
            }
        }
    }
}
