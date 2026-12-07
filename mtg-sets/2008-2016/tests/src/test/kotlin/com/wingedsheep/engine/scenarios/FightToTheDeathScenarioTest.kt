package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Fight to the Death (Alara Reborn #97) — "Destroy all blocking creatures and all blocked creatures."
 *
 * Both sides of a block die; an unblocked attacker, a creature that stayed home, and a creature
 * that didn't block all survive.
 */
class FightToTheDeathScenarioTest : ScenarioTestBase() {
    init {
        test("destroys blockers and blocked attackers, sparing everything else") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Glory Seeker")
                .withCardInHand(1, "Fight to the Death")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1, "Savannah Lions" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority() // hand priority to the defender

            game.castSpell(1, "Fight to the Death").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.isOnBattlefield("Glory Seeker") shouldBe true
        }
    }
}
