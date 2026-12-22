package com.wingedsheep.engine.state

import com.wingedsheep.engine.state.components.identity.ToxicComponent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveAtLeastSize
import io.kotest.matchers.shouldBe
import kotlin.random.Random

class ComponentMapTest : FunSpec({
    // More types than the summary has bits, so some of them have to share one.
    val types: List<Class<*>> = generateSequence<Class<*>>(Int::class.java) { it.arrayType() }.take(100).toList()

    test("behaves like the ordered map it replaces, and never changes an earlier version") {
        types.shouldHaveAtLeastSize(65)
        val random = Random(7)
        var expected: Map<Class<*>, Component> = emptyMap()
        var actual = ComponentMap.EMPTY
        val versions = mutableListOf(actual to expected)
        repeat(3_000) { step ->
            val type = types[random.nextInt(types.size)]
            if (random.nextInt(3) == 0) {
                expected = expected - type
                actual = actual.without(type)
            } else {
                expected = expected + (type to ToxicComponent(step))
                actual = actual.with(type, ToxicComponent(step))
            }
            if (step % 50 == 0) versions += actual to expected
        }
        for ((map, model) in versions) {
            map.size shouldBe model.size
            map.entries.map { it.key to it.value } shouldBe model.entries.map { it.key to it.value }
            map.values.toList() shouldBe model.values.toList()
            for (type in types) {
                map.find(type) shouldBe model[type]
                map[type] shouldBe model[type]
                map.containsKey(type) shouldBe model.containsKey(type)
            }
            (map == model) shouldBe true
            (model == map) shouldBe true
            map.hashCode() shouldBe model.hashCode()
            ComponentMap.of(model).entries.map { it.key to it.value } shouldBe model.entries.map { it.key to it.value }
        }
    }

    test("removing an absent component returns the same container") {
        val container = ComponentContainer.of(ToxicComponent(1))
        (container.without<ZoneTestComponent>() === container) shouldBe true
        container.without<ToxicComponent>().isEmpty() shouldBe true
    }

    test("containers are equal by content, whatever the order") {
        val one = ComponentContainer.of(ToxicComponent(1), ZoneTestComponent)
        val other = ComponentContainer.of(ZoneTestComponent, ToxicComponent(1))
        one shouldBe other
        one.hashCode() shouldBe other.hashCode()
        (one == one.with(ToxicComponent(2))) shouldBe false
    }
})

private data object ZoneTestComponent : Component
