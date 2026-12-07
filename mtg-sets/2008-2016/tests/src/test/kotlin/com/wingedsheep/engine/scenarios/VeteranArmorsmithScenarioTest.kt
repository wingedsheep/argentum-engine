package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Veteran Armorsmith (M10) — 2/3; other Soldier creatures you control get +0/+1. */
class VeteranArmorsmithScenarioTest : ScenarioTestBase() {
    init {
        test("buffs your other Soldiers, not itself, non-Soldiers or the opponent's Soldiers") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Veteran Armorsmith")
                .withCardOnBattlefield(1, "Elite Vanguard")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Rhox Pikemaster")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState

            withClue("not itself") { projected.getToughness(game.findPermanent("Veteran Armorsmith")!!) shouldBe 3 }
            withClue("your other Soldier: 2/1 -> 2/2") {
                val vanguard = game.findPermanent("Elite Vanguard")!!
                projected.getPower(vanguard) shouldBe 2
                projected.getToughness(vanguard) shouldBe 2
            }
            withClue("a non-Soldier") { projected.getToughness(game.findPermanent("Grizzly Bears")!!) shouldBe 2 }
            withClue("an opponent's Soldier") { projected.getToughness(game.findPermanent("Rhox Pikemaster")!!) shouldBe 3 }
        }
    }
}
