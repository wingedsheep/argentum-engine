package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Time counters are two-sided ([TargetPolarityAnalyzer.counterPolarity] reads them
 * [TargetPolarity.FLEXIBLE]): a turn of delay on a suspended card, a turn of life on a vanishing
 * permanent. Timebender's "remove two time counters from target permanent or suspended card" /
 * "put two time counters on …" keep both sides of the table eligible, and the simulation — whose
 * suspended-card term prices one fewer counter on ours, or one more on theirs, as a gain — picks.
 * Decision consumers already treated the previously unread slot the same way, so this pins the
 * choice the reading now names rather than proving a change in it.
 */
class TwoSidedTimeCountersAiTest : ScenarioTestBase() {

    private fun GameState.suspendedWith(card: EntityId, counters: Int): GameState = updateEntity(card) {
        it.with(SuspendedComponent).with(CountersComponent().withAdded(CounterType.TIME, counters))
    }

    private fun GameState.timeCounters(card: EntityId): Int =
        if (getEntity(card)?.has<SuspendedComponent>() == true) {
            getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0
        } else 0

    init {
        test("Timebender turned face up speeds up our suspended card or delays theirs, never the reverse") {
            val n = 3
            TargetPolarityAnalyzer.counterPolarity(CounterType.TIME) shouldBe TargetPolarity.FLEXIBLE

            val game = scenario().withPlayers()
                .withCardInHand(1, "Timebender")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInExile(1, "Ancestral Vision")
                .withCardInExile(2, "Ancestral Vision")
                .apply { repeat(5) { for (c in listOf("Island", "Grizzly Bears")) { withCardInLibrary(1, c); withCardInLibrary(2, c) } } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val mine = game.state.getZone(game.player1Id, Zone.EXILE).single()
            val theirs = game.state.getZone(game.player2Id, Zone.EXILE).single()
            // Three counters each: two off is a pile closer to a free cast, two on one further from it.
            game.state = game.state.suspendedWith(mine, n).suspendedWith(theirs, n)

            val bender = game.findCardsInHand(1, "Timebender").single()
            game.execute(CastSpell(game.player1Id, bender, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.execute(TurnFaceUp(game.player1Id, bender)).error shouldBe null

            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            val answers = mutableListOf<String>()
            var guard = 0
            while (game.state.pendingDecision?.playerId == game.player1Id && guard++ < 5) {
                val decision = game.state.pendingDecision!!
                val response = ai.respondToDecision(game.state, decision)
                answers += "$decision -> $response"
                game.execute(SubmitDecision(game.player1Id, response)).error shouldBe null
            }
            // Resolve Timebender's trigger only: P1 then P2 pass.
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null

            val mineAfter = game.state.timeCounters(mine)
            val theirsAfter = game.state.timeCounters(theirs)
            withClue("mine $n -> $mineAfter, theirs $n -> $theirsAfter\n${answers.joinToString("\n")}") {
                (mineAfter <= n && theirsAfter >= n) shouldBe true
                (mineAfter < n || theirsAfter > n) shouldBe true
            }
        }

        test("Timecrafting's X time counters read as the same two-sided move as Timebender's two") {
            val timecrafting = cardRegistry.requireCard("Timecrafting")
            AiReadingAudit.read(timecrafting).readFully shouldBe true
            TargetPolarityAnalyzer.forSpellModes(timecrafting, listOf(0)) shouldBe listOf(TargetPolarity.FLEXIBLE)
            TargetPolarityAnalyzer.forSpellModes(timecrafting, listOf(1)) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }
    }
}
