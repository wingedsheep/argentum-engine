package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario test for Spellbreaker Behemoth (ARB #60).
 *
 * "This spell can't be countered.
 *  Creature spells you control with power 5 or greater can't be countered."
 *
 * The distinctive part is the power threshold on the granted protection: a 5-power creature
 * spell (Spined Wurm, 5/4) is protected, while a 4-power one (Blanchwood Treefolk, 4/5 — more
 * toughness than power, so the filter must read power) is still countered.
 */
class SpellbreakerBehemothScenarioTest : ScenarioTestBase() {

    init {
        context("Spellbreaker Behemoth") {

            test("a creature spell you control with power 5 can't be countered") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Spellbreaker Behemoth")
                    .withCardInHand(1, "Spined Wurm")
                    .withLandsOnBattlefield(1, "Forest", 5)
                    .withCardInHand(2, "Cancel")
                    .withLandsOnBattlefield(2, "Island", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Spined Wurm").error shouldBe null
                game.passPriority()

                val cancel = game.castSpellTargetingStackSpell(2, "Cancel", "Spined Wurm")
                withClue("Cancel is legal to cast — it just won't counter: ${cancel.error}") {
                    cancel.error shouldBe null
                }
                game.resolveStack()

                withClue("Spined Wurm resolved despite Cancel") {
                    game.isOnBattlefield("Spined Wurm") shouldBe true
                    game.isInGraveyard(2, "Cancel") shouldBe true
                }
            }

            test("a creature spell you control with power 4 can still be countered") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Spellbreaker Behemoth")
                    .withCardInHand(1, "Blanchwood Treefolk")
                    .withLandsOnBattlefield(1, "Forest", 5)
                    .withCardInHand(2, "Cancel")
                    .withLandsOnBattlefield(2, "Island", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Blanchwood Treefolk").error shouldBe null
                game.passPriority()

                game.castSpellTargetingStackSpell(2, "Cancel", "Blanchwood Treefolk").error shouldBe null
                game.resolveStack()

                withClue("The 4-power Treefolk is below the threshold and gets countered") {
                    game.isOnBattlefield("Blanchwood Treefolk") shouldBe false
                    game.isInGraveyard(1, "Blanchwood Treefolk") shouldBe true
                }
            }
        }
    }
}
