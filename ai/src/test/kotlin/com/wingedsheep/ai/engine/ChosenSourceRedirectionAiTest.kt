package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "The next 2 damage that a source of your choice would deal to you and/or permanents you control
 * this turn is dealt to any target instead" (Harm's Way) and its uncapped kin (Jade Monolith, Beacon
 * of Destiny): a redirection shield keyed to a source named on resolution.
 *
 * Reading: the shield is protection, its "any target" is where the damage lands (an opponent's
 * side), and it is timed like a prevention shield. Choice: the source named is the threat the shield
 * was raised against — the opposing spell on the stack — not the card worth keeping most.
 */
class ChosenSourceRedirectionAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("the chosen-source redirections read fully") {
            for (card in listOf("Harm's Way", "Jade Monolith", "Beacon of Destiny", "Kor Dirge")) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(card))
                withClue("$card: $reading") { reading.readFully shouldBe true }
            }
        }

        test("a redirection shield's destination is a harmful slot") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Harm's Way")) shouldBe listOf(TargetPolarity.HARMFUL)
            val inquisitor = cardRegistry.requireCard("Zealous Inquisitor")
            TargetPolarityAnalyzer.forAbility(inquisitor, inquisitor.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Kor Dirge")) shouldBe
                listOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
        }

        test("Kor Dirge turns their Lightning Bolt on our creature into one on theirs") {
            val result = runner.run(
                AiPuzzle(
                    id = "kor-dirge-answers-bolt", category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "Redirect the Bolt from our creature to theirs", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withActivePlayer(2)
                            .withCardOnBattlefield(1, "Hill Giant")
                            .withLandsOnBattlefield(1, "Swamp", 3)
                            .withCardInHand(1, "Kor Dirge")
                            .withCardOnBattlefield(2, "Trained Armodon")
                            .withLandsOnBattlefield(2, "Mountain", 1)
                            .withCardInHand(2, "Lightning Bolt")
                            .apply { repeat(4) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Mountain") } }
                            .build()
                            .also {
                                it.castSpell(2, "Lightning Bolt", it.findPermanent("Hill Giant")!!).error shouldBe null
                                it.passPriority().error shouldBe null
                            }
                    },
                    check = { shouldCast("Kor Dirge"); shouldTarget("Trained Armodon") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }

        test("Kor Dirge is held when no damage is coming") {
            val result = runner.run(
                AiPuzzle(
                    id = "kor-dirge-held", category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "A shield is spent only against damage", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withActivePlayer(1)
                            .withCardOnBattlefield(1, "Hill Giant")
                            .withLandsOnBattlefield(1, "Swamp", 3)
                            .withCardInHand(1, "Kor Dirge")
                            .withCardOnBattlefield(2, "Trained Armodon")
                            .apply { repeat(4) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Mountain") } }
                            .build()
                            .also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
                    },
                    check = { shouldNotCast("Kor Dirge") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }

        test("Harm's Way names their Lightning Bolt on the stack as the source") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Harm's Way")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInHand(2, "Lightning Bolt")
                .build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority().error shouldBe null
            game.castSpell(1, "Harm's Way", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null

            val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            val response = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).respondToDecision(game.state, decision)
            response.shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldContainExactly listOf(bolt)
        }
    }
}
