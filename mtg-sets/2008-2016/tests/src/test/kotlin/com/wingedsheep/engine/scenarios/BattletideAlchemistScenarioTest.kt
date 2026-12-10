package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Battletide Alchemist (MOR #2, {3}{W}{W}, 3/4 Kithkin Cleric).
 *
 *   If a source would deal damage to a player, you may prevent X of that damage, where X is the
 *   number of Clerics you control.
 */
class BattletideAlchemistScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Battletide Alchemist")
        .withCardInHand(2, "Lightning Bolt")
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("the Alchemist's controller may prevent X of an opponent's Bolt to their face") {
            val game = board()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            val ask = game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            ask.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.getLifeTotal(1) shouldBe 18
        }

        test("declining lets the whole Bolt through") {
            val game = board()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null
            game.getLifeTotal(1) shouldBe 17
        }

        test("damage to the opponent can be prevented too") {
            val game = board()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
