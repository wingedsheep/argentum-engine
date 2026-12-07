package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Esper Sojourners (Alara Reborn #107) — {W}{U}{B} Artifact Creature — Vedalken Wizard 2/3.
 *
 * "When you cycle this card and when this creature dies, you may tap or untap target permanent.
 * Cycling {2}{U}"
 */
class EsperSojournersScenarioTest : ScenarioTestBase() {

    private fun TestGame.chooseMode(prefix: String) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        val index = decision.options.indexOfFirst { it.startsWith(prefix) }
        check(index >= 0) { "Mode '$prefix' not offered; options=${decision.options}" }
        submitDecision(OptionChosenResponse(decision.id, index)).error shouldBe null
        if (state.stack.isNotEmpty()) resolveStack()
    }

    init {
        test("cycling it may untap target permanent") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Esper Sojourners")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Hill Giant", tapped = true)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!

            game.cycleCard(1, "Esper Sojourners").error shouldBe null
            if (!game.hasPendingDecision()) game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(giant)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.chooseMode("Untap")

            withClue("cycled, and the Hill Giant is untapped") {
                game.isInGraveyard(1, "Esper Sojourners") shouldBe true
                game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
            }
        }

        test("when it dies, it may tap target permanent") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Esper Sojourners")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val sojourners = game.findPermanent("Esper Sojourners")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.castSpell(1, "Lightning Bolt", sojourners).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(giant)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.chooseMode("Tap")

            withClue("it died, and the opponent's Hill Giant is tapped") {
                game.isInGraveyard(1, "Esper Sojourners") shouldBe true
                game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            }
        }
    }
}
