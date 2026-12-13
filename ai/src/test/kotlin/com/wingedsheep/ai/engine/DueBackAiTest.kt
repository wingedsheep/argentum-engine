package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.evaluation.DueBack
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.insight.AiActionOption
import com.wingedsheep.ai.insight.AiInsightSink
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A permanent exiled "until the next end step" is late, not lost: the [DueBack] evaluator term,
 * behind [AiProfile.exiledPermanentsComeBack].
 */
class DueBackAiTest : ScenarioTestBase() {

    private val withoutFlag = AiProfile.LIVE.copy(id = "live-without-due-back", exiledPermanentsComeBack = false)

    private fun scene(configure: ScenarioBuilder.() -> Unit): TestGame = scenario().withPlayers()
        .withRngSeed(7)
        .apply(configure)
        .apply { repeat(20) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Swamp") } }
        .build()

    private fun choose(game: TestGame, profile: AiProfile = AiProfile.LIVE): Pair<GameAction, List<AiActionOption>> {
        var options = emptyList<AiActionOption>()
        val sink = AiInsightSink { _, insight -> if (insight.options.size > 1) options = insight.options }
        val action = AIPlayer.create(cardRegistry, game.player1Id, profile, insightSink = sink).chooseAction(game.state)
        return action to options
    }

    private fun score(state: GameState, player: EntityId): Double =
        DueBack(IntentCatalog.of(cardRegistry)).score(state, state.projectedState, player)

    /** Seat 2's Murder on our Hill Giant, with Liberate and the mana for it in our hand. */
    private fun murderOnTheGiant(): TestGame {
        val game = scene {
            withActivePlayer(2)
            withLandsOnBattlefield(1, "Plains", 2)
            withLandsOnBattlefield(2, "Swamp", 3)
            withCardOnBattlefield(1, "Hill Giant")
            withCardInHand(1, "Liberate")
            withCardInHand(2, "Murder")
        }.advanceToPriority(2, Step.PRECOMBAT_MAIN)
        game.castSpell(2, "Murder", game.findPermanent("Hill Giant")).error shouldBe null
        return game.advanceToStackResponse(1)
    }

    /** Our main phase, with Liberate cast on our own [creature] and resolved. */
    private fun liberated(creature: String): TestGame {
        val game = scene {
            withLandsOnBattlefield(1, "Plains", 2)
            withCardOnBattlefield(1, creature)
            withCardInHand(1, "Liberate")
        }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
        game.castSpell(1, "Liberate", game.findPermanent(creature)).error shouldBe null
        game.resolveStack()
        game.state.getZone(game.player1Id, Zone.EXILE).size shouldBe 1
        return game
    }

    init {
        test("removal on our Hill Giant is answered with Liberate; without the term the Giant dies") {
            val (before, _) = choose(murderOnTheGiant(), withoutFlag)
            withClue("reproduction: chose $before") { before.shouldBeInstanceOf<PassPriority>() }
            val (after, options) = choose(murderOnTheGiant())
            withClue("chose $after\n${options.joinToString("\n")}") { after.shouldBeInstanceOf<CastSpell>() }
        }

        test("with nothing to answer, Liberate stays in hand") {
            val game = scene {
                withLandsOnBattlefield(1, "Plains", 2)
                withCardOnBattlefield(1, "Serra Angel")
                withCardInHand(1, "Liberate")
            }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val (action, options) = choose(game)
            withClue("chose $action\n${options.joinToString("\n")}") { (action is CastSpell) shouldBe false }
        }

        test("worth most of the creature in play to its owner, the same against its opponent, and nothing once back") {
            val inPlay = scene { withCardOnBattlefield(1, "Serra Angel") }.let { game ->
                val angel = game.findPermanent("Serra Angel")!!
                BoardPresence.permanentValue(
                    game.state, game.state.projectedState, angel,
                    game.state.getEntity(angel)!!.get<CardComponent>()!!, IntentCatalog.of(cardRegistry),
                )
            }
            val game = liberated("Serra Angel")
            val away = score(game.state, game.player1Id)
            away shouldBeGreaterThan inPlay / 2
            away shouldBeLessThan inPlay
            score(game.state, game.player2Id) shouldBe (-away plusOrMinus 1e-9)

            game.advanceToPriority(1, Step.END)
            game.resolveStack()
            withClue("the Angel is back") { (game.findPermanent("Serra Angel") != null) shouldBe true }
            score(game.state, game.player1Id) shouldBe 0.0
        }

        test("a creature that does something on entering is worth more on the way back") {
            val cloudkin = liberated("Cloudkin Seer").let { score(it.state, it.player1Id) }
            val vanilla = liberated("Wind Drake").let { score(it.state, it.player1Id) }
            cloudkin shouldBeGreaterThan vanilla
        }

        test("a whole side exiled by Sudden Disappearance counts for the player it returns to") {
            val game = scene {
                withLandsOnBattlefield(1, "Plains", 6)
                withCardOnBattlefield(2, "Serra Angel")
                withCardOnBattlefield(2, "Grizzly Bears")
                withCardInHand(1, "Sudden Disappearance")
            }.advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpellTargetingPlayer(1, "Sudden Disappearance", 2).error shouldBe null
            game.resolveStack()
            game.state.getZone(game.player2Id, Zone.EXILE).size shouldBe 2
            val both = score(game.state, game.player2Id)
            both shouldBeGreaterThan 0.0
            score(game.state, game.player1Id) shouldBe (-both plusOrMinus 1e-9)

            val (angel, bears) = game.state.getZone(game.player2Id, Zone.EXILE)
                .partition { game.state.getEntity(it)?.get<CardComponent>()?.name == "Serra Angel" }
            fun without(gone: List<EntityId>) =
                score(gone.fold(game.state) { s, id -> s.removeEntity(id) }, game.player2Id)
            withClue("each card is counted once, on its own") {
                without(angel) + without(bears) shouldBe (both plusOrMinus 1e-9)
            }
        }

        test("the further off the return, the less it is worth") {
            val game = liberated("Serra Angel")
            fun returningIn(turns: Int) = game.state.copy(
                delayedTriggers = game.state.delayedTriggers.map { it.copy(notBeforeTurn = game.state.turnNumber + turns) },
            ).let { score(it, game.player1Id) }
            returningIn(1) shouldBeLessThan returningIn(0)
            returningIn(2) shouldBeLessThan returningIn(1)

            withClue("'your next end step' during our own is two turns off in a two-player game") {
                val mine = game.state.copy(
                    delayedTriggers = game.state.delayedTriggers.map {
                        it.copy(notBeforeTurn = game.state.turnNumber + 1, fireOnPlayerId = game.player1Id)
                    },
                )
                score(mine, game.player1Id) shouldBe (returningIn(2) plusOrMinus 1e-9)
            }
        }
    }
}
