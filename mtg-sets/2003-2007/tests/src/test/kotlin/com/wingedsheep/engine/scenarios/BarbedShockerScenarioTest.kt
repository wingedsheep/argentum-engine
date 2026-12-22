package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Barbed Shocker (TSP #144) — "Trample, haste. Whenever this creature deals damage to a player,
 * that player discards all the cards in their hand, then draws that many cards."
 *
 * Covers the cost-linked amount: the damaged player redraws as many cards as they discarded (the
 * ruling), not the 2 damage dealt, and an empty hand redraws nothing.
 */
class BarbedShockerScenarioTest : ScenarioTestBase() {

    init {
        test("haste: it attacks the turn it arrives, and the damaged player redraws as many cards as they discarded") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Barbed Shocker", summoningSickness = true)
                .withCardInHand(2, "Hill Giant")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Forest")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Barbed Shocker" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            withClue("the whole hand is discarded") {
                game.isInGraveyard(2, "Hill Giant") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Forest") shouldBe true
            }
            withClue("three cards discarded, so three drawn — not the 2 damage dealt") {
                game.handSize(2) shouldBe 3
                game.findCardsInHand(2, "Mountain").size shouldBe 3
                game.librarySize(2) shouldBe 2
            }
        }

        test("an empty hand discards nothing and draws nothing") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Barbed Shocker")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Barbed Shocker" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.handSize(2) shouldBe 0
            game.librarySize(2) shouldBe 2
        }
    }
}
