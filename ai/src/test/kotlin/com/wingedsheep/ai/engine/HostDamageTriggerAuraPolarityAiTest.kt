package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * An Aura's "whenever enchanted creature deals / is dealt damage" trigger names the host's
 * controller off the damage event — Ragged Veins' "its controller loses that much life" — so it is
 * a curse on the host; Spirit Link's "you gain that much life" and Keen Sense's "you may draw a
 * card" off its host's damage are gifts to a creature of ours.
 *
 * The decision it changes: with only our own creature to enchant, casting Ragged Veins would drain
 * ourselves, so the AI reads the cast as aimed only at the wrong side — and Spirit Link the reverse.
 */
class HostDamageTriggerAuraPolarityAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.requireCard(name)

    private fun aimsOnlyAtTheWrongSide(aura: String, land: String, ours: String?, theirs: String?, lands: Int = 2): Boolean {
        var builder = scenario()
            .withPlayers()
            .withActivePlayer(1)
            .withLandsOnBattlefield(1, land, lands)
            .withCardInHand(1, aura)
        if (ours != null) builder = builder.withCardOnBattlefield(1, ours)
        if (theirs != null) builder = builder.withCardOnBattlefield(2, theirs)
        val game = builder.build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
        val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id).first { action ->
            val spell = action.action as? CastSpell ?: return@first false
            game.state.getEntity(spell.cardId)?.get<CardComponent>()?.name == aura
        }
        return TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, IntentCatalog.of(cardRegistry))
    }

    init {
        test("draining the host's controller reads as a curse, gaining off its damage as a gift") {
            TargetPolarityAnalyzer.forSpell(card("Ragged Veins")) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(card("Ragged Veins")).readFully shouldBe true
            TargetPolarityAnalyzer.forSpell(card("Visions of Brutality")) shouldBe listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forSpell(card("Spirit Link")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(card("Spirit Link")).readFully shouldBe true
        }

        test("Ragged Veins on our only creature is aimed at the wrong side") {
            withClue("our Grizzly Bears is the only creature to enchant") {
                aimsOnlyAtTheWrongSide("Ragged Veins", "Swamp", ours = "Grizzly Bears", theirs = null) shouldBe true
            }
            withClue("the opponent's creature is a fine host") {
                aimsOnlyAtTheWrongSide("Ragged Veins", "Swamp", ours = null, theirs = "Grizzly Bears") shouldBe false
            }
        }

        test("a gain for us whenever the host blocks reads as a gift, so Favor of the Woods goes on our creature") {
            TargetPolarityAnalyzer.forSpell(card("Favor of the Woods")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(card("Favor of the Woods")).readFully shouldBe true
            withClue("the opponent's only creature blocks only when it suits them") {
                aimsOnlyAtTheWrongSide("Favor of the Woods", "Forest", ours = null, theirs = "Grizzly Bears", lands = 3) shouldBe true
            }
            withClue("our own creature is the host") {
                aimsOnlyAtTheWrongSide("Favor of the Woods", "Forest", ours = "Grizzly Bears", theirs = null, lands = 3) shouldBe false
            }
        }

        test("a card drawn whenever the host hits an opponent reads as a gift, so Keen Sense goes on our creature") {
            TargetPolarityAnalyzer.forSpell(card("Keen Sense")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(card("Keen Sense")).readFully shouldBe true
            TargetPolarityAnalyzer.forSpell(card("Curiosity")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            withClue("the opponent's creature never hits an opponent of ours") {
                aimsOnlyAtTheWrongSide("Keen Sense", "Forest", ours = null, theirs = "Grizzly Bears", lands = 1) shouldBe true
            }
            withClue("our own creature is the host") {
                aimsOnlyAtTheWrongSide("Keen Sense", "Forest", ours = "Grizzly Bears", theirs = null, lands = 1) shouldBe false
            }
        }

        test("Spirit Link on the opponent's only creature is aimed at the wrong side") {
            aimsOnlyAtTheWrongSide("Spirit Link", "Plains", ours = null, theirs = "Grizzly Bears") shouldBe true
        }
    }
}
