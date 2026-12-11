package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Avatar of Might (PCY #109) — {6}{G}{G} Creature — Avatar, 8/8, trample.
 *
 *   If an opponent controls at least four more creatures than you, this spell costs {6} less to cast.
 *
 * Two Forests pay for it only when the opponent's creature count is at least the caster's plus four.
 */
class AvatarOfMightScenarioTest : ScenarioTestBase() {

    init {
        context("Avatar of Might conditional cost reduction") {

            test("opponent controls exactly four more creatures: it costs {G}{G}") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Avatar of Might")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Avatar of Might").error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Avatar of Might") shouldBe true
            }

            test("opponent controls only three more creatures: no reduction") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Avatar of Might")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Avatar of Might").error shouldNotBe null
                game.isOnBattlefield("Avatar of Might") shouldBe false
            }
        }
    }
}
