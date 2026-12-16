package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Unblinking Bleb — "Whenever this creature or another permanent is turned face up, you may
 * scry 2." Proves the trigger sees an opponent's permanent being turned face up, sees the Bleb
 * itself being turned face up (it has no abilities while face down), and that the scry is optional.
 */
class UnblinkingBlebScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withLibraries(): ScenarioBuilder {
        repeat(4) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    init {
        test("an opponent turning their morph face up lets the Bleb's controller scry 2") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Unblinking Bleb")
                .withCardInHand(2, "Whip-Spine Drake")
                .withLandsOnBattlefield(2, "Plains", 6)
                .withLibraries()
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val drake = game.findCardsInHand(2, "Whip-Spine Drake").single()
            game.execute(CastSpell(game.player2Id, drake, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            withClue("casting a morph face down is not turning it face up") { game.state.pendingDecision shouldBe null }

            game.execute(TurnFaceUp(game.player2Id, drake)).error shouldBe null
            game.resolveStack()

            val may = game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            may.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null

            val scry = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            scry.playerId shouldBe game.player1Id
            scry.options.size shouldBe 2
        }

        test("turning the Bleb itself face up triggers it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Unblinking Bleb")
                .withLandsOnBattlefield(1, "Island", 6)
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bleb = game.findCardsInHand(1, "Unblinking Bleb").single()
            game.execute(CastSpell(game.player1Id, bleb, castFaceDown = true)).error shouldBe null
            game.resolveStack()

            game.execute(TurnFaceUp(game.player1Id, bleb)).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options.size shouldBe 2
        }

        test("declining the scry leaves the library untouched") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Unblinking Bleb")
                .withLandsOnBattlefield(1, "Island", 6)
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bleb = game.findCardsInHand(1, "Unblinking Bleb").single()
            game.execute(CastSpell(game.player1Id, bleb, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.execute(TurnFaceUp(game.player1Id, bleb)).error shouldBe null
            game.resolveStack()

            game.answerYesNo(false).error shouldBe null
            game.state.pendingDecision shouldBe null
            game.state.stack.isEmpty() shouldBe true
            game.librarySize(1) shouldBe 4
        }
    }
}
