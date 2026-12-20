package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sudden Shock — split second; 2 damage to any target.
 */
class SuddenShockScenarioTest : ScenarioTestBase() {

    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Sudden Shock")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardOnBattlefield(2, "Savannah Lions")
        .withCardInHand(2, "Giant Growth")
        .withLandsOnBattlefield(2, "Forest", 1)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("deals 2 damage to a player, who can cast spells again once it has resolved") {
            val game = build()
            game.castSpellTargetingPlayer(1, "Sudden Shock", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18

            game.passPriority()
            game.castSpell(2, "Giant Growth", game.findPermanent("Savannah Lions")!!).error shouldBe null
        }

        test("split second: the opponent can't save the targeted creature in response") {
            val game = build()
            val lions = game.findPermanent("Savannah Lions")!!
            game.castSpell(1, "Sudden Shock", lions).error shouldBe null
            game.passPriority()
            game.castSpell(2, "Giant Growth", lions).error shouldNotBe null
            game.resolveStack()
            game.isInGraveyard(2, "Savannah Lions") shouldBe true
        }
    }
}
