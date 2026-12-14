package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * An Aura's trigger about its own host names that host as the triggering entity, or as the damage's
 * source: "when enchanted creature is dealt damage, destroy it" is a curse, "whenever enchanted
 * creature attacks, it deals 2 damage to any target" a weapon for our own attacker.
 */
class AttachedTriggerHostPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        fun reads(polarity: TargetPolarity, vararg names: String) = names.forEach { name ->
            test("$name's enchant slot reads $polarity") {
                val card = cardRegistry.requireCard(name)
                TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(polarity)
                val reading = AiReadingAudit.read(card)
                withClue("$reading") { reading.readFully shouldBe true }
            }
        }
        reads(
            TargetPolarity.HARMFUL,
            "Mire Blight", "Fatal Mutation", "Guilty Conscience", "Cracked Skull", "Sporogenic Infection",
        )
        // Taken out of combat, ours is rescued and theirs is stopped.
        reads(TargetPolarity.FLEXIBLE, "Imprison")
        reads(TargetPolarity.BENEFICIAL, "Extra Arms", "Infinite Authority", "Venom", "Ordeal of Purphoros")

        test("S.H.I.E.L.D. Spy Kit's untap of its attacking host reads fully") {
            AiReadingAudit.read(cardRegistry.requireCard("S.H.I.E.L.D. Spy Kit")).readFully shouldBe true
        }

        test("Extra Arms goes on our creature, not on the opponent's") {
            val result = runner.run(
                AiPuzzle(
                    id = "attached-attack-damage-aura", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "An attack-trigger damage Aura enchants our own creature", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Mountain", 5)
                            .withCardInHand(1, "Extra Arms")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .build()
                    },
                    check = {
                        shouldCast("Extra Arms")
                        shouldTarget("Grizzly Bears")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
