package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * [com.wingedsheep.sdk.scripting.effects.MassAnimateEffect] turns a whole group into creatures until
 * end of turn. Over our own permanents (Cyberdrive Awakener) it is attackers for this turn's fight,
 * a combat enhancement; over every player's (Titania's Song lingering after it leaves) it is the
 * board-wide type rewrite the enchantment itself was.
 *
 * The decision it supports: Cyberdrive Awakener is cast before combat, while the artifacts it
 * animates can still attack.
 */
class MassAnimateReadingAiTest : ScenarioTestBase() {
    init {
        test("animating our own group is a combat enhancement; animating everyone's is a type rewrite") {
            val ours = CardIntentAnalyzer.analyze(cardRegistry.requireCard("Cyberdrive Awakener")).tags
            ours shouldContain IntentTag.COMBAT_ENHANCEMENT
            ours shouldNotContain IntentTag.RECOLOR

            val everyones = CardIntentAnalyzer.analyze(cardRegistry.requireCard("Titania's Song")).tags
            everyones shouldContain IntentTag.RECOLOR
            everyones shouldNotContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("both cards read fully") {
            for (name in listOf("Cyberdrive Awakener", "Titania's Song")) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
            }
        }

        test("Cyberdrive Awakener is cast before combat to attack with the artifacts") {
            val result = PuzzleRunner(cardRegistry) { scenario() }.run(
                AiPuzzle(
                    id = "mass-animate", category = PuzzleCategory.NON_CREATURE_VALUATION,
                    expectation = "Animate the artifacts while they can still attack for lethal",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Island", 6)
                            .withCardInHand(1, "Cyberdrive Awakener")
                            .withCardOnBattlefield(1, "Mind Stone")
                            .withCardOnBattlefield(1, "Icy Manipulator")
                            .withLifeTotal(2, 8)
                            .withCardOnBattlefield(2, "Grizzly Bears")
                            .build()
                    },
                    check = { shouldCast("Cyberdrive Awakener") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
