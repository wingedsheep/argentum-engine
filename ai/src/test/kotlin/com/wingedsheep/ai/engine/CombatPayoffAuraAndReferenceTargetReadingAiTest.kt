package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Three target readings the Rise of the Eldrazi batch taught the engine AI:
 *
 * - "Whenever enchanted creature attacks or blocks, you gain 4 life" (Luminous Wake): an Aura whose
 *   attached combat trigger only pays its own controller is cashed in when the host attacks or
 *   blocks — its controller's choice — so it goes on our creature, as the block-only Favor of the
 *   Woods already did.
 * - "Look at the top card of target player's library" (Merfolk Observer, Mishra's Bauble): a gather
 *   moved nowhere is information, read like a look at a hand — aimed at an opponent, intent
 *   [IntentTag.HIDDEN_INFO].
 * - "Draw cards equal to the number of cards in target opponent's hand" (Recurring Insight): the
 *   controller draws; the target is only counted, so its slot reads [TargetPolarity.FLEXIBLE] and
 *   the simulation weighs whose hand is fullest, as a token count sized by target players does.
 */
class CombatPayoffAuraAndReferenceTargetReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "combat-payoff-aura", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Put a combat-payoff Aura on our own creature", aiSeat = 1,
                position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    private fun readsFully(name: String) {
        val read = AiReadingAudit.read(cardRegistry.getCard(name)!!)
        withClue("$name: $read") { read.readFully shouldBe true }
    }

    init {
        test("Luminous Wake's attack-or-block life trigger is a gift, so it goes on our creature") {
            val wake = cardRegistry.getCard("Luminous Wake")!!
            TargetPolarityAnalyzer.forSpell(wake) shouldBe listOf(TargetPolarity.BENEFICIAL)
            readsFully("Luminous Wake")
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withCardInHand(1, "Luminous Wake")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Luminous Wake")
                shouldTarget("Grizzly Bears")
            }
        }

        test("a look at a target player's library top is hidden information aimed at an opponent") {
            for (name in listOf("Merfolk Observer", "Mishra's Bauble")) {
                val card = cardRegistry.getCard(name)!!
                val ability = card.script.triggeredAbilities.firstOrNull()
                val (effect, reqs) = if (ability != null) {
                    ability.effect to listOfNotNull(ability.targetRequirement)
                } else {
                    val activated = card.script.activatedAbilities.single()
                    activated.effect to activated.targetRequirements
                }
                withClue(name) {
                    TargetPolarityAnalyzer.forRequirements(effect, reqs) shouldBe listOf(TargetPolarity.HARMFUL)
                    CardIntentAnalyzer.analyzeEffect(effect, reqs).tags shouldContain IntentTag.HIDDEN_INFO
                }
                readsFully(name)
            }
        }

        test("Recurring Insight's opponent is only counted: the slot is the simulation's to weigh") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.getCard("Recurring Insight")!!) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
            readsFully("Recurring Insight")
        }
    }
}
