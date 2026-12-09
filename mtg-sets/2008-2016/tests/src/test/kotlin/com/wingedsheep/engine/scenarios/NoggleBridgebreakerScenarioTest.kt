package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Noggle Bridgebreaker (EVE #107) — {2}{U/R}{U/R} Creature — Noggle Rogue 4/3.
 *
 *   When this creature enters, return a land you control to its owner's hand.
 *
 * The bounce doesn't target; the land is chosen on resolution, and only your own lands qualify.
 */
class NoggleBridgebreakerScenarioTest : ScenarioTestBase() {

    init {
        test("entering returns a land you choose to your hand") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Noggle Bridgebreaker")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(2, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val myLands = game.findPermanents("Island") + game.findPermanents("Mountain")
            val opponentForest = game.findPermanent("Forest")!!

            game.castSpell(1, "Noggle Bridgebreaker").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            withClue("the bounce must not target") { (decision is ChooseTargetsDecision) shouldBe false }
            val select = decision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only your own lands are offered") {
                select.options.toSet() shouldBe myLands.toSet()
                select.options.contains(opponentForest) shouldBe false
            }

            val island = game.findPermanents("Island").first()
            game.selectCards(listOf(island)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Island") shouldBe true
            game.findPermanents("Island").size shouldBe 1
            game.isOnBattlefield("Noggle Bridgebreaker") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
        }
    }
}
