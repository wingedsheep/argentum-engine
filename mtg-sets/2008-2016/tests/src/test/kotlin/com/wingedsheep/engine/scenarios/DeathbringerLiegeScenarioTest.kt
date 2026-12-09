package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Deathbringer Liege (EVE #85) — "Whenever you cast a black spell, you may destroy target creature if
 * it's tapped." The trigger may target any creature; tappedness is checked on resolution, so an untapped
 * target survives (and no "may" is offered), while a tapped one can be destroyed.
 */
class DeathbringerLiegeScenarioTest : ScenarioTestBase() {

    private fun castBlackSpellTargeting(targetTapped: Boolean): TestGame {
        val game = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Deathbringer Liege")
            .withCardOnBattlefield(2, "Grizzly Bears", tapped = targetTapped)
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withCardInHand(1, "Scathe Zombies")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        game.castSpell(1, "Scathe Zombies").error shouldBe null
        if (game.getPendingDecision() !is ChooseTargetsDecision) game.resolveStack()
        game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        test("a tapped target can be destroyed") {
            val game = castBlackSpellTargeting(targetTapped = true)

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }

        test("an untapped target is left alone and no choice is offered") {
            val game = castBlackSpellTargeting(targetTapped = false)

            withClue("the ability does nothing against an untapped creature") {
                (game.getPendingDecision() is YesNoDecision) shouldBe false
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }
        }
    }
}
