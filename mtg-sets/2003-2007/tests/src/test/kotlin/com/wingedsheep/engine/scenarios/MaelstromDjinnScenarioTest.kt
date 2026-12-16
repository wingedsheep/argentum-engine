package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Maelstrom Djinn — turned face up, it gets two time counters and gains vanishing; turned face up a
 * second time (after Backslide), it gains a second vanishing, and both count down each upkeep
 * (CR 702.63c, ruling 2007-05-01).
 */
class MaelstromDjinnScenarioTest : ScenarioTestBase() {

    private fun TestGame.timeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** Pass to player 1's next upkeep and resolve what triggers there. */
    private fun TestGame.resolvePlayerOneUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    private fun ScenarioBuilder.withLibraries(): ScenarioBuilder {
        repeat(8) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    private fun TestGame.castFaceDownAndTurnUp(): EntityId {
        val djinn = findCardsInHand(1, "Maelstrom Djinn").single()
        execute(CastSpell(player1Id, djinn, castFaceDown = true)).error shouldBe null
        resolveStack()
        execute(TurnFaceUp(player1Id, djinn)).error shouldBe null
        resolveStack()
        return djinn
    }

    init {
        test("turned face up it gets two time counters and vanishing, and is sacrificed two upkeeps later") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Maelstrom Djinn")
                .withLandsOnBattlefield(1, "Island", 6)
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val djinn = game.castFaceDownAndTurnUp()

            game.timeCounters(djinn) shouldBe 2
            game.state.projectedState.hasKeyword(djinn, Keyword.VANISHING) shouldBe true
            game.state.projectedState.hasKeyword(djinn, Keyword.FLYING) shouldBe true

            game.resolvePlayerOneUpkeep()
            game.timeCounters(djinn) shouldBe 1
            game.isOnBattlefield("Maelstrom Djinn") shouldBe true

            game.resolvePlayerOneUpkeep()
            game.isOnBattlefield("Maelstrom Djinn") shouldBe false
            game.isInGraveyard(1, "Maelstrom Djinn") shouldBe true
        }

        test("turned face down and up again, it has two vanishings and both count down each upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Maelstrom Djinn")
                .withCardInHand(1, "Backslide")
                .withLandsOnBattlefield(1, "Island", 11)
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val djinn = game.castFaceDownAndTurnUp()

            game.castSpell(1, "Backslide", djinn).error shouldBe null
            game.resolveStack()
            game.state.projectedState.isFaceDown(djinn) shouldBe true
            // The gained vanishing outlives turning face down (ruling 2007-05-01).
            game.state.projectedState.hasKeyword(djinn, Keyword.VANISHING) shouldBe true

            game.execute(TurnFaceUp(game.player1Id, djinn)).error shouldBe null
            game.resolveStack()
            game.timeCounters(djinn) shouldBe 4

            game.resolvePlayerOneUpkeep()
            game.timeCounters(djinn) shouldBe 2

            game.resolvePlayerOneUpkeep()
            game.isOnBattlefield("Maelstrom Djinn") shouldBe false
            game.isInGraveyard(1, "Maelstrom Djinn") shouldBe true
        }
    }
}
