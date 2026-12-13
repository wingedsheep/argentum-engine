package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Must be blocked by exactly one creature if able" (Nacatl War-Pride): the defending AI declares a
 * block the engine accepts, where the gang block it would like on a 3/3 is illegal.
 */
class ExactlyOneBlockerAiTest : ScenarioTestBase() {

    private fun blocksAgainstPride(life: Int, vararg blockers: String) {
        var builder = scenario()
            .withPlayers("Attacker", "AI")
            .withCardOnBattlefield(1, "Nacatl War-Pride")
            .withLifeTotal(2, life)
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(2, "Forest")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        blockers.forEach { builder = builder.withCardOnBattlefield(2, it) }
        val game = builder.build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Nacatl War-Pride" to 2)).error shouldBe null
        game.resolveStack()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

        val action = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE).chooseAction(game.state)
        val blocks = action.shouldBeInstanceOf<DeclareBlockers>().blockers
        withClue("life $life, blocks: $blocks") {
            blocks.keys shouldHaveSize blockers.size
            blocks.values.flatten().distinct() shouldHaveSize blockers.size
            game.execute(action).error shouldBe null
        }
    }

    init {
        test("it reads as combat enhancement") {
            CardIntentAnalyzer.analyze(cardRegistry.requireCard("Nacatl War-Pride")).tags shouldContain
                IntentTag.COMBAT_ENHANCEMENT
        }

        test("the defending AI puts one creature on each attacker it can, never two on one") {
            for (life in listOf(20, 6, 3)) {
                blocksAgainstPride(life, "Grizzly Bears", "Grizzly Bears", "Hill Giant")
            }
        }
    }
}
