package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Devastating Onslaught — {X}{X}{R} Sorcery: X token copies of target artifact or creature you
 * control gain haste until end of turn and are sacrificed at the beginning of the next end step.
 */
class DevastatingOnslaughtScenarioTest : ScenarioTestBase() {

    private fun board() = scenario().withPlayers()
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(1, "Devastating Onslaught")
        .withCardInHand(1, "Turn to Frog")
        .withLandsOnBattlefield(1, "Mountain", 5)
        .withLandsOnBattlefield(1, "Island", 2)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("X hasty copies are sacrificed at the end step, even one that lost all abilities") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Devastating Onslaught", xValue = 2, targetId = bears).error shouldBe null
            game.resolveStack()

            val tokens = game.findPermanents("Grizzly Bears").filter { it != bears }
            tokens.size shouldBe 2
            tokens.all { game.state.projectedState.hasKeyword(it, Keyword.HASTE) } shouldBe true
            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe false

            game.castSpell(1, "Turn to Frog", tokens.first()).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(tokens.first(), Keyword.HASTE) shouldBe false

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Grizzly Bears") shouldBe listOf(bears)
        }
    }
}
