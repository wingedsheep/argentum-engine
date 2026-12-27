package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class ProtectionRecursionAndTheftPolarityAiTest : ScenarioTestBase() {
    init {
        test("protection from colorless or a chosen color helps the creature it targets") {
            val giver = cardRegistry.getCard("Giver of Runes")!!
            TargetPolarityAnalyzer.forAbility(giver, giver.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("marking a future theft victim and taking a creature now both aim at opposing permanents") {
            val walker = cardRegistry.getCard("Geyadrone Dihada")!!
            for (ability in walker.script.activatedAbilities.take(2)) {
                TargetPolarityAnalyzer.forAbility(walker, ability) shouldBe listOf(TargetPolarity.HARMFUL)
            }
            withClue(walker.name) { AiReadingAudit.read(walker).readFully shouldBe true }
        }

        test("a return that gathers the target and its namesakes chooses the best creature card") {
            val spell = cardRegistry.getCard("Echoing Return")!!
            TargetPolarityAnalyzer.forSpell(spell) shouldBe listOf(TargetPolarity.BENEFICIAL)
            val game = scenario().withPlayers()
                .withTurnNumber(8)
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInHand(1, spell.name)
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(1, "Serra Angel")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val cast = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id).first {
                (it.action as? CastSpell)?.let { c -> game.state.getEntity(c.cardId)?.get<CardComponent>()?.name } == spell.name
            }
            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as CastSpell
            val returned = filled.targets.filterIsInstance<ChosenTarget.Card>().single().cardId
            game.state.getEntity(returned)?.get<CardComponent>()?.name shouldBe "Serra Angel"
        }
    }
}
