package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mask of Riddles (Alara Reborn #25) — {U}{B} Artifact — Equipment.
 *
 * "Equipped creature has fear. Whenever equipped creature deals combat damage to a player, you may
 * draw a card. Equip {2}"
 */
class MaskOfRiddlesScenarioTest : ScenarioTestBase() {

    private fun attackWithMaskedBears(): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardAttachedTo(1, "Mask of Riddles", "Grizzly Bears")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        val bears = game.findPermanent("Grizzly Bears")!!
        withClue("equipped creature has fear") {
            game.state.projectedState.hasKeyword(bears, Keyword.FEAR) shouldBe true
        }

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers()
        game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        game.passPriority()
        game.resolveStack()
        return game
    }

    init {
        test("combat damage to a player lets you draw a card") {
            val game = attackWithMaskedBears()
            val handBefore = game.handSize(1)

            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.handSize(1) shouldBe handBefore + 1
        }

        test("declining draws nothing") {
            val game = attackWithMaskedBears()
            val handBefore = game.handSize(1)

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe handBefore
        }
    }
}
