package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rootwater Matriarch's steal lasts "for as long as that creature is enchanted"
 * (`Duration.WhileAffectedEnchanted`): it takes an opponent's enchanted creature, and tapping it at an
 * unenchanted one would do nothing — the duration ended before the effect began.
 */
class WhileAffectedEnchantedStealAiTest : ScenarioTestBase() {

    private fun choice(enchanted: Boolean): ActivateAbility? {
        val game = scenario()
            .withPlayers()
            .withTurnNumber(6)
            .withActivePlayer(1)
            .withCardOnBattlefield(1, "Rootwater Matriarch")
            .withCardOnBattlefield(2, "Hill Giant")
            .apply { if (enchanted) withCardAttachedTo(2, "Holy Strength", "Hill Giant") }
            .apply { repeat(6) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Plains") } }
            .build()
            .advanceToPriority(1, Step.PRECOMBAT_MAIN)
        val matriarch = game.findPermanent("Rootwater Matriarch")!!
        val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
        return (action as? ActivateAbility)?.takeIf { it.sourceId == matriarch }
    }

    init {
        test("steals the opponent's enchanted creature") {
            withClue("the Matriarch should take the enchanted Hill Giant") {
                (choice(enchanted = true) != null) shouldBe true
            }
        }

        test("doesn't tap to steal an unenchanted creature") {
            withClue("the steal would end before it began") {
                choice(enchanted = false) shouldBe null
            }
        }
    }
}
