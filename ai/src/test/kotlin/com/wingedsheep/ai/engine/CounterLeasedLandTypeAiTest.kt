package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.blb.cards.ElugeTheShoreslessSea
import com.wingedsheep.mtg.sets.definitions.lrw.cards.AquitectsWill
import com.wingedsheep.mtg.sets.definitions.mrd.cards.QuicksilverFountain
import com.wingedsheep.mtg.sets.definitions.ons.cards.Aurification
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A counter that only times a land-type change ("It's an Island … for as long as it has a flood
 * counter on it"), or whose bearers the card's own static affects (Aurification's gold counter),
 * reads as what it does to the permanent carrying it.
 */
class CounterLeasedLandTypeAiTest : ScenarioTestBase() {
    init {
        test("Eluge's flooded land is a gift: its discount counts our own") {
            ElugeTheShoreslessSea.script.triggeredAbilities.forEach { trigger ->
                TargetPolarityAnalyzer.forRequirements(
                    trigger.effect, trigger.allTargetRequirements, source = ElugeTheShoreslessSea,
                ) shouldBe listOf(TargetPolarity.BENEFICIAL)
            }
        }

        test("Aquitect's Will keeps both sides open") {
            TargetPolarityAnalyzer.forRequirements(
                AquitectsWill.script.spellEffect!!, AquitectsWill.script.targetRequirements, source = AquitectsWill,
            ) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }

        test("Aurification's gold counter locks a creature down") {
            CardIntentAnalyzer.analyze(Aurification).tags shouldContain IntentTag.NEUTRALIZE
        }

        test("every ability of these cards is read") {
            listOf(ElugeTheShoreslessSea, QuicksilverFountain, Aurification, AquitectsWill)
                .filterNot { AiReadingAudit.read(it).readFully }.map { it.name } shouldBe emptyList()
        }

        test("the AI floods its own land with Eluge") {
            val game = scenario().withPlayers().withActivePlayer(1)
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withCardInHand(1, ElugeTheShoreslessSea.name)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpell(1, ElugeTheShoreslessSea.name).error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision as ChooseTargetsDecision
            val response = AIPlayer.create(cardRegistry, game.player1Id)
                .respondToDecision(game.state, decision) as TargetsResponse

            val land = response.selectedTargets.values.flatten().single()
            game.state.projectedState.getController(land) shouldBe game.player1Id
        }
    }
}
