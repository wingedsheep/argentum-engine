package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.HostSplit
import com.wingedsheep.ai.engine.knowledge.HostTrait
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * An Aura whose conditional statics turn on the enchanted creature's color — Serra's Boon's "+1/+2 as
 * long as it's white. Otherwise, it gets -2/-1". Read once per kind of host, it is FLEXIBLE with a
 * [HostSplit] on white: a pump for our white creatures, a shrink for their other creatures.
 */
class HostColorAuraPolarityAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun boonCast(game: TestGame) =
        GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id).first { action ->
            val spell = action.action as? CastSpell ?: return@first false
            game.state.getEntity(spell.cardId)?.get<CardComponent>()?.name == BOON
        }

    private fun board(ours: List<String>, theirs: List<String>) = scenario()
        .withPlayers()
        .withTurnNumber(6)
        .withActivePlayer(1)
        .withLandsOnBattlefield(1, "Plains", 3)
        .withCardInHand(1, BOON)
        .apply { ours.forEach { withCardOnBattlefield(1, it) } }
        .apply { theirs.forEach { withCardOnBattlefield(2, it) } }
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        test("Serra's Boon reads flexible, split by whether the host is white") {
            val card = cardRegistry.getCard(BOON)!!
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.FLEXIBLE)
            TargetPolarityAnalyzer.hostSplit(card) shouldBe
                HostSplit(HostTrait.Colored(Color.WHITE), TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(card)
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }

        test("Serra's Boon ranks our white creature and their nonwhite creature ahead of the wrong-side ones") {
            val game = board(ours = listOf(LIONS, "Grizzly Bears"), theirs = listOf(LIONS, "Grizzly Bears"))
            val action = boonCast(game)
            val rank = TargetSelection.ranker(game.state, action, game.player1Id, intents, polarityFromEffect = true)
            val candidates = TargetSelection.targetInfosFor(action)!!.single().validTargets
            val names = candidates.sortedByDescending(rank).map { id ->
                val name = game.state.getEntity(id)!!.get<CardComponent>()!!.name
                val side = if (TargetSelection.isOurs(game.state, id, game.player1Id)) "ours" else "theirs"
                "$name ($side)"
            }

            names.take(2) shouldContainExactlyInAnyOrder listOf("$LIONS (ours)", "Grizzly Bears (theirs)")
            TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, intents) shouldBe false
        }

        test("Serra's Boon with only our nonwhite creatures and their white creatures to enchant is held") {
            val game = board(ours = listOf("Grizzly Bears"), theirs = listOf(LIONS))
            withClue("-2/-1 on our Bears and +1/+2 on their Lions both help the opponent") {
                TargetSelection.aimsOnlyAtTheWrongSide(game.state, boonCast(game), game.player1Id, intents) shouldBe true
            }
        }
    }

    private companion object {
        const val BOON = "Serra's Boon"
        const val LIONS = "Savannah Lions"
    }
}
