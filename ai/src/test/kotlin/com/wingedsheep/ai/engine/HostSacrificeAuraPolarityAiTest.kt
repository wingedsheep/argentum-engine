package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Enchanted creature's controller sacrifices it" (Parasitic Implant) is removal its victim carries
 * out, as is "target permanent's controller sacrifices it" (Reweave): HARMFUL. A host *we* sacrifice
 * (Breath of Fury, Thirsting Axe) is the price or drawback it always was.
 *
 * The decision it changes: with only our own creature to enchant, Parasitic Implant would eat it;
 * the AI no longer aims it there.
 */
class HostSacrificeAuraPolarityAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.requireCard(name)

    init {
        test("a host or target its own controller must sacrifice is read as harm") {
            for (name in listOf("Parasitic Implant", "Reweave")) {
                withClue(name) { TargetPolarityAnalyzer.forSpell(card(name)) shouldBe listOf(TargetPolarity.HARMFUL) }
            }
            AiReadingAudit.read(card("Parasitic Implant")).readFully shouldBe true
        }

        test("a host we sacrifice ourselves is not read as harm by that sacrifice") {
            TargetPolarityAnalyzer.forSpell(card("Breath of Fury")) shouldNotBe listOf(TargetPolarity.HARMFUL)
        }

        test("Parasitic Implant is not cast on our own creature") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Parasitic Implant")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val spell = game.state.getHand(game.player1Id).single()
            val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? CastSpell)?.cardId == spell }

            withClue("our Hill Giant is the only creature to enchant") {
                TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, IntentCatalog.of(cardRegistry)) shouldBe true
            }
        }
    }
}
