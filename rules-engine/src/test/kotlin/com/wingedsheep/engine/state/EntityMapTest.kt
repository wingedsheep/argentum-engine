package com.wingedsheep.engine.state

import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.ToxicComponent
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.random.Random

class EntityMapTest : FunSpec({
    fun id(n: Int) = EntityId.of("e$n")
    fun container(n: Int) = ComponentContainer.of(ToxicComponent(n))

    test("behaves like the ordered map it replaces, and never changes an earlier version") {
        val random = Random(7)
        var expected: Map<EntityId, ComponentContainer> = emptyMap()
        var actual = EntityMap.of(emptyMap())
        val versions = mutableListOf(actual to expected)
        repeat(2_000) { step ->
            val key = id(random.nextInt(150))
            if (random.nextInt(4) == 0) {
                expected = expected - key
                actual = actual.without(key)
            } else {
                expected = expected + (key to container(step))
                actual = actual.with(key, container(step))
            }
            if (step % 50 == 0) versions += actual to expected
        }
        for ((map, model) in versions) {
            map.size shouldBe model.size
            map.entries.map { it.key to it.value } shouldBe model.entries.map { it.key to it.value }
            for (n in 0 until 150) {
                map[id(n)] shouldBe model[id(n)]
                map.containsKey(id(n)) shouldBe model.containsKey(id(n))
            }
            (map == model) shouldBe true
            (model == map) shouldBe true
            map.hashCode() shouldBe model.hashCode()
        }
    }

    test("ids whose hashes collide stay apart, also after one is removed") {
        // "Aa" and "BB" have the same String.hashCode.
        val colliding = listOf("AaAa", "BBBB", "AaBB", "BBAa").map(EntityId::of)
        val map = colliding.foldIndexed(EntityMap.of(emptyMap())) { n, map, key -> map.with(key, container(n)) }
        colliding.forEachIndexed { n, key -> map[key] shouldBe container(n) }
        val without = map.without(colliding[1])
        without[colliding[1]] shouldBe null
        without.keys.toList() shouldBe colliding - colliding[1]
        without[colliding[3]] shouldBe container(3)
    }

    test("knows its emblems through every kind of change") {
        val emblem = ComponentContainer.of(EmblemSourceComponent("Test", "An emblem"))
        val random = Random(11)
        var map = EntityMap.of(emptyMap())
        repeat(1_000) { step ->
            val key = id(random.nextInt(12))
            map = when (random.nextInt(4)) {
                0 -> map.without(key)
                1 -> map.with(key, emblem)
                else -> map.with(key, container(step))
            }
            // Asked only sometimes, so the answer is carried over some changes and found afresh after others.
            if (random.nextInt(3) != 0) map.emblems shouldBe map.entries.filter { it.value == emblem }.map { it.key }
        }
    }
})
