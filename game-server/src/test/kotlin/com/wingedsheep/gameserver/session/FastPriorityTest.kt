package com.wingedsheep.gameserver.session

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.gameserver.ScenarioTestBase
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.session.GameSession.PriorityMode
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import org.springframework.web.socket.WebSocketSession

class FastPriorityTest : ScenarioTestBase() {
    private fun session(game: TestGame) = GameSession(cardRegistry = cardRegistry).apply {
        val players = listOf(game.player1Id, game.player2Id).associateWith { seat ->
            val ws = mockk<WebSocketSession>(relaxed = true) { every { id } returns seat.value }
            PlayerSession(ws, seat, seat.value)
        }
        injectStateForTesting(game.state, players)
        players.keys.forEach { setPriorityMode(it, PriorityMode.FAST) }
    }

    private fun GameSession.advance() {
        repeat(40) {
            val result = advanceAutomaticPriority { _, _ -> false } ?: return
            check(result is GameSession.ActionResult.Success) { result }
        }
        error("Did not stop")
    }

    private fun GameSession.armed(id: EntityId) = when (val msg = createStateUpdate(id, emptyList())) {
        is ServerMessage.StateUpdate -> msg.nextResponseArmed
        is ServerMessage.StateDeltaUpdate -> msg.nextResponseArmed
        else -> error("Missing state")
    }

    private fun spell() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Forest", 2)
        .withCardInHand(2, "Counterspell")
        .withLandsOnBattlefield(2, "Island", 2)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build().apply { castSpell(1, "Grizzly Bears") }

    init {
        test("Fast passes a playable Counterspell and returns to main") {
            val game = spell()
            val session = session(game)
            session.advance()
            val state = session.getStateForTesting()!!
            state.priorityPlayerId shouldBe game.player1Id
            state.stack.size shouldBe 0
            state.step shouldBe Step.PRECOMBAT_MAIN
        }

        test("Next response survives other seats, consumes on delivery and holds over refresh") {
            val game = spell()
            val (alice, bob) = game.player1Id to game.player2Id
            val session = session(game)
            val turn = game.state.turnNumber
            session.setNextResponse(bob, true, turn)
            session.armed(bob) shouldBe true
            session.advance()
            session.getStateForTesting()!!.priorityPlayerId shouldBe bob
            session.getAutoPassPlayer() shouldBe null
            session.armed(bob) shouldBe false
            session.armed(bob) shouldBe false
            session.getAutoPassPlayer() shouldBe null
            // Arming while already prompted must apply to a later response.
            session.setNextResponse(bob, true, turn)
            session.armed(bob) shouldBe true
            session.executeAction(bob, PassPriority(bob))
            session.advance()
            session.getStateForTesting()!!.priorityPlayerId shouldBe alice
            session.armed(bob) shouldBe true
            session.setNextResponse(bob, false, turn)
            session.armed(bob) shouldBe false
        }

        test("tapping mana to pay for a response leaves the caught window open") {
            val game = spell()
            val session = session(game)
            val bob = game.player2Id
            session.setNextResponse(bob, true, game.state.turnNumber)
            session.advance()
            session.armed(bob) shouldBe false
            val tap = session.getLegalActions(bob).first { it.isManaAbility }.action
            check(session.executeAction(bob, tap) is GameSession.ActionResult.Success)
            session.getAutoPassPlayer() shouldBe null
            session.getStateForTesting()!!.stack.size shouldBe 1
        }

        test("switching to Fast while responding cannot silently release the current spell") {
            val game = spell()
            val session = session(game)
            val bob = game.player2Id
            session.setPriorityMode(bob, PriorityMode.STOPS)
            session.advance()
            session.createStateUpdate(bob, emptyList())
            session.setPriorityMode(bob, PriorityMode.FAST)
            session.advance()
            session.getStateForTesting()!!.priorityPlayerId shouldBe bob
            session.getStateForTesting()!!.stack.size shouldBe 1
        }

        test("stale requests are ignored and changing mode disarms") {
            val game = spell()
            val session = session(game)
            val bob = game.player2Id
            session.setNextResponse(bob, true, game.state.turnNumber - 1)
            session.armed(bob) shouldBe false
            session.setNextResponse(bob, true, game.state.turnNumber)
            session.setPriorityMode(bob, PriorityMode.AUTO)
            session.setPriorityMode(bob, PriorityMode.FAST)
            session.armed(bob) shouldBe false
        }

        test("a step stop holds the spell, then clearing it preserves the displayed prompt") {
            val game = spell()
            val bob = game.player2Id
            val session = session(game)
            session.setStopOverrides(bob, emptySet(), setOf(Step.PRECOMBAT_MAIN))
            session.advance()
            session.getStateForTesting()!!.priorityPlayerId shouldBe bob
            session.createStateUpdate(bob, emptyList())
            session.setStopOverrides(bob, emptySet(), emptySet())
            session.getAutoPassPlayer() shouldBe null
            session.executeAction(bob, PassPriority(bob))
            session.advance()
            session.getStateForTesting()!!.stack.size shouldBe 0
        }

        test("Fast asks for both declarations and expires the unused stop when the turn changes") {
            val game = scenario().withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            val (alice, bob) = game.player1Id to game.player2Id
            val session = session(game)
            session.setNextResponse(alice, true, game.state.turnNumber)
            session.executeAction(alice, PassPriority(alice))
            session.advance()
            session.getStateForTesting()!!.step shouldBe Step.DECLARE_ATTACKERS
            val attacker = game.state.zones.getValue(ZoneKey(alice, Zone.BATTLEFIELD)).single()
            session.executeAction(alice, DeclareAttackers(alice, mapOf(attacker to bob)))
            session.advance()
            session.getStateForTesting()!!.step shouldBe Step.DECLARE_BLOCKERS
            session.getStateForTesting()!!.priorityPlayerId shouldBe bob
            session.executeAction(bob, DeclareBlockers(bob, emptyMap()))
            session.advance()
            session.getStateForTesting()!!.step shouldBe Step.POSTCOMBAT_MAIN
            session.armed(alice) shouldBe true
            session.executeAction(alice, PassPriority(alice))
            session.advance()
            session.getStateForTesting()!!.turnNumber shouldBe game.state.turnNumber + 1
            session.armed(alice) shouldBe false
        }
    }
}
