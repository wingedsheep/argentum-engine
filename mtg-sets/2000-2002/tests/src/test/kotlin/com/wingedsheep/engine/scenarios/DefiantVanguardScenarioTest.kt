package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Defiant Vanguard (NEM #7) — "When this creature blocks, at end of combat, destroy it and all
 * creatures it blocked this turn."
 */
class DefiantVanguardScenarioTest : ScenarioTestBase() {

    /** Player 2 attacks with [blocked] and Hill Giant; Defiant Vanguard blocks [blocked]. */
    private fun vanguardBlocks(blocked: String): TestGame {
        val game = scenario()
            .withPlayers("Rebel", "Attacker")
            .withCardOnBattlefield(1, "Defiant Vanguard")
            .withLandsOnBattlefield(1, "Plains", 2)
            .withCardInHand(1, "Momentary Blink")
            .withCardOnBattlefield(2, blocked)
            .withCardOnBattlefield(2, "Hill Giant")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf(blocked to 1, "Hill Giant" to 1)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(mapOf("Defiant Vanguard" to listOf(blocked))).error shouldBe null
        game.resolveStack()
        return game
    }

    private fun TestGame.finishCombat() {
        passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
        resolveStack()
        passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
    }

    init {
        test("both creatures survive combat damage, then are destroyed at end of combat") {
            val game = vanguardBlocks("Horned Turtle")
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            withClue("nothing is destroyed before the end-of-combat trigger resolves") {
                game.isOnBattlefield("Defiant Vanguard") shouldBe true
                game.isOnBattlefield("Horned Turtle") shouldBe true
            }
            game.finishCombat()

            game.isInGraveyard(1, "Defiant Vanguard") shouldBe true
            game.isInGraveyard(2, "Horned Turtle") shouldBe true
            withClue("an attacker it didn't block is untouched") {
                game.isOnBattlefield("Hill Giant") shouldBe true
            }
        }

        test("the blocked creature is destroyed even if Defiant Vanguard died in combat") {
            val game = vanguardBlocks("Craw Wurm")
            game.finishCombat()

            game.isInGraveyard(1, "Defiant Vanguard") shouldBe true
            game.isInGraveyard(2, "Craw Wurm") shouldBe true
        }

        test("a Defiant Vanguard that left and came back is a new object and isn't destroyed") {
            val game = vanguardBlocks("Craw Wurm")
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority()
            game.castSpell(1, "Momentary Blink", game.findPermanent("Defiant Vanguard")!!).error shouldBe null
            game.resolveStack()
            game.finishCombat()

            game.isOnBattlefield("Defiant Vanguard") shouldBe true
            game.isInGraveyard(2, "Craw Wurm") shouldBe true
        }
    }
}
