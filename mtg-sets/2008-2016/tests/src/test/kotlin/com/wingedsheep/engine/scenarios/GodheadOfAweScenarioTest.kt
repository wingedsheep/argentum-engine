package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Godhead of Awe (SHM) — "Other creatures have base power and toughness 1/1."
 * A layer 7b set over every other creature (either controller); layer 7c pumps still apply on top.
 */
class GodheadOfAweScenarioTest : ScenarioTestBase() {
    init {
        test("other creatures on both sides become base 1/1; the Godhead stays 4/4") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Godhead of Awe")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val godhead = game.findPermanent("Godhead of Awe")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val wurm = game.findPermanent("Craw Wurm")!!
            val projected = game.state.projectedState

            projected.getPower(godhead) shouldBe 4
            projected.getToughness(godhead) shouldBe 4
            projected.getPower(bears) shouldBe 1
            projected.getToughness(bears) shouldBe 1
            projected.getPower(wurm) shouldBe 1
            projected.getToughness(wurm) shouldBe 1
        }

        test("modifiers apply on top of the 1/1 base") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Godhead of Awe")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpell(1, "Giant Growth", wurm).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(wurm) shouldBe 4
            game.state.projectedState.getToughness(wurm) shouldBe 4
        }

        test("two Godheads make each other 1/1") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Godhead of Awe")
                .withCardOnBattlefield(2, "Godhead of Awe")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val godheads = game.findPermanents("Godhead of Awe")

            godheads.size shouldBe 2
            godheads.forEach {
                game.state.projectedState.getPower(it) shouldBe 1
                game.state.projectedState.getToughness(it) shouldBe 1
            }
        }
    }
}
