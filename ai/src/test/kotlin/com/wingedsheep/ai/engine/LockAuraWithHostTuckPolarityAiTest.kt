package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe

/**
 * Stay Hidden, Stay Silent — "tap enchanted creature", "doesn't untap", and "{4}{U}{U}: Shuffle
 * enchanted creature into its owner's library, then manifest dread" — is a lock-down that later
 * turns into a tuck. Every part of it hurts the creature it enchants, so it never goes on our own.
 *
 * Off a 2026-12-01 user report: the AI, facing only a warded Amalia Benavides Aguirre, cast it on
 * its own Spyglass Siren.
 */
class LockAuraWithHostTuckPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private val before = AiProfile.LIVE.copy(id = "live-without-misaimed-auras", misaimedAurasAreNoAsset = false)

    private fun wardedAmalia(s: ScenarioBuilder): TestGame = s.withPlayers()
        .withLandsOnBattlefield(1, "Island", 1)
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withCardInHand(1, "Stay Hidden, Stay Silent")
        .withCardOnBattlefield(1, "Spyglass Siren")
        .withCardOnBattlefield(2, "Amalia Benavides Aguirre")
        .build()

    private fun decide(
        position: (ScenarioBuilder) -> TestGame,
        profile: AiProfile = AiProfile.LIVE,
        check: PuzzleMove.() -> Unit,
    ) {
        val result = runner.run(
            AiPuzzle(
                id = "lock-aura-host-tuck", category = PuzzleCategory.LAST_CHANCE,
                expectation = "A lock-down Aura never goes on our own creature", aiSeat = 1,
                position = position, check = check,
            ),
            profile,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    /** What the evaluator makes of [aura], controlled by player 1 and attached to [hostOwner]'s [host]. */
    private fun auraValue(aura: String, hostOwner: Int, host: String): Double {
        val game = scenario().withPlayers()
            .withCardOnBattlefield(hostOwner, host)
            .withCardAttachedTo(1, aura, host)
            .build()
        val id = game.findPermanent(aura)!!
        return BoardPresence.permanentValue(
            game.state, game.state.projectedState, id, game.state.getEntity(id)!!.get<CardComponent>()!!,
            IntentCatalog.of(cardRegistry), AiProfile.LIVE.creatureValuation.copy(misaimedAurasAreNoAsset = true),
        )
    }

    init {
        test("the evaluator: an Aura is an asset only on the side it is meant for") {
            withClue("a curse on our own creature") {
                auraValue("Stay Hidden, Stay Silent", 1, "Grizzly Bears") shouldBe BoardPresence.MISAIMED_AURA_VALUE
            }
            withClue("a curse on theirs") {
                auraValue("Stay Hidden, Stay Silent", 2, "Grizzly Bears") shouldBeGreaterThanOrEqual 1.5
            }
            withClue("a gift on their creature") {
                auraValue("Sixth Sense", 2, "Grizzly Bears") shouldBe BoardPresence.MISAIMED_AURA_VALUE
            }
            withClue("a gift on ours") { auraValue("Sixth Sense", 1, "Grizzly Bears") shouldBeGreaterThanOrEqual 1.5 }
            withClue("a steal's host is ours because the Aura works") {
                auraValue("Spirit Away", 2, "Grizzly Bears") shouldBeGreaterThanOrEqual 1.5
            }
        }

        test("the reading: a curse on the creature it enchants") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.getCard("Stay Hidden, Stay Silent")!!) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("it goes on the opponent's creature, not on our own") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withCardInHand(1, "Stay Hidden, Stay Silent")
                    .withCardOnBattlefield(1, "Spyglass Siren")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Stay Hidden, Stay Silent")
                shouldTarget("Hill Giant")
            }
        }

        test("facing only a warded creature, it still never goes on our own") {
            decide(::wardedAmalia) { shouldNotTarget("Spyglass Siren") }
        }

        test("without the flag, the reported misplay: the lock goes on our own Siren") {
            decide(::wardedAmalia, before) {
                shouldCast("Stay Hidden, Stay Silent")
                shouldTarget("Spyglass Siren")
            }
        }
    }
}
