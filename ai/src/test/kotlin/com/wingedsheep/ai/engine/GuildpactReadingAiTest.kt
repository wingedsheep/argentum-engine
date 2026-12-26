package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class GuildpactReadingAiTest : ScenarioTestBase() {
    private val magemarks = mapOf(
        "Beastmaster's Magemark" to "Forest", "Fencer's Magemark" to "Mountain",
        "Guardian's Magemark" to "Plains", "Infiltrator's Magemark" to "Island",
        "Necromancer's Magemark" to "Swamp",
    )
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("a Magemark benefits its own controller's creatures, including the new host") {
            for (name in magemarks.keys) {
                val card = cardRegistry.requireCard(name)
                withClue(card.name) {
                    TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.BENEFICIAL)
                    val reading = AiReadingAudit.read(card)
                    withClue(reading.toString()) { reading.readFully shouldBe true }
                }
            }
        }

        test("each Magemark ranks our creature ahead of the opponent's") {
            for ((name, land) in magemarks) {
                val game = scenario()
                    .withPlayers()
                    .withLandsOnBattlefield(1, land, 3)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInHand(1, name)
                    .build()
                    .advanceToPriority(1, Step.PRECOMBAT_MAIN)
                val player = game.player1Id
                val cast = GameSimulator(cardRegistry).getLegalActions(game.state, player).first { it.action is CastSpell }
                val rank = TargetSelection.ranker(game.state, cast, player, intents, polarityFromEffect = true)
                val candidates = TargetSelection.targetInfosFor(cast)!!.single().validTargets
                candidates.size shouldBe 2
                val ours = candidates.single { TargetSelection.isOurs(game.state, it, player) }
                val theirs = candidates.single { it != ours }
                withClue(name) { (rank(ours) > rank(theirs)) shouldBe true }
            }
        }

        test("damage aimed at the controller of a bound spell belongs on an opposing spell") {
            val card = cardRegistry.requireCard("Parallectric Feedback")
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(card).readFully shouldBe true
        }

        test("granting replicate enables spell copies") {
            CardIntentAnalyzer.analyze(cardRegistry.requireCard("Djinn Illuminatus")).tags shouldContain IntentTag.SPELL_COPY
        }

        test("giving away our permanents is a transfer of control") {
            val card = cardRegistry.requireCard("Sky Swallower")
            val tags = CardIntentAnalyzer.analyze(card).tags
            tags shouldContain IntentTag.CONTROL_TRANSFER
            tags shouldNotContain IntentTag.REMOVAL
            val reading = AiReadingAudit.read(card)
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }
    }
}
