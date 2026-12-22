package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.OutriderEnKor
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Outrider en-Kor (TSP #31): "{0}: The next 1 damage that would be dealt to this creature this
 * turn is dealt to target creature you control instead."
 *
 * Covers the rulings: activations stack, the original source deals the redirected damage, a
 * departed target redirects nothing, and with several simultaneous sources the controller picks
 * whose damage moves.
 */
class OutriderEnKorScenarioTest : FunSpec({

    class Board(val driver: GameTestDriver, val me: EntityId, val outrider: EntityId, val courser: EntityId) {
        val opponent = driver.getOpponent(me)

        fun activateOn(target: EntityId) {
            driver.submitSuccess(
                ActivateAbility(
                    me, outrider, OutriderEnKor.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )
            driver.bothPass().error shouldBe null
        }

        /** Resolves a Lightning Bolt on [target], stopping at any replacement choice it raises. */
        fun bolt(target: EntityId): EntityId {
            val bolt = driver.putCardInHand(me, "Lightning Bolt")
            driver.giveMana(me, Color.RED, 1)
            driver.castSpell(me, bolt, listOf(target)).error shouldBe null
            driver.bothPass().error shouldBe null
            return bolt
        }

        /** Damage actually dealt, summed per (source, recipient). */
        fun damageDealt(): Map<Pair<EntityId?, EntityId>, Int> =
            driver.events.filterIsInstance<DamageDealtEvent>()
                .groupBy { it.sourceId to it.targetId }
                .mapValues { (_, dealt) -> dealt.sumOf { it.amount } }
    }

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(OutriderEnKor))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val outrider = driver.putCreatureOnBattlefield(me, "Outrider en-Kor")
        driver.removeSummoningSickness(outrider)
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        return Board(driver, me, outrider, courser)
    }

    test("one activation moves exactly 1 damage, dealt by the original source") {
        val board = setup()
        board.activateOn(board.courser)

        val bolt = board.bolt(board.outrider)

        board.damageDealt() shouldBe mapOf(
            (bolt to board.courser) to 1,
            (bolt to board.outrider) to 2,
        )
    }

    test("two activations move 2 damage from the same source, and the Outrider survives") {
        val board = setup()
        board.activateOn(board.courser)
        board.activateOn(board.courser)

        val bolt = board.bolt(board.outrider)
        val order = board.driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        order.playerId shouldBe board.me
        board.driver.submitDecision(board.me, OptionChosenResponse(order.id, 0)).error shouldBe null

        board.damageDealt() shouldBe mapOf(
            (bolt to board.courser) to 2,
            (bolt to board.outrider) to 1,
        )
        board.driver.findPermanent(board.me, "Outrider en-Kor") shouldBe board.outrider
    }

    test("nothing is redirected once the target has left the battlefield") {
        val board = setup()
        board.activateOn(board.courser)
        board.bolt(board.courser)
        board.driver.findPermanent(board.me, "Centaur Courser") shouldBe null

        val bolt = board.bolt(board.outrider)

        board.damageDealt()[bolt to board.outrider] shouldBe 3
        board.driver.findPermanent(board.me, "Outrider en-Kor") shouldBe null
    }

    test("blocked by two creatures, its controller chooses whose damage is redirected") {
        val board = setup()
        val driver = board.driver
        val smallBlocker = driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        val bigBlocker = driver.putCreatureOnBattlefield(board.opponent, "Force of Nature")
        board.activateOn(board.courser)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(board.me, listOf(board.outrider), board.opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(
            board.opponent,
            mapOf(smallBlocker to listOf(board.outrider), bigBlocker to listOf(board.outrider))
        ).error shouldBe null

        // Resolve the flanking triggers and walk into combat damage, up to the redirection choice.
        var steps = 0
        while (driver.pendingDecision !is ChooseNumberDecision && steps++ < 20) {
            when (driver.pendingDecision) {
                null -> driver.bothPass()
                is CombatResolutionDecision -> driver.confirmCombatDamage()
                else -> driver.autoResolveDecision()
            }
        }

        val choice = driver.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        choice.playerId shouldBe board.me
        // Pick Force of Nature's damage, whichever of the two sources the prompt asks about first.
        val fromAsked = if ("Force of Nature" in choice.prompt) 1 else 0
        driver.submitDecision(board.me, NumberChosenResponse(choice.id, fromAsked)).error shouldBe null

        val dealt = board.damageDealt()
        withClue("flanking shrank both blockers to 2 and 4 power; 1 of Force of Nature's 4 moved") {
            dealt[smallBlocker to board.outrider] shouldBe 2
            dealt[bigBlocker to board.outrider] shouldBe 3
            dealt[bigBlocker to board.courser] shouldBe 1
            dealt[smallBlocker to board.courser] shouldBe null
        }
    }
})
