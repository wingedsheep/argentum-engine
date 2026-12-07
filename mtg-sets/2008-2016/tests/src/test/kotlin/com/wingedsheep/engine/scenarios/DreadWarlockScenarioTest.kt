package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Dread Warlock (M10) — can't be blocked except by black creatures. */
class DreadWarlockScenarioTest : ScenarioTestBase() {
    init {
        test("a non-black creature can't block it, a black creature can") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Dread Warlock")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Vampire Bats")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Dread Warlock" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("green Grizzly Bears can't block the Warlock") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Dread Warlock"))).error shouldNotBe null
            }
            withClue("black Vampire Bats can block it") {
                game.declareBlockers(mapOf("Vampire Bats" to listOf("Dread Warlock"))).error shouldBe null
            }
        }
    }
}
