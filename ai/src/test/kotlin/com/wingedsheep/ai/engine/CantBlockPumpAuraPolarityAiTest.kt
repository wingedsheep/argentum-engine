package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Enchanted creature gets +2/+2 and can't block" (Maniacal Rage, Undying Rage): the host keeps its
 * body and its attacks and loses only its blocks — the aggressive pump put on our own attacker. The
 * lost blocks are the power boost's price, as "attacks each combat if able" is beside Furor of the
 * Bitten's +2/+2, so the enchant slot reads [TargetPolarity.BENEFICIAL] and the intent is a pump,
 * not a Pacifism. Alone, or beside a shrink (Cast into Darkness's "-2/-0 and can't block"), it
 * stays the curse it was.
 *
 * Unread, the +2/+2 and the "can't block" combined to UNKNOWN and the card was valued as removal.
 */
class CantBlockPumpAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("a power boost that only costs the host its blocks reads as a gift") {
            listOf("Undying Rage", "Maniacal Rage").forEach { name ->
                val card = cardRegistry.getCard(name)!!
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.BENEFICIAL)
                    AiReadingAudit.read(card).readFully shouldBe true
                    val tags = CardIntentAnalyzer.analyze(card).tags
                    tags shouldContain IntentTag.PUMP
                    tags shouldNotContain IntentTag.NEUTRALIZE
                }
            }
            withClue("Copper Carapace: the same price on an Equipment") {
                CardIntentAnalyzer.analyze(cardRegistry.getCard("Copper Carapace")!!).tags shouldNotContain IntentTag.NEUTRALIZE
            }
            TargetPolarityAnalyzer.forSpell(cardRegistry.getCard("Cast into Darkness")!!) shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("Undying Rage goes on our own creature, not on the opponent's") {
            val result = runner.run(
                AiPuzzle(
                    id = "attack-drawback-aura", category = PuzzleCategory.SEQUENCING,
                    expectation = "Pump our own attacker", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Mountain", 3)
                            .withCardInHand(1, "Undying Rage")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .build()
                    },
                    check = {
                        shouldCast("Undying Rage")
                        shouldTarget("Grizzly Bears")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
