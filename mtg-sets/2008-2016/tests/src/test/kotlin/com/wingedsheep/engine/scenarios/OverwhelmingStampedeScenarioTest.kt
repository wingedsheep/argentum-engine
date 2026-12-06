package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario test for Overwhelming Stampede — {3}{G}{G} sorcery: "Until end of turn, creatures you
 * control gain trample and get +X/+X, where X is the greatest power among creatures you control."
 *
 * X is locked in as the spell resolves (2010-08-15 ruling): pumping one creature must not raise X
 * for the creatures pumped after it.
 */
class OverwhelmingStampedeScenarioTest : ScenarioTestBase() {

    init {
        context("Overwhelming Stampede") {

            test("every creature you control gets the same locked-in +X/+X and trample") {
                val game = scenario()
                    .withPlayers()
                    .withCardInHand(1, "Overwhelming Stampede")
                    .withCardOnBattlefield(1, "Grizzly Bears") // 2/2
                    .withCardOnBattlefield(1, "Craw Wurm") // 6/4 → X = 6
                    .withCardOnBattlefield(2, "Hill Giant") // opponent's 3/3, untouched
                    .withLandsOnBattlefield(1, "Forest", 5)
                    .build()

                val cast = game.castSpell(1, "Overwhelming Stampede")
                withClue("the cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val projected = game.state.projectedState
                val bears = game.findPermanent("Grizzly Bears")!!
                val wurm = game.findPermanent("Craw Wurm")!!
                withClue("X = 6 for both, not re-read after the first pump") {
                    projected.getPower(bears) shouldBe 8
                    projected.getToughness(bears) shouldBe 8
                    projected.getPower(wurm) shouldBe 12
                    projected.getToughness(wurm) shouldBe 10
                }
                withClue("both gained trample") {
                    projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
                    projected.hasKeyword(wurm, Keyword.TRAMPLE) shouldBe true
                }

                val giant = game.findPermanent("Hill Giant")!!
                withClue("the opponent's creature is not affected") {
                    projected.getPower(giant) shouldBe 3
                    projected.hasKeyword(giant, Keyword.TRAMPLE) shouldBe false
                }
            }
        }
    }
}
