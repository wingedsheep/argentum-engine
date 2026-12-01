package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Bludgeon Brawl hands each noncreature artifact "equip {X}" and "Equipped creature gets +X/+0"
 * through a granted static ability. The intent reader reads the granted ability as if printed, so
 * the enchantment is a pump, and the AI uses the equip ability its artifact gained.
 */
class BludgeonBrawlEquipAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("a granted 'Equipped creature gets +X/+0' reads as a pump") {
            CardIntentAnalyzer.analyze(cardRegistry.requireCard("Bludgeon Brawl")).tags shouldContain IntentTag.PUMP
        }

        test("the AI equips the artifact Bludgeon Brawl turned into an Equipment onto its creature") {
            val result = runner.run(
                AiPuzzle(
                    id = "bludgeon-brawl-equip", category = PuzzleCategory.ACTIVATED_ABILITIES,
                    expectation = "An artifact made an Equipment is equipped onto our creature", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withCardOnBattlefield(1, "Bludgeon Brawl")
                            .withCardOnBattlefield(1, "Howling Mine")
                            .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                            .withLandsOnBattlefield(1, "Mountain", 2)
                            .build()
                    },
                    check = {
                        shouldActivate("Howling Mine")
                        shouldTarget("Grizzly Bears")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
