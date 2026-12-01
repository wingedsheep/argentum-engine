package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scrapyard Salvo (NPH #94) — {1}{R}{R} Sorcery.
 *
 *   Scrapyard Salvo deals damage to target player or planeswalker equal to the number of artifact
 *   cards in your graveyard.
 */
class ScrapyardSalvoScenarioTest : ScenarioTestBase() {
    init {
        context("Scrapyard Salvo") {
            test("deals damage equal to the artifact cards in your graveyard only") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Scrapyard Salvo")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardInGraveyard(1, "Ornithopter")
                    .withCardInGraveyard(1, "Darksteel Relic")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(2, "Memnite")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpellTargetingPlayer(1, "Scrapyard Salvo", 2)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                withClue("two artifact cards in your graveyard; the Bears and the opponent's Memnite don't count") {
                    game.getLifeTotal(2) shouldBe 18
                }
            }
        }
    }
}
