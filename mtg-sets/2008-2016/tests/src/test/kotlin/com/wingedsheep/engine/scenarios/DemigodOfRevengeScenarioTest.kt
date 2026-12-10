package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Demigod of Revenge (SHM #183) — {B/R}x5 5/4 flying, haste.
 *   When you cast this spell, return all cards named Demigod of Revenge from your graveyard to the
 *   battlefield.
 *
 * Covers the name-matched group return (only your graveyard, only that name) and the ruling that a
 * Demigod countered before its cast trigger resolves comes back too.
 */
class DemigodOfRevengeScenarioTest : ScenarioTestBase() {

    init {
        context("Demigod of Revenge") {

            test("casting it returns every Demigod in your graveyard, and nothing else") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Demigod of Revenge")
                    .withCardInGraveyard(1, "Demigod of Revenge")
                    .withCardInGraveyard(1, "Demigod of Revenge")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(2, "Demigod of Revenge")
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Demigod of Revenge").error shouldBe null
                game.resolveStack()

                withClue("the cast Demigod plus both from the graveyard are on the battlefield") {
                    game.findAllPermanents("Demigod of Revenge").size shouldBe 3
                }
                withClue("non-Demigod cards stay in the graveyard") {
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                }
                withClue("the opponent's Demigod is not in *your* graveyard") {
                    game.isInGraveyard(2, "Demigod of Revenge") shouldBe true
                }
            }

            test("a Demigod countered before its cast trigger resolves comes back") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Demigod of Revenge")
                    .withCardInGraveyard(1, "Demigod of Revenge")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withCardInHand(2, "Cancel")
                    .withLandsOnBattlefield(2, "Island", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Demigod of Revenge").error shouldBe null
                game.passPriority()

                // Cancel goes on top of the cast trigger and counters the Demigod spell first.
                game.castSpellTargetingStackSpell(2, "Cancel", "Demigod of Revenge").error shouldBe null
                game.resolveStack()

                withClue("the countered Demigod and the one already there both returned") {
                    game.findAllPermanents("Demigod of Revenge").size shouldBe 2
                    game.isInGraveyard(1, "Demigod of Revenge") shouldBe false
                }
                game.isInGraveyard(2, "Cancel") shouldBe true
            }
        }
    }
}
