package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Veteran Swordsmith (M10) — 3/2; other Soldier creatures you control get +1/+0. */
class VeteranSwordsmithScenarioTest : ScenarioTestBase() {
    init {
        test("buffs your other Soldiers, not itself, non-Soldiers or the opponent's Soldiers") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Veteran Swordsmith")
                .withCardOnBattlefield(1, "Elite Vanguard")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Rhox Pikemaster")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState

            withClue("not itself") { projected.getPower(game.findPermanent("Veteran Swordsmith")!!) shouldBe 3 }
            withClue("your other Soldier: 2/1 -> 3/1") {
                val vanguard = game.findPermanent("Elite Vanguard")!!
                projected.getPower(vanguard) shouldBe 3
                projected.getToughness(vanguard) shouldBe 1
            }
            withClue("a non-Soldier") { projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2 }
            withClue("an opponent's Soldier") { projected.getPower(game.findPermanent("Rhox Pikemaster")!!) shouldBe 3 }
        }
    }
}
