package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Target creature gains flying until end of turn. Untap it." (Vault Skyward): the untap rides on
 * the keyword grant to the same creature — it readies that creature for this turn's fight, so the
 * spell is timed as Jump is, with a tapped creature judged as the untapped one it is about to be. The
 * untap itself outlives the turn: on our turn, a tapped creature of ours it readies blocks on theirs.
 */
class UntapBesideKeywordGrantAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private val vault by lazy { cardRegistry.requireCard("Vault Skyward").script.spellEffect!! }

    private fun board(s: ScenarioBuilder, active: Int, giantTapped: Boolean) = s.withPlayers()
        .withActivePlayer(active)
        .withLandsOnBattlefield(1, "Island", 4)
        .withCardOnBattlefield(1, "Hill Giant", tapped = giantTapped)
        .withCardInHand(1, "Vault Skyward")
        .withLandsOnBattlefield(2, "Swamp", 3)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .apply { repeat(4) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Swamp") } }
        .build()

    /**
     * The floor's verdict on Vault Skyward targeting Hill Giant. The giant is tapped here, after the
     * position has advanced, so that no untap step on the way untaps it first.
     */
    private fun buysNothing(game: TestGame, giantTapped: Boolean): Boolean {
        val giant = game.findPermanent("Hill Giant")!!
        val state = if (giantTapped) game.state.updateEntity(giant) { it.with(TappedComponent) } else game.state
        return ExpiringGrantWindow.castBuysNothing(
            state, game.player1Id, listOf(vault),
            listOf(ChosenTarget.Permanent(giant)),
            IntentCatalog.of(cardRegistry),
            readKeywordGrants = true,
        )
    }

    init {
        test("an untap of the granted creature rides on the grant: the whole spell reads as a keyword grant") {
            ExpiringGrantWindow.readsSpellKeywordGrant(vault) shouldBe true
        }

        test("a tapped creature it untaps on their turn can still block, so the grant can still be spent") {
            val game = board(scenario(), 2, giantTapped = false).also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
            game.state.activePlayerId shouldBe game.player2Id
            withClue("the untap readies the tapped Hill Giant to block their attack") { buysNothing(game, giantTapped = true) shouldBe false }
        }

        test("our precombat main: a tapped creature it untaps can still attack with flying") {
            val game = board(scenario(), 1, giantTapped = false).also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
            buysNothing(game, giantTapped = true) shouldBe false
        }

        test("our postcombat main: the untap outlives the turn, readying a tapped creature to block on theirs") {
            val game = board(scenario(), 1, giantTapped = false).also { it.advanceToPriority(1, Step.POSTCOMBAT_MAIN) }
            buysNothing(game, giantTapped = true) shouldBe false
        }

        test("our postcombat main: on an untapped creature neither the flying nor the untap buys anything") {
            val game = board(scenario(), 1, giantTapped = false).also { it.advanceToPriority(1, Step.POSTCOMBAT_MAIN) }
            buysNothing(game, giantTapped = false) shouldBe true
        }

        test("at their end step there is no fight left for the grant or the untap") {
            val game = board(scenario(), 2, giantTapped = false).also { it.advanceToPriority(1, Step.END) }
            buysNothing(game, giantTapped = true) shouldBe true
        }

        test("Vault Skyward is not cast at the opponent's end step") {
            val result = runner.run(
                AiPuzzle(
                    id = "untap-beside-keyword-grant",
                    category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "",
                    aiSeat = 1,
                    position = { s -> board(s, 2, giantTapped = true).also { it.advanceToPriority(1, Step.END) } },
                    check = { shouldNotCast("Vault Skyward") },
                ),
                AiProfile.LIVE,
            )
            withClue("flying and an untap at their end step have no fight left: chose ${result.move} — ${result.failure}") {
                result.passed shouldBe true
            }
        }
    }
}
