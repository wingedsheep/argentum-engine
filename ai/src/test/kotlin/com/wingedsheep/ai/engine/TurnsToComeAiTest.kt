package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.TurnsToCome
import com.wingedsheep.ai.insight.AiActionOption
import com.wingedsheep.ai.insight.AiInsightSink
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.handlers.effects.player.TakeExtraTurnExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.player.PendingExtraTurn
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An extra turn is a turn: the [TurnsToCome] evaluator term, behind [AiProfile.extraTurnsAreTurns].
 */
class TurnsToComeAiTest : ScenarioTestBase() {

    private val withoutFlag = AiProfile.LIVE.copy(id = "live-without-turns-to-come", extraTurnsAreTurns = false)

    private fun scene(configure: ScenarioBuilder.() -> Unit): TestGame = scenario().withPlayers()
        .withRngSeed(7)
        .apply(configure)
        .apply { repeat(20) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Swamp") } }
        .build()

    private fun choose(game: TestGame, profile: AiProfile = AiProfile.LIVE): Pair<GameAction, List<AiActionOption>> {
        var options = emptyList<AiActionOption>()
        val sink = AiInsightSink { _, insight -> if (insight.options.size > 1) options = insight.options }
        val action = AIPlayer.create(cardRegistry, game.player1Id, profile, insightSink = sink).chooseAction(game.state)
        return action to options
    }

    private fun score(state: GameState, player: EntityId): Double =
        TurnsToCome.score(state, state.projectedState, player)

    /** Our precombat main with [spell] in hand, the mana for it, and one Hill Giant. */
    private fun mainWith(spell: String, land: String = "Island", lands: Int = 5): TestGame = scene {
        withLandsOnBattlefield(1, land, lands)
        withCardOnBattlefield(1, "Hill Giant")
        withCardInHand(1, spell)
    }.advanceToPriority(1, Step.PRECOMBAT_MAIN)

    private fun board(): TestGame = scene {
        withCardOnBattlefield(1, "Hill Giant")
        withCardOnBattlefield(1, "Hill Giant")
    }.advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        for ((spell, lands) in listOf("Time Warp" to 5, "Walk the Aeons" to 6)) {
            test("$spell is cast for the extra turn; without the term the AI holds it") {
                val (before, _) = choose(mainWith(spell, lands = lands), withoutFlag)
                withClue("reproduction: chose $before") { before.shouldBeInstanceOf<PassPriority>() }
                val game = mainWith(spell, lands = lands)
                val (after, options) = choose(game)
                withClue("chose $after\n${options.joinToString("\n")}") {
                    after.shouldBeInstanceOf<CastSpell>()
                    game.state.getEntity(after.cardId)?.get<CardComponent>()?.name shouldBe spell
                    after.targets shouldBe listOf(ChosenTarget.Player(game.player1Id))
                }
            }
        }

        test("Final Fortune is not cast without a board that ends the game in the extra turn") {
            val (action, options) = choose(mainWith("Final Fortune", land = "Mountain", lands = 2))
            withClue("chose $action\n${options.joinToString("\n")}") { (action is CastSpell) shouldBe false }
        }

        test("an extra turn is worth a draw, an untap and a swing to its taker, the same against them") {
            val game = board()
            val state = TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id)
            val mine = score(state, game.player1Id)
            withClue("a draw and an untap, plus a share of six power at 20 life") {
                mine shouldBe ((TurnsToCome.DRAW + TurnsToCome.UNTAP_AND_LAND + 1.5) plusOrMinus 1e-9)
            }
            score(state, game.player2Id) shouldBe (-mine plusOrMinus 1e-9)

            val two = TakeExtraTurnExecutor.insertExtraTurn(state, game.player1Id)
            score(two, game.player1Id) shouldBeGreaterThan mine
        }

        test("the swing is worth more the closer it brings them to dying") {
            val game = board()
            val at20 = score(TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id), game.player1Id)
            val low = game.state.updateEntity(game.player2Id) {
                it.with(LifeTotalComponent(5))
            }
            score(TakeExtraTurnExecutor.insertExtraTurn(low, game.player1Id), game.player1Id) shouldBeGreaterThan at20
        }

        test("a turn without its untap step is worth less, and a lose-the-game turn without lethal is a loss") {
            val game = board()
            val plain = score(TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id), game.player1Id)
            val noUntap = score(
                TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id, PendingExtraTurn(skipUntapStep = true)),
                game.player1Id,
            )
            noUntap shouldBeLessThan plain
            score(
                TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id, PendingExtraTurn(loseAtEndStep = true)),
                game.player1Id,
            ) shouldBeLessThan -50.0
        }

        test("a skipped turn is the same turn taken away") {
            val game = board()
            val skipped = game.state.updateEntity(game.player1Id) { it.with(SkipNextTurnComponent(turns = 1)) }
            val taken = score(TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id), game.player1Id)
            score(skipped, game.player1Id) shouldBe (-taken plusOrMinus 1e-9)
        }

        test("an extra turn handed back for a hijacked one is no turn more") {
            val game = board()
            val hijacked = TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player2Id).updateEntity(game.player2Id) {
                it.with(PlayerTurnHijackedComponent(controllerId = game.player1Id))
            }
            score(hijacked, game.player1Id) shouldBe 0.0
        }

        test("Meditate's four cards are not worth the next turn; without the term the skip was free") {
            val (before, _) = choose(mainWith("Meditate", lands = 3), withoutFlag)
            withClue("reproduction: chose $before") { before.shouldBeInstanceOf<CastSpell>() }
            val (after, options) = choose(mainWith("Meditate", lands = 3))
            withClue("chose $after\n${options.joinToString("\n")}") { after.shouldBeInstanceOf<PassPriority>() }
        }

        test("a lose-the-game turn is lethal only past their blockers") {
            fun finalTurn(blockers: Int): Double {
                val game = scene {
                    withLifeTotal(2, 6)
                    repeat(3) { withCardOnBattlefield(1, "Hill Giant") }
                    repeat(blockers) { withCardOnBattlefield(2, "Grizzly Bears") }
                }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
                return score(
                    TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id, PendingExtraTurn(loseAtEndStep = true)),
                    game.player1Id,
                )
            }
            withClue("one blocker leaves six power for six life") { finalTurn(blockers = 1) shouldBeGreaterThan 50.0 }
            withClue("two leave three") { finalTurn(blockers = 2) shouldBeLessThan -50.0 }
        }

        test("a defender adds no swing") {
            fun extraTurn(defender: Boolean): Double {
                val game = scene {
                    if (defender) withCardOnBattlefield(1, "Carnivorous Plant")
                }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
                return score(TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id), game.player1Id)
            }
            extraTurn(defender = true) shouldBe (extraTurn(defender = false) plusOrMinus 1e-9)
        }

        test("an extra turn Ugin's Nexus would skip is worth nothing, and Time Warp is held") {
            fun game() = scene {
                withLandsOnBattlefield(1, "Island", 5)
                withCardOnBattlefield(1, "Hill Giant")
                withCardOnBattlefield(2, "Ugin's Nexus")
                withCardInHand(1, "Time Warp")
            }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val game = game()
            score(TakeExtraTurnExecutor.insertExtraTurn(game.state, game.player1Id), game.player1Id) shouldBe 0.0
            val (action, options) = choose(game)
            withClue("chose $action\n${options.joinToString("\n")}") { action.shouldBeInstanceOf<PassPriority>() }
        }
    }
}
