package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Viridian Emissary (MBS #95) — {1}{G} Creature — Phyrexian Elf Scout, 2/1.
 *
 * "When this creature dies, you may search your library for a basic land card, put it onto the
 * battlefield tapped, then shuffle."
 */
class ViridianEmissaryScenarioTest : ScenarioTestBase() {
    init {
        test("dying fetches a basic land onto the battlefield tapped") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Viridian Emissary")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val emissary = game.findPermanent("Viridian Emissary")!!

            val murder = game.castSpell(1, "Murder", emissary)
            withClue("Murder should cast: ${murder.error}") { murder.error shouldBe null }
            game.resolveStack()

            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true)
            val forest = game.findCardsInLibrary(1, "Forest").single()
            game.selectCards(listOf(forest)).error shouldBe null
            game.resolveStack()

            withClue("the Forest entered the battlefield") { game.isOnBattlefield("Forest") shouldBe true }
            game.state.getEntity(game.findPermanent("Forest")!!)?.has<TappedComponent>() shouldBe true
            game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
