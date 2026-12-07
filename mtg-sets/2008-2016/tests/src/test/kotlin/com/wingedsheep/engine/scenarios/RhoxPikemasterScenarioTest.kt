package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Rhox Pikemaster (M10) — first strike; other Soldier creatures you control have first strike. */
class RhoxPikemasterScenarioTest : ScenarioTestBase() {
    init {
        test("grants first strike to your other Soldiers only") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Rhox Pikemaster")
                .withCardOnBattlefield(1, "Elite Vanguard")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Veteran Armorsmith")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState

            projected.hasKeyword(game.findPermanent("Rhox Pikemaster")!!, Keyword.FIRST_STRIKE) shouldBe true
            withClue("your other Soldier gains first strike") {
                projected.hasKeyword(game.findPermanent("Elite Vanguard")!!, Keyword.FIRST_STRIKE) shouldBe true
            }
            withClue("a non-Soldier doesn't") {
                projected.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FIRST_STRIKE) shouldBe false
            }
            withClue("an opponent's Soldier doesn't") {
                projected.hasKeyword(game.findPermanent("Veteran Armorsmith")!!, Keyword.FIRST_STRIKE) shouldBe false
            }
        }
    }
}
