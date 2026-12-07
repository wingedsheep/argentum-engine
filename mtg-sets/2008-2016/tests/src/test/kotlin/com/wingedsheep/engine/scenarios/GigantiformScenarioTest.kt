package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Gigantiform (ZEN #162) — Kicker {4} Aura: enchanted creature has base P/T 8/8 and trample; when it
 * enters kicked, you may search for another Gigantiform and put it onto the battlefield. The fetched
 * copy isn't cast, so its host is chosen as it enters and may have shroud (2009-10-01 ruling).
 */
class GigantiformScenarioTest : ScenarioTestBase() {
    init {
        test("unkicked, enchanted creature is a base 8/8 with trample and nothing is searched") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Gigantiform")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Gigantiform")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Gigantiform", bears).error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.state.projectedState.getPower(bears) shouldBe 8
            game.state.projectedState.getToughness(bears) shouldBe 8
            game.state.projectedState.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            game.findCardsInLibrary(1, "Gigantiform").size shouldBe 1
        }

        test("kicked, the fetched Gigantiform enters attached to a chosen creature, even one with shroud") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Gigantiform")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Deadly Insect")
                .withCardInLibrary(1, "Gigantiform")
                .withCardInLibrary(1, "Forest")
                .withLandsOnBattlefield(1, "Forest", 9)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val insect = game.findPermanent("Deadly Insect")!!
            val card = game.findCardsInHand(1, "Gigantiform").single()
            game.execute(
                CastSpell(game.player1Id, card, listOf(ChosenTarget.Permanent(bears)), declaredCostSlot = ChoiceSlot.KICKED)
            ).error shouldBe null
            game.resolveStack()

            // "You may search" — accept.
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true)
            val libraryCopy = game.findCardsInLibrary(1, "Gigantiform").single()
            game.selectCards(listOf(libraryCopy))

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseTargetsDecision>()
            decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(bears, insect)
            game.selectTargets(listOf(insect))

            game.findPermanents("Gigantiform").size shouldBe 2
            game.state.getEntity(libraryCopy)?.get<AttachedToComponent>()?.targetId shouldBe insect
            game.state.projectedState.getPower(insect) shouldBe 8
            game.state.projectedState.getToughness(insect) shouldBe 8
            game.state.projectedState.hasKeyword(insect, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 8
            game.hasPendingDecision() shouldBe false
        }
    }
}
