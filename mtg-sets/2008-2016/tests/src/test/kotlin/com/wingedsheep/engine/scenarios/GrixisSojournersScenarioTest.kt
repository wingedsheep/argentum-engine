package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Grixis Sojourners (Alara Reborn #112) — {1}{U}{B}{R} Creature — Zombie Ogre 4/3.
 *
 * "When you cycle this card and when this creature dies, you may exile target card from a
 * graveyard. Cycling {2}{B}"
 */
class GrixisSojournersScenarioTest : ScenarioTestBase() {

    init {
        test("cycling it may exile target card from a graveyard") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Grixis Sojourners")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()

            game.cycleCard(1, "Grixis Sojourners").error shouldBe null
            if (!game.hasPendingDecision()) game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            withClue("cycled, and the opponent's Grizzly Bears is exiled") {
                game.isInGraveyard(1, "Grixis Sojourners") shouldBe true
                game.isInExile(2, "Grizzly Bears") shouldBe true
            }
        }

        test("when it dies, it may exile target card from a graveyard") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grixis Sojourners")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val sojourners = game.findPermanent("Grixis Sojourners")!!
            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()

            game.castSpell(1, "Lightning Bolt", sojourners).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            withClue("it died, and the opponent's Grizzly Bears is exiled") {
                game.isInGraveyard(1, "Grixis Sojourners") shouldBe true
                game.isInExile(2, "Grizzly Bears") shouldBe true
            }
        }
    }
}
