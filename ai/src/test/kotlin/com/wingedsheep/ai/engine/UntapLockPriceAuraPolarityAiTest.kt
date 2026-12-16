package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Enchanted creature gets +3/+3 and doesn't untap during its controller's untap step" (Leaden
 * Fists): the untap lock only bites once the host taps, so beside a gift the Aura gives outright it
 * is the gift's price — a pump for our own creature. Alone, or beside a tap on entry (Claustrophobia),
 * the lock is still the curse the Aura is for, and a granted way out (Sinking Feeling's "{1}, Put a
 * -1/-1 counter on this creature: Untap this creature") doesn't make it a gift.
 */
class UntapLockPriceAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("the readings: a pump with an untap lock is a gift; the lock alone stays a curse") {
            val fists = cardRegistry.getCard("Leaden Fists")!!
            TargetPolarityAnalyzer.forSpell(fists) shouldBe listOf(TargetPolarity.BENEFICIAL)
            withClue(AiReadingAudit.read(fists).toString()) { AiReadingAudit.read(fists).readFully shouldBe true }
            for (curse in listOf("Claustrophobia", "Sinking Feeling")) {
                withClue(curse) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.getCard(curse)!!) shouldBe listOf(TargetPolarity.HARMFUL)
                }
            }
        }

        test("Leaden Fists goes on our creature, not on the opponent's") {
            val result = runner.run(
                AiPuzzle(
                    id = "untap-lock-price-aura", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "A pump whose drawback is an untap lock goes on our own creature", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Island", 3)
                            .withCardInHand(1, "Leaden Fists")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .build()
                    },
                    check = {
                        shouldCast("Leaden Fists")
                        shouldTarget("Grizzly Bears")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
