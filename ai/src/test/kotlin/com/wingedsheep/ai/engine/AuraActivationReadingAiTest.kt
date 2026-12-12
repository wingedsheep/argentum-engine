package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Auras whose worth is an ability they activate on their host, in two shapes that went unread:
 *
 * - "{T}: Enchanted creature gets +2/-2 until end of turn" (Flowstone Embrace) trades one stat for
 *   the other. It kills, or it changes a fight, or it wears off having done nothing.
 * - "{T}: Tap enchanted creature. {T}: Untap enchanted creature." (Second Wind) helps or hurts its
 *   host as the Aura's controller chooses, so either side of the table is a sensible host.
 */
class AuraActivationReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "aura-activation", category = PuzzleCategory.NON_CREATURE_VALUATION,
                expectation = "Spend an Aura's activation where it buys something",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    private fun embraceOn(creature: String) = { s: ScenarioBuilder ->
        s.withPlayers()
            .withCardOnBattlefield(2, creature)
            .withCardAttachedTo(1, "Flowstone Embrace", creature)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            .build()
    }

    init {
        test("both Auras read fully") {
            for (name in listOf("Flowstone Embrace", "Second Wind")) {
                withClue(name) { AiReadingAudit.read(cardRegistry.getCard(name)!!).readFully shouldBe true }
            }
        }

        test("an Aura that can tap or untap its host is open to both sides") {
            for (name in listOf("Second Wind", "Freed from the Real")) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.getCard(name)!!) shouldBe listOf(TargetPolarity.FLEXIBLE)
                }
            }
        }

        test("+2/-2 on an opposing 2/2 kills it, whatever is left of the turn") {
            decide(embraceOn("Grizzly Bears")) { shouldActivate("Flowstone Embrace") }
        }

        test("+2/-2 on an opposing 3/3 after combat buys nothing, so the Aura stays untapped") {
            decide(embraceOn("Hill Giant")) { shouldNotActivate("Flowstone Embrace") }
        }

        test("+1/-1 or -1/+1 on an opposing X/1 after combat is still a kill") {
            decide({ s ->
                s.withPlayers()
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withCardAttachedTo(1, "Pemmin's Aura", "Savannah Lions")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                    .build()
            }) { shouldActivate("Pemmin's Aura") }
        }

        test("a pump from an Aura is not paid for once its host has no fight left") {
            decide({ s ->
                s.withPlayers()
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardAttachedTo(1, "Firebreathing", "Hill Giant")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                    .build()
            }) { shouldNotActivate("Firebreathing") }
        }

        test("haste is still granted to a fresh creature so it can attack, with or without a trade beside it") {
            for (granter in listOf("Goblin Motivator", "Flowstone Channeler")) {
                decide({ s ->
                    s.withPlayers()
                        .withTurnNumber(5)
                        .withCardOnBattlefield(1, granter)
                        .withCardOnBattlefield(1, "Hill Giant", summoningSickness = true)
                        .withLandsOnBattlefield(1, "Mountain", 2)
                        .withCardInHand(1, "Serra Angel")
                        .withCardInLibrary(1, "Mountain")
                        .withCardInLibrary(2, "Mountain")
                        .withLifeTotal(2, 4)
                        .withActivePlayer(1)
                        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                        .build()
                }) {
                    shouldActivate(granter)
                    shouldTarget("Hill Giant")
                }
            }
        }

        test("Second Wind goes on the opponent's best creature rather than our own") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Island", 3)
                    .withCardInHand(1, "Second Wind")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Serra Angel")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .build()
            }) {
                shouldCast("Second Wind")
                shouldTarget("Serra Angel")
            }
        }
    }
}
