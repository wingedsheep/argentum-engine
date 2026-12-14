package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A creature can have the same triggered ability more than once — Strength of Will resolving twice,
 * or two copies of one Aura or lord. Each instance triggers on its own (CR 113.2c), and each folds
 * simultaneous events into one trigger carrying the total (CR 603.2c). One instance's trigger must
 * never be folded into the other's.
 */
class RepeatedAbilitySimultaneousEventTest : FunSpec({

    // Each instance gains 1 life, and only for a total of 4 — so the life gained counts the
    // instances that triggered with the right total: neither halved nor added together.
    fun gainOneForFour(id: String, on: TriggerSpec) = TriggeredAbility.create(
        id = AbilityId(id),
        trigger = on,
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.triggerDamageAmount(), ComparisonOperator.EQ, DynamicAmount.Fixed(4),
        ),
        effect = Effects.GainLife(1),
    )

    fun instant(name: String, onTarget: (EffectTarget) -> Effect) = card(name) {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = onTarget(target(TargetFilter.Creature)) }
    }

    fun creature(name: String, power: Int, toughness: Int, vararg keywords: Keyword) = card(name) {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        this.power = power
        this.toughness = toughness
        keywords(*keywords)
    }

    val damaged = gainOneForFour("test_damaged", Triggers.self.isDealtDamage())
    val will = instant("Give Damaged") { Effects.GrantTriggeredAbility(damaged, it) }
    val aura = card("Damaged Aura") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        staticAbility { ability = GrantTriggeredAbility(damaged) }
    }
    val banner = card("Damaged Banner") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantTriggeredAbility(damaged, GroupFilter(GameObjectFilter.Creature.youControl())) }
    }
    val giveDealer = instant("Give Dealer") {
        Effects.GrantTriggeredAbility(gainOneForFour("test_dealer", Triggers.self.dealsCombatDamage()), it)
    }
    val giveBatch = instant("Give Batch") {
        Effects.GrantTriggeredAbility(
            TriggeredAbility.create(
                trigger = Triggers.self.dealsDamage(Recipient.AnyCreature, batch = true),
                effect = Effects.GainLife(1),
            ),
            it,
        )
    }
    val giveCounterWatcher = instant("Give Counter Watcher") {
        Effects.GrantTriggeredAbility(
            TriggeredAbility.create(trigger = Triggers.self.getsCounters(), effect = Effects.GainLife(1)), it,
        )
    }
    val addCounters = instant("Add Counters") {
        Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, it) then Effects.AddCounters(CounterType.CHARGE, 1, it)
    }
    val wall = creature("Big Wall", 0, 8)
    val brittle = creature("Brittle Wall", 0, 3)
    val trampler = creature("Trampler", 4, 4, Keyword.TRAMPLE)
    val bear = creature("Bear", 2, 2)

    fun driver() = GameTestDriver().also { d ->
        d.registerCards(
            TestCards.all + listOf<CardDefinition>(
                will, aura, banner, giveDealer, giveBatch, giveCounterWatcher, addCounters, wall, brittle, trampler, bear,
            )
        )
        d.initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, target: EntityId? = null) {
        castSpell(player1, putCardInHand(player1, name), listOfNotNull(target)).error shouldBe null
        var guard = 0
        while (stackSize > 0 && guard++ < 20) bothPass()
        stackSize shouldBe 0
    }

    /** [attacker] gets [grants] cast on it, then attacks into [blockers] Bears; returns the life gained. */
    fun lifeFromCombat(attacker: String, blockers: Int, vararg grants: String): Int {
        val d = driver()
        val me = d.player1
        val them = d.getOpponent(me)
        val creature = d.putCreatureOnBattlefield(me, attacker)
        val bears = List(blockers) { d.putCreatureOnBattlefield(them, bear.name) }
        for (grant in grants) d.cast(grant, creature.takeIf { grant != banner.name })
        (bears + creature).forEach(d::removeSummoningSickness)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(creature), them).outcome shouldBe Outcome.Done
        d.bothPass()
        d.declareBlockers(them, bears.associateWith { listOf(creature) }).outcome shouldBe Outcome.Done
        d.passPriorityUntil(Step.END_COMBAT)
        return d.getLifeTotal(me) - 20
    }

    for (grant in listOf(will, aura, banner)) {
        test("${grant.name} twice: each instance triggers once with the total of two blockers' damage") {
            lifeFromCombat(wall.name, 2, grant.name) shouldBe 1
            lifeFromCombat(wall.name, 2, grant.name, grant.name) shouldBe 2
            lifeFromCombat(wall.name, 2, grant.name, grant.name, grant.name) shouldBe 3
        }
        test("${grant.name} twice: both instances trigger though the damage was lethal") {
            lifeFromCombat(brittle.name, 2, grant.name, grant.name) shouldBe 2
        }
    }

    test("the same ability from a spell, an Aura and a lord is three instances") {
        lifeFromCombat(wall.name, 2, will.name, aura.name, banner.name) shouldBe 3
    }

    test("deals combat damage twice: each instance triggers once, for one recipient or with the total of two") {
        lifeFromCombat(trampler.name, 0, giveDealer.name, giveDealer.name) shouldBe 2
        lifeFromCombat(trampler.name, 1, giveDealer.name, giveDealer.name) shouldBe 2
    }

    test("deals damage to one or more creatures twice: each instance triggers once") {
        lifeFromCombat(trampler.name, 2, giveBatch.name, giveBatch.name) shouldBe 2
    }

    test("gets counters twice: each instance triggers for each placement") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, wall.name)
        d.cast(giveCounterWatcher.name, creature)
        d.cast(addCounters.name, creature)
        val once = d.getLifeTotal(d.player1) - 20

        val e = driver()
        val twice = e.putCreatureOnBattlefield(e.player1, wall.name)
        repeat(2) { e.cast(giveCounterWatcher.name, twice) }
        e.cast(addCounters.name, twice)

        e.getLifeTotal(e.player1) - 20 shouldBe 2 * once
    }
})
