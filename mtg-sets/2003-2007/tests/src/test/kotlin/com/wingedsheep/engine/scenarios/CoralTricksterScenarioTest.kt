package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Coral Trickster — Morph {U}; when turned face up, you may tap or untap target permanent. */
class CoralTricksterScenarioTest : ScenarioTestBase() {
    init {
        test("turning it face up untaps the chosen permanent") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Coral Trickster")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()

            val trickster = game.findCardsInHand(1, "Coral Trickster").single()
            game.execute(CastSpell(game.player1Id, trickster, castFaceDown = true)).error shouldBe null
            game.resolveStack()

            game.execute(TurnFaceUp(game.player1Id, trickster)).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.answerYesNo(true).error shouldBe null
            val mode = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(mode.id, mode.options.indexOf("Untap that permanent"))).error shouldBe null
            game.resolveStack()

            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
        }
    }
}
