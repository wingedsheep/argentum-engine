package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Trapmaker's Snare (ZEN #74) — {1}{U} instant. "Search your library for a Trap card, reveal it, put it into your hand, then shuffle."
 */
class TrapmakersSnareScenarioTest : ScenarioTestBase() {
    init {
        test("tutors a Trap card, and only a Trap card") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Trapmaker's Snare")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Mindbreak Trap")
                .withCardInLibrary(1, "Lightning Bolt")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Trapmaker's Snare").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.options.contains(game.findCardsInLibrary(1, "Lightning Bolt").single()) shouldBe false
            game.selectCards(game.findCardsInLibrary(1, "Mindbreak Trap")).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.isInHand(1, "Mindbreak Trap") shouldBe true
            game.isInHand(1, "Lightning Bolt") shouldBe false
        }
    }
}
