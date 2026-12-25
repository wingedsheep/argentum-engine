package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.ShapeOfTheWiitigo
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ShapeOfTheWiitigoScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(ShapeOfTheWiitigo)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.bear(controller: EntityId) =
        putCreatureOnBattlefield(controller, "Grizzly Bears").also(::removeSummoningSickness)

    fun GameTestDriver.counters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.run(effect: Effect, targets: List<EntityId> = emptyList()) {
        val result = services.effectExecutorRegistry.execute(state, effect,
            EffectContext(sourceId = null, controllerId = player1, targets = targets.map { ChosenTarget.Permanent(it) }))
        result.error shouldBe null
        replaceState(result.state)
    }

    /** player1 casts the Aura on [host], which gets its six counters. */
    fun GameTestDriver.enchant(host: EntityId): EntityId {
        val aura = putCardInHand(player1, "Shape of the Wiitigo")
        giveMana(player1, Color.GREEN, 6)
        castSpell(player1, aura, listOf(host)).error shouldBe null
        bothPass()
        bothPass()
        counters(host) shouldBe 6
        return aura
    }

    /** [attacker] attacks this turn; [blocker], if any, blocks it. Damage is not dealt yet. */
    fun GameTestDriver.combat(attacker: EntityId, blocker: EntityId? = null) {
        val active = activePlayer!!
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(active, listOf(attacker), getOpponent(active)).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
        if (blocker != null) declareBlockers(getOpponent(active), mapOf(blocker to listOf(attacker))).error shouldBe null
    }

    fun GameTestDriver.resolveUpkeep() {
        passPriorityUntil(Step.UPKEEP, player1)
        bothPass()
        passPriorityUntil(Step.PRECOMBAT_MAIN, player1)
    }

    test("an unblocked attack counts once: the following upkeep removes a counter") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.enchant(bear)
        d.combat(bear)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 7
        d.resolveUpkeep()
        d.counters(bear) shouldBe 6
    }

    test("a block on the opponent's turn counts") {
        val d = driver()
        val bear = d.bear(d.player1)
        val attacker = d.bear(d.player2)
        d.enchant(bear)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.combat(attacker, blocker = bear)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 7
    }

    test("with no counter to remove, nothing happens") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.enchant(bear)
        d.run(Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 6, EffectTarget.ContextTarget(0)), listOf(bear))
        d.resolveUpkeep()
        d.counters(bear) shouldBe 0
        d.state.projectedState.getPower(bear) shouldBe 2
    }

    test("an opponent's creature is counted by the Aura controller's upkeeps") {
        val d = driver()
        val bear = d.bear(d.player2)
        d.enchant(bear)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.combat(bear)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 7
        // player2's own upkeep neither triggers the Aura nor ends the window.
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.counters(bear) shouldBe 7
        d.resolveUpkeep()
        d.counters(bear) shouldBe 6
    }

    test("an attack before the Aura arrived counts") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.combat(bear)
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.enchant(bear)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 7
    }

    test("an attack from before your last upkeep doesn't count") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.combat(bear)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.enchant(bear)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 5
    }

    test("a creature put onto the battlefield attacking didn't attack, even once blocked") {
        val d = driver()
        val leader = d.bear(d.player1)
        val blocker = d.bear(d.player2)
        val before = d.getCreatures(d.player1).toSet()
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(leader), d.player2).error shouldBe null
        d.run(Effects.CreateToken(2, 9, creatureTypes = setOf("Bear"), tapped = true, attacking = true))
        val token = (d.getCreatures(d.player1).toSet() - before).single()
        d.state.getEntity(token)!!.has<AttackingComponent>() shouldBe true
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(blocker to listOf(token))).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.enchant(token)
        d.resolveUpkeep()
        d.counters(token) shouldBe 5
    }

    test("counters stay when the Aura leaves, and an upkeep trigger already on the stack still finds the creature") {
        val d = driver()
        val bear = d.bear(d.player1)
        val aura = d.enchant(bear)
        d.combat(bear)
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.moveToGraveyard(aura)
        d.counters(bear) shouldBe 6
        d.bothPass()
        d.counters(bear) shouldBe 7
        d.resolveUpkeep()
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.resolveUpkeep()
        d.counters(bear) shouldBe 7
    }
})
