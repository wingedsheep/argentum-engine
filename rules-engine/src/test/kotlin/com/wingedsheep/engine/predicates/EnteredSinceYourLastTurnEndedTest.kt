package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.state.components.battlefield.EnteredOnTurnComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.state.components.player.LastTurnActivityComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `StatePredicate.EnteredSinceYourLastTurnEnded` (Premature Burial): a permanent's entry turn,
 * stamped from the entered-this-turn marker as each turn ends, against the asking player's
 * last-turn-ended record.
 */
class EnteredSinceYourLastTurnEndedTest : FunSpec({

    val evaluator = PredicateEvaluator(cardRegistry = null)

    fun createDriver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
    }

    /** A creature entering the battlefield now, as every real entry path marks it. */
    fun GameTestDriver.enter(player: EntityId): EntityId =
        putCreatureOnBattlefield(player, "Centaur Courser").also { addComponent(it, EnteredThisTurnComponent) }

    fun GameTestDriver.since(asker: EntityId, entity: EntityId): Boolean =
        evaluator.matchesStatePredicate(
            state, entity, StatePredicate.EnteredSinceYourLastTurnEnded, PredicateContext(controllerId = asker)
        )

    test("each player's window opens when their own turn ends and covers every later turn") {
        val d = createDriver()
        val p1 = d.player1
        val p2 = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p1)

        val preGame = d.putCreatureOnBattlefield(p2, "Centaur Courser")
        val a = d.enter(p1)
        withClue("nobody has finished a turn: every entry counts, an unrecorded permanent doesn't") {
            d.since(p1, a) shouldBe true
            d.since(p2, a) shouldBe true
            d.since(p1, preGame) shouldBe false
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p2)
        val endedTurn = d.state.turnNumber - 1
        withClue("player 1's turn ended: its entries keep their turn number past the untap step") {
            d.state.getEntity(a)?.get<EnteredOnTurnComponent>() shouldBe EnteredOnTurnComponent(endedTurn)
            d.state.getEntity(a)?.has<EnteredThisTurnComponent>() shouldBe false
            d.state.getEntity(p1)?.get<LastTurnActivityComponent>()?.endedOnTurn shouldBe endedTurn
        }
        val b = d.enter(p2)
        d.since(p1, a) shouldBe false
        d.since(p1, b) shouldBe true
        withClue("player 2 hasn't finished a turn yet, so player 1's turn-1 entry still counts for them") {
            d.since(p2, a) shouldBe true
            d.since(p2, b) shouldBe true
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p1)
        val c = d.enter(p1)
        withClue("player 1's window: the opponent's turn and this one") {
            d.since(p1, a) shouldBe false
            d.since(p1, b) shouldBe true
            d.since(p1, c) shouldBe true
        }
        withClue("player 2's window: only what entered after their turn ended") {
            d.since(p2, a) shouldBe false
            d.since(p2, b) shouldBe false
            d.since(p2, c) shouldBe true
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p2)
        d.since(p1, b) shouldBe false
        d.since(p1, c) shouldBe false
        d.since(p2, c) shouldBe true
    }

    test("a permanent that leaves the battlefield sheds its entry turn (CR 400.7)") {
        val d = createDriver()
        val p1 = d.player1
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p1)
        val a = d.enter(p1)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)

        val left = ZoneMovementUtils.stripBattlefieldComponents(d.state.getEntity(a)!!)
        left.has<EnteredOnTurnComponent>() shouldBe false
        left.has<EnteredThisTurnComponent>() shouldBe false
    }

    test("a permanent that has left answers from its last-known entry turn (CR 608.2h)") {
        val d = createDriver()
        val p1 = d.player1
        val p2 = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p1)
        val a = d.enter(p1)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p2)

        val snapshot = captureLastKnown(d.state, a)
        d.replaceState(d.state.updateEntity(a) {
            ZoneMovementUtils.stripBattlefieldComponents(it).with(LastKnownPermanentComponent(snapshot))
        })
        d.moveToGraveyard(a)

        withClue("it entered during player 1's last turn, before player 2 has finished one") {
            d.since(p1, a) shouldBe false
            d.since(p2, a) shouldBe true
        }
    }
})
