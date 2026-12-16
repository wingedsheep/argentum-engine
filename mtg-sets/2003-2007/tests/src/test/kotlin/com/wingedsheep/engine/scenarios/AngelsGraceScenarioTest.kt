package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Angel's Grace — split second; you can't lose and your opponents can't win this turn; until end of
 * turn damage can't take your life total below 1. "Lose life" effects still reduce it (ruling), and
 * the lock ends with the turn, at which point a player at 0 or less life loses.
 */
class AngelsGraceScenarioTest : ScenarioTestBase() {

    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withLifeTotal(1, 3)
        .withCardInHand(1, "Angel's Grace")
        .withCardInHand(1, "Sign in Blood")
        .withLandsOnBattlefield(1, "Plains", 1)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardInHand(2, "Lightning Bolt")
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("damage stops at 1, lose-life goes below 0 without losing, and the loss lands when the turn ends") {
            val game = build()
            game.castSpell(1, "Angel's Grace").error shouldBe null
            game.resolveStack()

            // Lightning Bolt for 3 at 3 life: damage leaves the caster at 1.
            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 1

            // "Lose 2 life" isn't damage, so it goes through — but the caster can't lose this turn.
            game.castSpellTargetingPlayer(1, "Sign in Blood", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe -1
            game.state.gameOver shouldBe false

            // Next turn the lock is gone and the state-based action takes the caster out.
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player2Id
        }

        test("split second: the opponent can't respond with a spell") {
            val game = build()
            game.castSpell(1, "Angel's Grace").error shouldBe null
            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldNotBe null
        }
    }
}
