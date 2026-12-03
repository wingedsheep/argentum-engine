package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.GlintHawkIdol
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Glint Hawk Idol (SOM #156, {2}, Artifact).
 *
 *   Whenever another artifact you control enters, you may have this artifact become a 2/2 Bird
 *   artifact creature with flying until end of turn.
 *   {W}: This artifact becomes a 2/2 Bird artifact creature with flying until end of turn.
 */
class GlintHawkIdolScenarioTest : ScenarioTestBase() {

    private fun TestGame.assertAnimated(expected: Boolean) {
        val idol = findPermanent("Glint Hawk Idol")!!
        val projected = state.projectedState
        projected.isCreature(idol) shouldBe expected
        if (expected) {
            projected.getPower(idol) shouldBe 2
            projected.getToughness(idol) shouldBe 2
            projected.hasKeyword(idol, Keyword.FLYING) shouldBe true
            projected.hasType(idol, "ARTIFACT") shouldBe true
        }
    }

    init {
        test("another artifact entering under your control lets it become a 2/2 flier") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Glint Hawk Idol")
                .withCardInHand(1, "Memnite")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.assertAnimated(false)
            game.castSpell(1, "Memnite").error shouldBe null
            game.resolveStack()

            withClue("the enters trigger offers the animation") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.resolveStack()

            game.assertAnimated(true)
        }

        test("{W} animates it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Glint Hawk Idol")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val idol = game.findPermanent("Glint Hawk Idol")!!
            game.execute(
                ActivateAbility(game.player1Id, idol, GlintHawkIdol.activatedAbilities.single().id)
            ).error shouldBe null
            game.resolveStack()

            game.assertAnimated(true)
        }
    }
}
