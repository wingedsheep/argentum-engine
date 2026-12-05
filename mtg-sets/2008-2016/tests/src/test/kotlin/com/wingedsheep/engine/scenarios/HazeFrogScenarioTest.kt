package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Haze Frog (ROE #187) — {3}{G}{G} 2/1 Flash.
 *
 *   When this creature enters, prevent all combat damage that other creatures would deal this turn.
 *
 * The shield's "other" is source-relative (`notSourceItself()`), judged when the damage would be
 * dealt against the shield's source: the Frog itself still deals combat damage that turn, while
 * every other creature, on either side, deals none.
 */
class HazeFrogScenarioTest : ScenarioTestBase() {

    init {
        test("flashed in on the opponent's turn: the Frog's own combat damage is dealt, every other creature's is prevented") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Haze Frog")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(PassPriority(game.player2Id))
            game.castSpell(1, "Haze Frog").error shouldBe null
            game.resolveStack()
            withClue("Haze Frog resolved onto the battlefield") {
                game.isOnBattlefield("Haze Frog") shouldBe true
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1, "Hill Giant" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Haze Frog" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            withClue("the blocking Haze Frog dealt its 2 damage to the Grizzly Bears and took none back") {
                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isOnBattlefield("Haze Frog") shouldBe true
            }
            withClue("the unblocked Hill Giant's combat damage to the player was prevented") {
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
