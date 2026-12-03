package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Banishment Decree (MBS #3) — {3}{W}{W} Instant.
 *
 * "Put target artifact, creature, or enchantment on top of its owner's library."
 */
class BanishmentDecreeScenarioTest : ScenarioTestBase() {

    init {
        context("Banishment Decree") {
            test("puts the target creature on top of its owner's library") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Banishment Decree")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Swamp")
                    .withCardInLibrary(2, "Swamp")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Banishment Decree", bears).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                withClue("Grizzly Bears is the top card of its owner's library") {
                    val top = game.state.getLibrary(game.player2Id).first()
                    game.state.getEntity(top)?.get<CardComponent>()?.name shouldBe "Grizzly Bears"
                    game.librarySize(2) shouldBe 3
                }
            }

            test("can target an artifact") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Banishment Decree")
                    .withLandsOnBattlefield(1, "Plains", 5)
                    .withCardOnBattlefield(2, "Ornithopter")
                    .withCardInLibrary(2, "Swamp")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Banishment Decree", game.findPermanent("Ornithopter")!!).error shouldBe null
                game.resolveStack()

                val top = game.state.getLibrary(game.player2Id).first()
                game.state.getEntity(top)?.get<CardComponent>()?.name shouldBe "Ornithopter"
            }
        }
    }
}
