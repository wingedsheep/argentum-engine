package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m12.cards.VengefulPharaoh
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Vengeful Pharaoh (M12 #116) — "Whenever combat damage is dealt to you or a planeswalker you
 * control, if this card is in your graveyard, destroy target attacking creature, then put this card
 * on top of your library."
 *
 * Pins the graveyard trigger end to end and the card's rulings: it destroys an attacker and goes on
 * top of the library; damage to you and a planeswalker at once triggers it twice, the second doing
 * nothing once Pharaoh has left the graveyard; and a Pharaoh dying to the same combat damage doesn't
 * trigger.
 */
class VengefulPharaohScenarioTest : FunSpec({

    val walker = card("Test Pharaoh Walker") {
        manaCost = "{3}"; typeLine = "Planeswalker — Test"; startingLoyalty = 5; oracleText = ""
    }
    val bear = card("Test Pharaoh Bear") {
        manaCost = "{1}{G}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }
    val giant = card("Test Pharaoh Giant") {
        manaCost = "{4}{G}"; typeLine = "Creature — Giant"; power = 5; toughness = 5
    }

    // player1 (active) attacks; player2 owns Vengeful Pharaoh.
    fun createDriver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(VengefulPharaoh, walker, bear, giant))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        return d
    }

    fun GameTestDriver.bear(): EntityId =
        putCreatureOnBattlefield(player1, "Test Pharaoh Bear").also { removeSummoningSickness(it) }

    fun GameTestDriver.attack(attacks: Map<EntityId, EntityId>, blocks: Map<EntityId, List<EntityId>> = emptyMap()) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, attacks).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
        if (blocks.isEmpty()) declareNoBlockers(player2).error shouldBe null
        else declareBlockers(player2, blocks).error shouldBe null
        passPriorityUntil(Step.COMBAT_DAMAGE)
    }

    /**
     * Answer the n-th Pharaoh target prompt with the n-th of [targets] (the last one repeats) and
     * resolve the stack; returns how many triggers asked for a target.
     */
    fun GameTestDriver.resolveTargeting(targets: List<EntityId>): Int {
        var prompts = 0
        var guard = 0
        while (guard++ < 20) {
            val decision = state.pendingDecision
            if (decision is ChooseTargetsDecision) {
                submitTargetSelection(decision.playerId, listOf(targets[minOf(prompts, targets.lastIndex)])).error shouldBe null
                prompts++
                continue
            }
            if (state.stack.isEmpty()) return prompts
            bothPass()
        }
        return prompts
    }

    test("combat damage to you destroys the attacker and puts Pharaoh on top of your library") {
        val d = createDriver()
        val pharaoh = d.putCardInGraveyard(d.player2, "Vengeful Pharaoh")
        val a = d.bear()
        val b = d.bear()

        d.attack(mapOf(a to d.player2, b to d.player2))
        withClue("two creatures hitting you trigger it once") { d.resolveTargeting(listOf(a)) shouldBe 1 }

        d.state.getBattlefield() shouldNotContain a
        d.state.getBattlefield() shouldContain b
        d.state.getLibrary(d.player2).first() shouldBe pharaoh
        d.getGraveyard(d.player2) shouldNotContain pharaoh
    }

    test("damage to you and a planeswalker you control triggers twice; the second does nothing") {
        val d = createDriver()
        val pharaoh = d.putCardInGraveyard(d.player2, "Vengeful Pharaoh")
        val pw = d.putPermanentOnBattlefield(d.player2, "Test Pharaoh Walker")
        d.replaceState(d.state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 5)) })
        val a = d.bear()
        val b = d.bear()

        d.attack(mapOf(a to d.player2, b to pw))
        // Each trigger names a different attacker, so the second's target is still legal: only the
        // intervening "if" (Pharaoh no longer in the graveyard) stops it.
        d.resolveTargeting(listOf(a, b)) shouldBe 2

        val survivors = listOf(a, b).filter { it in d.state.getBattlefield() }
        withClue("only one attacker dies: the second trigger finds Pharaoh gone from the graveyard") {
            survivors.size shouldBe 1
        }
        d.state.getLibrary(d.player2).first() shouldBe pharaoh
    }

    test("the second trigger does nothing even if Pharaoh is back in the graveyard: it is a new object") {
        val d = createDriver()
        val pharaoh = d.putCardInGraveyard(d.player2, "Vengeful Pharaoh")
        val pw = d.putPermanentOnBattlefield(d.player2, "Test Pharaoh Walker")
        d.replaceState(d.state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 5)) })
        val a = d.bear()
        val b = d.bear()

        d.attack(mapOf(a to d.player2, b to pw))
        for (attacker in listOf(a, b)) {
            val decision = d.state.pendingDecision as ChooseTargetsDecision
            d.submitTargetSelection(decision.playerId, listOf(attacker)).error shouldBe null
        }
        d.state.stack.size shouldBe 2

        d.bothPass()
        d.state.getLibrary(d.player2).first() shouldBe pharaoh
        d.moveToGraveyard(pharaoh)
        d.bothPass()

        d.state.stack.size shouldBe 0
        listOf(a, b).count { it in d.state.getBattlefield() } shouldBe 1
        d.getGraveyard(d.player2) shouldContain pharaoh
    }

    test("a Pharaoh killed by the same combat damage doesn't trigger") {
        val d = createDriver()
        val blocker = d.putCreatureOnBattlefield(d.player2, "Vengeful Pharaoh")
        val giant = d.putCreatureOnBattlefield(d.player1, "Test Pharaoh Giant").also { d.removeSummoningSickness(it) }
        val b = d.bear()

        // The giant and Pharaoh trade while the bear hits you in the same combat damage step.
        d.attack(mapOf(giant to d.player2, b to d.player2), blocks = mapOf(blocker to listOf(giant)))

        withClue("Pharaoh died in this damage step and is in the graveyard now") {
            d.getGraveyard(d.player2) shouldContain blocker
        }
        withClue("it wasn't in the graveyard when the damage was dealt, so nothing triggered") {
            d.state.pendingDecision shouldBe null
            d.state.stack.size shouldBe 0
        }
        d.state.getBattlefield() shouldContain b
    }
})
