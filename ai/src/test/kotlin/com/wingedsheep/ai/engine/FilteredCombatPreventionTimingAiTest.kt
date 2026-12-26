package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Prevent all combat damage blue creatures and black creatures would deal this turn" (Radiant
 * Kavu): worth its mana once a creature of those colours is about to connect, and nothing against
 * attackers of any other colour.
 */
class FilteredCombatPreventionTimingAiTest : ScenarioTestBase() {

    init {
        for ((attacker, prevents) in listOf("Scathe Zombies" to true, "Hill Giant" to false)) {
            test("Radiant Kavu ${if (prevents) "stops" else "ignores"} a lethal attack by $attacker") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withActivePlayer(2)
                    .withLifeTotal(1, 2)
                    .withCardOnBattlefield(1, "Radiant Kavu", tapped = true)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withCardOnBattlefield(2, attacker)
                    .build()
                    .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                    .also { it.declareAttackers(mapOf(attacker to 1)) }
                    .advanceToPriority(1, Step.DECLARE_BLOCKERS)

                val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
                withClue("chose $action") { (action is ActivateAbility) shouldBe prevents }
            }
        }
    }
}
