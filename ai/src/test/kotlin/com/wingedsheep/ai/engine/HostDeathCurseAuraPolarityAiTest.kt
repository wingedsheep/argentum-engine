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
 * An Aura whose only host effect is "when enchanted creature dies, that creature's controller loses
 * life equal to its toughness" (Banewasp Affliction) — or takes that much damage (Creature Bond) —
 * punishes whoever controlled the creature. On our own creature it drains us, so the enchant slot
 * is a curse, aimed at the opponent's side. Beside a gift (Impending Doom's +3/+3) it is the gift's
 * price instead, as a must-attack drawback is.
 *
 * The decision it changes: Banewasp Affliction with only our own creature to enchant reads as
 * aimed at the wrong side, so the AI holds it for an opponent's creature.
 */
class HostDeathCurseAuraPolarityAiTest : ScenarioTestBase() {

    private fun aimsOnlyAtTheWrongSide(ours: String?, theirs: String?): Boolean {
        var builder = scenario()
            .withPlayers()
            .withActivePlayer(1)
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withCardInHand(1, "Banewasp Affliction")
        if (ours != null) builder = builder.withCardOnBattlefield(1, ours)
        if (theirs != null) builder = builder.withCardOnBattlefield(2, theirs)
        val game = builder.build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
        val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id).first { action ->
            val spell = action.action as? CastSpell ?: return@first false
            game.state.getEntity(spell.cardId)?.get<CardComponent>()?.name == "Banewasp Affliction"
        }
        return TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, IntentCatalog.of(cardRegistry))
    }

    init {
        test("a death drain or burn on the dead creature's controller reads as a curse") {
            for (name in listOf("Banewasp Affliction", "Creature Bond")) {
                val card = cardRegistry.requireCard(name)
                withClue(name) { TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.HARMFUL) }
                val reading = AiReadingAudit.read(card)
                withClue("$reading") { reading.readFully shouldBe true }
            }
        }

        test("beside a gift the death burn is that gift's price, not a curse") {
            val card = cardRegistry.requireCard("Impending Doom")
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.BENEFICIAL)
            val reading = AiReadingAudit.read(card)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("Banewasp Affliction on our only creature is aimed at the wrong side") {
            withClue("our own Grizzly Bears is the only creature to enchant") {
                aimsOnlyAtTheWrongSide(ours = "Grizzly Bears", theirs = null) shouldBe true
            }
            withClue("the opponent's creature is the right host") {
                aimsOnlyAtTheWrongSide(ours = null, theirs = "Grizzly Bears") shouldBe false
            }
        }
    }
}
