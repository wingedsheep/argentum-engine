package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class NeutralizingAuraReadingAiTest : ScenarioTestBase() {
    private fun rejectsEnchanting(creatureSeat: Int): Boolean {
        val game = scenario()
            .withPlayers()
            .withActivePlayer(1)
            .withLandsOnBattlefield(1, "Plains", 2)
            .withCardInHand(1, "Darksteel Mutation")
            .withCardOnBattlefield(creatureSeat, "Serra Angel")
            .build()
            .advanceToPriority(1, Step.PRECOMBAT_MAIN)
        val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
            .first { it.action is CastSpell }
        return TargetSelection.aimsOnlyAtTheWrongSide(game.state, cast, game.player1Id, IntentCatalog.of(cardRegistry))
    }

    init {
        test("granting indestructible to a creature stripped of abilities and reduced to 0/1 is removal") {
            withClue("hold the Aura if the only legal host is our own flier") {
                rejectsEnchanting(1) shouldBe true
            }
            withClue("the opposing flier is a good target") {
                rejectsEnchanting(2) shouldBe false
            }
        }
    }
}
