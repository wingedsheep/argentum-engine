package com.wingedsheep.ai.engine

import com.wingedsheep.ai.insight.AiActionOption
import com.wingedsheep.ai.insight.AiInsightSink
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A play that flips a coin is worth the average of its outcomes, whatever the state's generator
 * would give — [AiProfile.coinFlipsWeighBothSides], read through Frenetic Sliver: "{0}: flip a coin.
 * If you win the flip, exile this permanent and return it at the beginning of the next end step. If
 * you lose the flip, sacrifice it."
 */
class CoinFlipDecisionAiTest : ScenarioTestBase() {

    private val withoutFlag = AiProfile.LIVE.copy(id = "live-without-coin-flips", coinFlipsWeighBothSides = false)

    private fun scene(seed: Long, configure: ScenarioBuilder.() -> Unit): TestGame = scenario().withPlayers()
        .withRngSeed(seed)
        .apply(configure)
        .apply { repeat(20) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Swamp") } }
        .build()

    private fun choose(game: TestGame, profile: AiProfile = AiProfile.LIVE): Pair<GameAction, List<AiActionOption>> {
        var options = emptyList<AiActionOption>()
        val sink = AiInsightSink { _, insight -> if (insight.options.size > 1) options = insight.options }
        val action = AIPlayer.create(cardRegistry, game.player1Id, profile, insightSink = sink).chooseAction(game.state)
        return action to options
    }

    private fun murderOnTheSliver(seed: Long): TestGame {
        val game = scene(seed) {
            withActivePlayer(2)
            withLandsOnBattlefield(2, "Swamp", 3)
            withCardOnBattlefield(1, "Frenetic Sliver")
            withCardInHand(2, "Murder")
        }.advanceToPriority(2, Step.PRECOMBAT_MAIN)
        game.castSpell(2, "Murder", game.findPermanent("Frenetic Sliver")).error shouldBe null
        return game.advanceToStackResponse(1)
    }

    init {
        test("a Sliver about to die flips for its life, however the coin will land") {
            val before = SEEDS.map { choose(murderOnTheSliver(it), withoutFlag).first is ActivateAbility }
            withClue("reproduction: read off the coming flip, so it varies by seed — $before") {
                before.toSet() shouldBe setOf(true, false)
            }
            for (seed in SEEDS) {
                val (action, options) = choose(murderOnTheSliver(seed))
                withClue("seed $seed chose $action\n${options.joinToString("\n")}") { action.shouldBeInstanceOf<ActivateAbility>() }
            }
        }

        test("one flip is enough: with the ability on the stack the AI lets it resolve") {
            for (seed in SEEDS) {
                val game = murderOnTheSliver(seed)
                game.execute(choose(game).first).error shouldBe null
                val (action, options) = choose(game)
                withClue("seed $seed chose $action\n${options.joinToString("\n")}") { action.shouldBeInstanceOf<PassPriority>() }
            }
        }

        test("a Sliver in no danger does not gamble itself") {
            // A guard, not a reproduction: the flag-off AI holds here too.
            val gambles = SEEDS.filter { seed ->
                val game = scene(seed) { withCardOnBattlefield(1, "Frenetic Sliver") }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
                choose(game).first is ActivateAbility
            }
            gambles.shouldContainExactly(emptyList())
        }
    }

    private companion object {
        val SEEDS = 1L..8L
    }
}
