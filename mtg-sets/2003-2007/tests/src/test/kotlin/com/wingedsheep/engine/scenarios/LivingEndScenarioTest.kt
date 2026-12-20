package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Living End — Suspend 3—{2}{B}{B}. Each player exiles all creature cards from their graveyard, then
 * sacrifices all creatures they control, then puts all cards they exiled this way onto the battlefield.
 */
class LivingEndScenarioTest : ScenarioTestBase() {
    /** Player 1's next upkeep, with its triggers resolved as far as the first decision. */
    private fun TestGame.nextOwnUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    /** Suspend Living End, wait out its three time counters and cast it. */
    private fun ScenarioBuilder.resolveLivingEnd(): TestGame {
        val game = withCardInHand(1, "Living End")
            .withLandsOnBattlefield(1, "Swamp", 4)
            .also { b -> repeat(12) { b.withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp") } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.execute(SuspendCardFromHand(game.player1Id, game.findCardsInHand(1, "Living End").single())).error shouldBe null
        repeat(3) { game.nextOwnUpkeep() }
        game.answerYesNo(true).error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        test("suspended, it swaps each player's graveyard creatures with their battlefield creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInGraveyard(2, "Gravel Slinger")
                .resolveLivingEnd()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
            val lions = game.findPermanent("Savannah Lions")!!
            val slinger = game.findPermanent("Gravel Slinger")!!
            game.state.projectedState.getController(lions) shouldBe game.player1Id
            game.state.projectedState.getController(slinger) shouldBe game.player2Id
            withClue("a spell with no mana cost still goes to the graveyard once cast") {
                game.isInGraveyard(1, "Living End") shouldBe true
            }
        }

        test("creatures returning together with Ixidron enter face up") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Ixidron")
                .withCardInGraveyard(1, "Savannah Lions")
                .withCardInGraveyard(2, "Gravel Slinger")
                .resolveLivingEnd()

            for (name in listOf("Savannah Lions", "Gravel Slinger")) withClue(name) {
                game.state.getEntity(game.findPermanent(name)!!)!!.has<FaceDownComponent>() shouldBe false
            }
            withClue("with no face-down creature, Ixidron is a 0/0") {
                game.isInGraveyard(1, "Ixidron") shouldBe true
            }
        }
    }
}
