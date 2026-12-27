package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "The next time damage would be dealt to target creature this turn, destroy that creature instead"
 * (Kill-Suit Cultist): worth the Cultist once a creature of theirs is about to be dealt damage, and
 * nothing before that.
 */
class NextDamageDestroysAiTest : ScenarioTestBase() {

    /** The opponent's turn: their Craw Wurm against our Cultist and Grizzly Bears, with a Swamp up. */
    private fun board() = scenario().withPlayers()
        .withActivePlayer(2)
        .withTurnNumber(3)
        .withCardOnBattlefield(1, CULTIST)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withCardOnBattlefield(2, "Craw Wurm")
        .build()

    private fun TestGame.choice(): GameAction = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    init {
        test("a bear blocks their Wurm: the Cultist turns its two damage into a kill") {
            val game = board().advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 1)).error shouldBe null
            game.advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Craw Wurm"))).error shouldBe null
            game.advanceToPriority(1, Step.DECLARE_BLOCKERS)

            val action = game.choice().shouldBeInstanceOf<ActivateAbility>()
            action.sourceId shouldBe game.findPermanent(CULTIST)
            action.targets shouldBe listOf(ChosenTarget.Permanent(game.findPermanent("Craw Wurm")!!))
        }

        test("with no damage on the way, the Cultist stays") {
            val game = board().advanceToPriority(1, Step.UPKEEP)
            (game.choice() is ActivateAbility) shouldBe false
        }
    }

    private companion object {
        const val CULTIST = "Kill-Suit Cultist"
    }
}
