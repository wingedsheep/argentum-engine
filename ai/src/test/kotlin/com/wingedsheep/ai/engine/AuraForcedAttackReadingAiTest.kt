package com.wingedsheep.ai.engine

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
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Enchanted creature attacks each combat if able" ([com.wingedsheep.sdk.scripting.MustAttack]
 * scoped to the Aura's host). On an Aura that gives nothing else (Bloodshed Fever) the polarity
 * reader aims it at an opponent's creature and the card reads as an [IntentTag.FORCED_ATTACK], the
 * lasting form of Nettling Imp's mark. Beside a gift (Furor of the Bitten's +2/+2) it is the
 * gift's price, not a forced attack.
 */
class AuraForcedAttackReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.requireCard(name)
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "aura-forced-attack", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Put a must-attack Aura on the opponent's creature", aiSeat = 1,
                position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("an Aura that only forces its host to attack is aimed at an opponent's creature and reads as a forced attack") {
            val fever = card("Bloodshed Fever")
            TargetPolarityAnalyzer.forSpell(fever) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(fever).tags shouldContain IntentTag.FORCED_ATTACK
        }

        test("a must-attack price beside a pump is not a forced attack") {
            CardIntentAnalyzer.analyze(card("Furor of the Bitten")).tags shouldNotContain IntentTag.FORCED_ATTACK
        }

        test("Bloodshed Fever goes on the opponent's creature, not our own") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInHand(1, "Bloodshed Fever")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Bloodshed Fever")
                shouldTarget("Hill Giant")
            }
        }
    }
}
