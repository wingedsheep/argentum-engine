package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A spell cast while cascade resolves announces how it pays an either/or additional cost; the AI
 * weighs the halves by what each leaves on the board rather than taking the first one.
 */
class ResolutionCastCostLegAiTest : ScenarioTestBase() {

    /** Cast Bloodbraid Elf, cascade into Eaten Alive aimed at the Bears, and stop at the question. */
    private fun TestGame.cascadeToCostQuestion(): ChooseOptionDecision {
        castSpell(1, "Bloodbraid Elf").error shouldBe null
        var guard = 0
        while (guard++ < 20) {
            when (val decision = state.pendingDecision) {
                null -> execute(PassPriority(state.priorityPlayerId!!))
                is YesNoDecision -> answerYesNo(true).error shouldBe null
                is ChooseTargetsDecision -> selectTargets(listOf(findPermanent("Grizzly Bears")!!)).error shouldBe null
                is ChooseOptionDecision -> return decision
                else -> error("unexpected decision $decision")
            }
        }
        error("no additional-cost question")
    }

    private fun TestGame.aiAnswer(decision: ChooseOptionDecision): String =
        decision.options[AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
            .respondToDecision(state, decision)
            .shouldBeInstanceOf<OptionChosenResponse>().optionIndex]

    init {
        test("with the mana to spare, the AI pays {3}{B} rather than sacrifice its Serra Angel") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInHand(1, "Bloodbraid Elf")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Eaten Alive")
                .withCardInLibrary(2, "Forest")
                .withTurnNumber(5)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            val question = game.cascadeToCostQuestion()
            question.options shouldContainExactly listOf("Pay {3}{B}", "Sacrifice a creature")
            game.aiAnswer(question) shouldBe "Pay {3}{B}"
        }
    }
}
