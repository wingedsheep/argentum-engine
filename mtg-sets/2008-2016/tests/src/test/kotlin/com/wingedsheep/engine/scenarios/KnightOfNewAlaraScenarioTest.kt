package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Knight of New Alara (ARB #70) — "Each other multicolored creature you control gets +1/+1 for
 * each of its colors."
 */
class KnightOfNewAlaraScenarioTest : ScenarioTestBase() {

    init {
        context("Knight of New Alara") {

            test("each other multicolored creature you control gets +1/+1 per its own color count") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Knight of New Alara")
                    .withCardOnBattlefield(1, "Qasali Pridemage")  // GW 2/2
                    .withCardOnBattlefield(1, "Woolly Thoctar")    // RGW 5/4
                    .withCardOnBattlefield(1, "Grizzly Bears")     // G 2/2
                    .withCardOnBattlefield(2, "Rhox War Monk")     // GWU 3/4, opponent's
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val projected = game.state.projectedState
                val knight = game.findPermanent("Knight of New Alara")!!
                val pridemage = game.findPermanent("Qasali Pridemage")!!
                val thoctar = game.findPermanent("Woolly Thoctar")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val monk = game.findPermanent("Rhox War Monk")!!

                withClue("two colors → +2/+2") {
                    projected.getPower(pridemage) shouldBe 4
                    projected.getToughness(pridemage) shouldBe 4
                }
                withClue("three colors → +3/+3") {
                    projected.getPower(thoctar) shouldBe 8
                    projected.getToughness(thoctar) shouldBe 7
                }
                withClue("a monocolored creature gets nothing") {
                    projected.getPower(bears) shouldBe 2
                }
                withClue("the Knight doesn't pump itself (\"other\")") {
                    projected.getPower(knight) shouldBe 2
                    projected.getToughness(knight) shouldBe 2
                }
                withClue("an opponent's multicolored creature gets nothing") {
                    projected.getPower(monk) shouldBe 3
                    projected.getToughness(monk) shouldBe 4
                }
            }

            test("two Knights pump each other") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Knight of New Alara")
                    .withCardOnBattlefield(1, "Knight of New Alara")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val projected = game.state.projectedState
                game.findPermanents("Knight of New Alara").forEach { knight ->
                    projected.getPower(knight) shouldBe 4
                    projected.getToughness(knight) shouldBe 4
                }
            }

            test("reads projected colors: Mycosynth Lattice makes creatures colorless, so no bonus") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Knight of New Alara")
                    .withCardOnBattlefield(1, "Woolly Thoctar")
                    .withCardOnBattlefield(1, "Mycosynth Lattice")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val thoctar = game.findPermanent("Woolly Thoctar")!!
                game.state.projectedState.getPower(thoctar) shouldBe 5
                game.state.projectedState.getToughness(thoctar) shouldBe 4
            }
        }
    }
}
