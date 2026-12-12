package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.SuspendedCards
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.insight.AiActionOption
import com.wingedsheep.ai.insight.AiInsightSink
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A suspended card is a spell already paid for, on its way: the [SuspendedCards] evaluator term and
 * `Strategist.suspendCredit`, both behind [AiProfile.suspendedCardsAreComing].
 *
 * Without them a suspended card scored as a card and its mana thrown away, so the AI passed with
 * Ancestral Vision and an Island.
 */
class SuspendedCardsAiTest : ScenarioTestBase() {

    private val withoutFlag = AiProfile.LIVE.copy(id = "live-without-suspend", suspendedCardsAreComing = false)

    private fun board(islands: Int, vararg hand: String): TestGame = scenario().withPlayers()
        .withRngSeed(7)
        .withLandsOnBattlefield(1, "Island", islands)
        .withLandsOnBattlefield(2, "Plains", 2)
        .apply {
            hand.forEach { withCardInHand(1, it) }
            repeat(20) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Plains") }
        }
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    private fun choose(game: TestGame, profile: AiProfile = AiProfile.LIVE): Pair<GameAction, List<AiActionOption>> {
        var options = emptyList<AiActionOption>()
        val sink = AiInsightSink { _, insight -> if (insight.options.size > 1) options = insight.options }
        val action = AIPlayer.create(cardRegistry, game.player1Id, profile, insightSink = sink).chooseAction(game.state)
        return action to options
    }

    private fun suspend(game: TestGame, name: String, x: Int? = null): EntityId {
        val card = game.state.getZone(game.player1Id, Zone.HAND)
            .single { game.state.getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name == name }
        game.execute(SuspendCardFromHand(game.player1Id, card, xValue = x)).error shouldBe null
        return card
    }

    private fun GameState.withTimeCounters(card: EntityId, count: Int): GameState = updateEntity(card) {
        it.with(CountersComponent().withAdded(CounterType.TIME, count))
    }

    private fun score(state: GameState, player: EntityId): Double =
        SuspendedCards(IntentCatalog.of(cardRegistry)).score(state, state.projectedState, player)

    init {
        test("Ancestral Vision and an Island: suspends it with the flag, passes without it") {
            val game = board(islands = 1, "Ancestral Vision")
            val (before, _) = choose(game, withoutFlag)
            withClue("reproduction: chose $before") { before.shouldBeInstanceOf<PassPriority>() }
            val (after, options) = choose(game)
            withClue("chose $after\n${options.joinToString("\n")}") { after.shouldBeInstanceOf<SuspendCardFromHand>() }
        }

        test("two lands: Errant Ephemeron is suspended, not stranded") {
            val (action, options) = choose(board(islands = 2, "Errant Ephemeron"))
            withClue("chose $action\n${options.joinToString("\n")}") { action.shouldBeInstanceOf<SuspendCardFromHand>() }
        }

        test("seven lands: Errant Ephemeron is cast, not put four turns away") {
            val (action, options) = choose(board(islands = 7, "Errant Ephemeron"))
            withClue("chose $action\n${options.joinToString("\n")}") { action.shouldBeInstanceOf<CastSpell>() }
        }

        test("six lands and a seventh in hand: Errant Ephemeron waits for the cast next turn") {
            val game = board(islands = 6, "Errant Ephemeron", "Island")
            var action = choose(game).first
            // The land drop may come first; what follows it must still not be the suspend.
            if (action is com.wingedsheep.engine.core.PlayLand) {
                game.execute(action).error shouldBe null
                action = choose(game).first
            }
            withClue("chose $action") { (action is SuspendCardFromHand) shouldBe false }
        }

        test("Aeon Chronicler as the only card, so a 0/0 if cast: suspended for an X that can be paid") {
            val game = board(islands = 7, "Aeon Chronicler")
            val (action, options) = choose(game)
            withClue("chose $action\n${options.joinToString("\n")}") {
                action.shouldBeInstanceOf<SuspendCardFromHand>()
                game.execute(action).error shouldBe null
                game.state.getEntity(action.cardId)?.get<CountersComponent>()?.getCount(CounterType.TIME) shouldBe action.xValue
            }
        }

        test("the last counter comes off and the AI takes the free cast") {
            val game = board(islands = 1, "Ancestral Vision")
            val card = suspend(game, "Ancestral Vision")
            game.state = game.state.withTimeCounters(card, 1)
            val turn = game.state.turnNumber
            val players = listOf(game.player1Id, game.player2Id)
                .associateWith { AIPlayer.create(cardRegistry, it, AiProfile.LIVE) }
            var guard = 0
            while (game.state.getZone(game.player1Id, Zone.GRAVEYARD).isEmpty() && guard++ < 200) {
                val decision = game.state.pendingDecision
                val action = when {
                    decision != null ->
                        SubmitDecision(decision.playerId, players.getValue(decision.playerId).respondToDecision(game.state, decision))
                    else -> game.state.priorityPlayerId!!.let { players.getValue(it).chooseAction(game.state) }
                }
                withClue("$action") { game.execute(action).error shouldBe null }
            }
            withClue("turn $turn -> ${game.state.turnNumber}, after $guard steps") {
                game.state.getZone(game.player1Id, Zone.GRAVEYARD).contains(card) shouldBe true
            }
        }

        test("fewer counters are worth more, theirs count against us, and none is worth nothing") {
            val game = board(islands = 2, "Errant Ephemeron")
            val card = suspend(game, "Errant Ephemeron")
            val four = score(game.state, game.player1Id)
            four shouldBeGreaterThan 0.0
            score(game.state, game.player2Id) shouldBeLessThan 0.0
            score(game.state.withTimeCounters(card, 1), game.player1Id) shouldBeGreaterThan four
            score(game.state.updateEntity(card) { it.without<CountersComponent>() }, game.player1Id) shouldBe 0.0
        }

        test("a card that pays out per counter is worth more than its body alone") {
            val chronicler = board(islands = 7, "Aeon Chronicler")
            val card = suspend(chronicler, "Aeon Chronicler", x = 2)
            val two = score(chronicler.state, chronicler.player1Id)
            // The body alone gets cheaper by the wait; the draws along the way make up for it.
            val bodyOnly = score(chronicler.state.withTimeCounters(card, 1), chronicler.player1Id) * SuspendedCards.WAIT
            two shouldBeGreaterThan bodyOnly
        }
    }
}
