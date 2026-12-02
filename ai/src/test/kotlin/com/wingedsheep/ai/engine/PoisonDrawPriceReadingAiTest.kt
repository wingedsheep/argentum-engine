package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Poison counters on a target player are harm, as life loss is (Persuasive Interrogators' "target
 * opponent gets two poison counters"). Beside a draw they are not the mere price life is: "target
 * player draws three cards, loses 3 life, and gets three poison counters" (Caress of Phyrexia) is
 * cards for us or the finish on a poisoned opponent, so its slot is FLEXIBLE and the simulation
 * picks the player. Unread, the slot was UNKNOWN.
 */
class PoisonDrawPriceReadingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.requireCard(name)

    private fun decide(opponentPoison: Int, ownPoison: Int = 0, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "caress-$opponentPoison-$ownPoison", category = PuzzleCategory.LETHAL_DETECTION,
                expectation = "", aiSeat = 1,
                position = { s ->
                    s.withPlayers()
                        .withActivePlayer(1)
                        .withLandsOnBattlefield(1, "Swamp", 5)
                        .withCardInHand(1, "Caress of Phyrexia")
                        .apply { repeat(6) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Swamp") } }
                        .build()
                        .apply {
                            for ((player, poison) in listOf(player1Id to ownPoison, player2Id to opponentPoison)) {
                                if (poison > 0) state = state.updateEntity(player) {
                                    it.with(CountersComponent(mapOf(CounterType.POISON to poison)))
                                }
                            }
                        }
                        .advanceToPriority(1, Step.PRECOMBAT_MAIN)
                },
                check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("poison on a target player is harm") {
            val interrogators = card("Persuasive Interrogators")
            withClue("target opponent gets two poison counters") {
                val trigger = interrogators.script.triggeredAbilities.first { it.targetRequirement != null }
                TargetPolarityAnalyzer.forRequirements(trigger.effect, listOfNotNull(trigger.targetRequirement)) shouldBe
                    listOf(TargetPolarity.HARMFUL)
            }
            for (name in listOf("Persuasive Interrogators", "Venerated Rotpriest")) {
                withClue(name) { AiReadingAudit.read(card(name)).readFully shouldBe true }
            }
        }

        test("Vraska's -9 is not turned on ourselves when the opponent can't be targeted") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardOnBattlefield(1, "Vraska, Betrayal's Sting")
                .withCardOnBattlefield(2, "Leyline of Sanctity")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .build()
            val vraska = game.findPermanent("Vraska, Betrayal's Sting")!!
            game.state = game.state.updateEntity(vraska) { it.with(CountersComponent(mapOf(CounterType.LOYALTY to 9))) }
            game.advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val ultimate = card("Vraska, Betrayal's Sting").script.activatedAbilities.last()
            val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? ActivateAbility)?.let { a -> a.sourceId == vraska && a.abilityId == ultimate.id } == true }

            TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, IntentCatalog.of(cardRegistry)) shouldBe true
        }

        test("a draw priced in life and poison is two-sided; priced in life alone it stays a gift") {
            TargetPolarityAnalyzer.forSpell(card("Caress of Phyrexia")) shouldBe listOf(TargetPolarity.FLEXIBLE)
            TargetPolarityAnalyzer.forSpell(card("Sign in Blood")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(card("Caress of Phyrexia")).readFully shouldBe true
        }

        test("Caress of Phyrexia kills an opponent at seven poison") {
            decide(opponentPoison = 7) { shouldCast("Caress of Phyrexia"); shouldTargetOpponentFace() }
        }

        test("Caress of Phyrexia draws for its caster against an opponent without poison") {
            decide(opponentPoison = 0) { shouldCast("Caress of Phyrexia"); shouldTarget("you") }
        }

        test("Caress of Phyrexia is never drawn off our own tenth poison counter") {
            decide(opponentPoison = 0, ownPoison = 7) { shouldNotTarget("you") }
        }
    }
}
