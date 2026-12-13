package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.damage.DamageReplacementChain
import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.FloatingEffectData
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffects
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.DamageCantBePrevented
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.SetMinimumDamage
import com.wingedsheep.sdk.scripting.events.AmountFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Absorb N (CR 702.64): "If a source would deal damage to this creature, prevent N of that damage."
 */
class AbsorbKeywordTest : FunSpec({

    fun body(name: String, vararg absorb: Int) = card(name) {
        manaCost = "{0}"
        typeLine = "Creature — Beast"
        power = 1
        toughness = 10
        absorb.forEach { keywordAbility(KeywordAbility.absorb(it)) }
    }

    fun rule(name: String, effect: ReplacementEffect) = card(name) {
        manaCost = "{0}"
        typeLine = "Enchantment"
        replacementEffect(effect)
    }

    fun grant(name: String, n: Int, type: String = "Enchantment") = card(name) {
        manaCost = "{0}"
        typeLine = type
        staticAbility {
            ability = GrantKeyword(KeywordAbility.grantedAbsorb(n), GroupFilter(GameObjectFilter.Permanent.withSubtype("Beast")))
        }
    }

    val plain = body("Absorb Test Plain")
    val two = body("Absorb Test Two", 2)
    val twice = body("Absorb Test Twice", 1, 2)
    val relic = card("Absorb Test Relic") {
        manaCost = "{0}"
        typeLine = "Artifact — Beast"
    }
    val grantOne = grant("Absorb Test Grant One", 1)
    val grantTwo = grant("Absorb Test Grant Two", 2)
    val doubler = rule("Absorb Test Doubler", DoubleDamage(appliesTo = EventPattern.DamageEvent()))
    val lock = rule("Absorb Test Lock", DamageCantBePrevented())
    val ward = rule("Absorb Test Ward", PreventDamage(amount = DynamicAmounts.fixed(1), appliesTo = EventPattern.DamageEvent()))
    val floor = rule("Absorb Test Floor", SetMinimumDamage(4, appliesTo = EventPattern.DamageEvent()))
    val bigWard = rule("Absorb Test Big Ward", PreventDamage(appliesTo = EventPattern.DamageEvent(amount = AmountFilter.AtLeast(3))))

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(plain, two, twice, relic, grantOne, grantTwo, doubler, lock, ward, bigWard, floor))
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.damageOn(id: EntityId) = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    fun GameTestDriver.bolt(target: EntityId) {
        giveMana(player1, Color.RED)
        castSpell(player1, putCardInHand(player1, "Lightning Bolt"), listOf(target)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.choose(text: String) {
        val choice = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        choice.playerId shouldBe player2
        val index = choice.options.indexOfFirst { it.contains(text, ignoreCase = true) }
        (index >= 0) shouldBe true
        submitDecision(player2, OptionChosenResponse(choice.id, index)).error shouldBe null
    }

    fun GameTestDriver.absorbValue(id: EntityId) = zones.predicateEvaluator.amounts.evaluate(
        state, DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.KeywordValue(Keyword.ABSORB)),
        EffectContext(sourceId = id, controllerId = player2)
    )

    fun GameTestDriver.instances(id: EntityId) = AbsorbInstances.of(state, state.projectedState, id, cardRegistry)

    /** Simultaneous damage from several sources to one creature, as dealt with no question asked. */
    fun GameTestDriver.simultaneous(target: EntityId, vararg amounts: Int): List<Int> {
        val batch = amounts.map { DamageReplacementChain.Instance(putCreatureOnBattlefield(player1, "Grizzly Bears"), target, it) }
        return DamageReplacementChain.resolve(zones, state, batch, inBatch = true)
            .shouldBeInstanceOf<DamageReplacementChain.Result.Done>().instances.map { it.amount }
    }

    test("CR 702.64a — absorb 2 prevents 2 of a source's damage, and no more than was dealt") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.bolt(target)
        d.damageOn(target) shouldBe 1
        d.simultaneous(target, 1) shouldBe emptyList()
    }

    test("CR 702.64b — it applies again to the same source's later damage") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.bolt(target)
        d.bolt(target)
        d.damageOn(target) shouldBe 2
    }

    test("CR 702.64b — it applies separately to each simultaneous source") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.simultaneous(target, 3, 4) shouldContainExactly listOf(1, 2)
    }

    test("CR 702.64c — printed, differently granted and identically granted instances all apply") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, twice.name)
        d.instances(target) shouldContainExactly listOf(1, 2)
        d.putPermanentOnBattlefield(d.player2, grantTwo.name)
        d.putPermanentOnBattlefield(d.player2, grantOne.name)
        d.putPermanentOnBattlefield(d.player2, grantOne.name)
        d.instances(target) shouldContainExactly listOf(1, 2, 1, 1, 2)
        AbsorbInstances.total(d.state, d.state.projectedState, target) shouldBe 7
        d.absorbValue(target) shouldBe 7
        d.simultaneous(target, 8) shouldContainExactly listOf(1)
    }

    test("CR 616.1 — the creature's controller may apply another replacement between two instances") {
        val results = listOf(
            listOf("Absorb 1", "Absorb 1") to 2,   // (3 - 1 - 1) * 2
            listOf("Absorb 1", "Doubler") to 3,    // (3 - 1) * 2 - 1
            listOf("Doubler") to 4,                // 3 * 2 - 1 - 1
        )
        for ((order, damage) in results) {
            val d = driver()
            val target = d.putCreatureOnBattlefield(d.player2, plain.name)
            repeat(2) { d.putPermanentOnBattlefield(d.player2, grantOne.name) }
            d.putPermanentOnBattlefield(d.player1, doubler.name)
            d.bolt(target)
            order.forEach { d.choose(it) }
            d.pendingDecision shouldBe null
            d.damageOn(target) shouldBe damage
        }
    }

    test("fixed preventions commute, so absorb beside another one asks nothing") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.putPermanentOnBattlefield(d.player2, ward.name)
        d.bolt(target)
        d.pendingDecision shouldBe null
        d.damageOn(target) shouldBe 0
    }

    test("an amount threshold makes the order matter, so the controller is asked") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.putPermanentOnBattlefield(d.player2, bigWard.name)
        d.bolt(target)
        d.choose("Absorb 2")
        // Reduced to 1, it no longer reaches the "3 or more" prevention.
        d.damageOn(target) shouldBe 1
    }

    test("a minimum that preventions fall below can be applied between them, so the controller is asked") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.putPermanentOnBattlefield(d.player2, ward.name)
        d.putPermanentOnBattlefield(d.player1, floor.name)
        val source = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val damage = listOf(DamageReplacementChain.Instance(source, target, 5))
        val first = DamageReplacementChain.resolve(d.zones, d.state, damage).shouldBeInstanceOf<DamageReplacementChain.Result.Ask>()
        val (absorbKey, wardKey) = first.optionKeys.partition { it.startsWith("absorb:") }.let { (a, w) -> a.single() to w.single() }
        // 5 - 2 = 3, and now the minimum competes with the ward.
        var state = DamageReplacementChain.record(first.state, first.choiceKey, absorbKey)
        val second = DamageReplacementChain.resolve(d.zones, state, damage).shouldBeInstanceOf<DamageReplacementChain.Result.Ask>()
        state = DamageReplacementChain.record(second.state, second.choiceKey, second.optionKeys.single { it != wardKey })
        // Raised to 4, then the ward takes 1.
        DamageReplacementChain.resolve(d.zones, state, damage)
            .shouldBeInstanceOf<DamageReplacementChain.Result.Done>().instances.map { it.amount } shouldContainExactly listOf(3)
    }

    test("CR 615.12 — absorb prevents nothing from damage that can't be prevented") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        d.putPermanentOnBattlefield(d.player1, lock.name)
        d.bolt(target)
        d.damageOn(target) shouldBe 3
    }

    test("a creature that loses all abilities loses printed absorb; a later grant doesn't revive it") {
        val d = driver()
        val target = d.putCreatureOnBattlefield(d.player2, two.name)
        fun float(modification: SerializableModification, timestamp: Long) = d.replaceState(d.state.addFloatingEffects(listOf(
            ActiveFloatingEffect(EntityId.generate(), FloatingEffectData(Layer.ABILITY, modification = modification,
                affectedEntities = setOf(target)), Duration.Permanent, controllerId = d.player2, sourceId = target, sourceName = null, timestamp = timestamp)
        )))
        float(SerializableModification.RemoveAllAbilities, 1_000_000)
        d.instances(target) shouldBe emptyList()
        float(SerializableModification.GrantKeyword(KeywordAbility.grantedAbsorb(1)), 1_000_001)
        d.instances(target) shouldContainExactly listOf(1)
        d.absorbValue(target) shouldBe 1
        d.bolt(target)
        d.damageOn(target) shouldBe 2
    }

    test("absorb reads \"this creature\": a noncreature permanent with it prevents nothing") {
        val d = driver()
        val id = d.putPermanentOnBattlefield(d.player2, relic.name)
        d.putPermanentOnBattlefield(d.player2, grantOne.name)
        d.state.projectedState.hasKeyword(id, Keyword.ABSORB) shouldBe true
        d.instances(id) shouldBe emptyList()
    }
})
