package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Melancholy (PLC #88): taps the creature and keeps it tapped, for {B} each of your upkeeps.
 */
class MelancholyScenarioTest : ScenarioTestBase() {

    private fun TestGame.isTapped(id: EntityId): Boolean = state.getEntity(id)!!.has<TappedComponent>()

    /** Melancholy cast on the opponent's Hill Giant, then played on to its controller's next upkeep. */
    private fun atNextUpkeep(): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Melancholy")
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withCardOnBattlefield(2, "Hill Giant")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(5) { builder.withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp") }
        val game = builder.build()
        val giant = game.findPermanent("Hill Giant")!!

        game.castSpell(1, "Melancholy", giant).error shouldBe null
        game.resolveStack()
        withClue("the enters trigger taps it") { game.isTapped(giant) shouldBe true }

        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player2Id
        withClue("it doesn't untap in its controller's untap step") { game.isTapped(giant) shouldBe true }
        withClue("the upkeep cost is only due on the Aura controller's upkeep") {
            game.state.stack.isEmpty() shouldBe true
        }

        game.passUntilPhase(Phase.ENDING, Step.END)
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player1Id
        game.resolveStack()
        return game
    }

    init {
        test("paying {B} keeps it") {
            val game = atNextUpkeep()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Melancholy") shouldBe true
        }

        test("declining sacrifices it") {
            val game = atNextUpkeep()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Melancholy") shouldBe true
        }
    }
}
