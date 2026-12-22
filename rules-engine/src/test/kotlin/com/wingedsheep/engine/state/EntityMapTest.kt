package com.wingedsheep.engine.state

import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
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

    test("changing many entities at once keeps the order, the lookups and what didn't change") {
        val map = (0 until 40).fold(EntityMap.of(emptyMap())) { map, n -> map.with(id(n), container(n)) }
        val changed = map.mapContainers { key, old -> if (key == id(3) || key == id(20)) container(99) else old }
        changed.keys.toList() shouldBe map.keys.toList()
        for (n in 0 until 40) changed[id(n)] shouldBe if (n == 3 || n == 20) container(99) else container(n)
        map[id(3)] shouldBe container(3)
        (map.mapContainers { _, old -> old } === map) shouldBe true
    }

    test("knows its emblems and tokens through every kind of change") {
        val emblem = ComponentContainer.of(EmblemSourceComponent("Test", "An emblem"))
        val token = ComponentContainer.of(TokenComponent)
        val random = Random(11)
        var map = EntityMap.of(emptyMap())
        repeat(1_000) { step ->
            val key = id(random.nextInt(12))
            map = when (random.nextInt(6)) {
                0 -> map.without(key)
                1 -> map.with(key, emblem)
                2 -> map.with(key, token)
                3 -> map.mapContainers { at, old -> if (at == key) token else old }
                else -> map.with(key, container(step))
            }
            // Asked only sometimes, so the answer is carried over some changes and found afresh after others.
            if (random.nextInt(3) != 0) map.emblems shouldBe map.entries.filter { it.value == emblem }.map { it.key }
            if (random.nextInt(3) != 0) map.tokens shouldBe map.entries.filter { it.value == token }.map { it.key }
        }
    }

    test("knows which component types are in use through every kind of change") {
        val pieces = listOf(TokenComponent, EmblemSourceComponent("Test", "An emblem"), ToxicComponent(1))
        val random = Random(13)
        var map = EntityMap.of(emptyMap())
        repeat(2_000) {
            val key = id(random.nextInt(4))
            val next = pieces.filter { random.nextInt(3) == 0 }.fold(ComponentContainer.EMPTY) { made, piece -> made.withComponent(piece) }
            val earlier = map
            map = when (random.nextInt(5)) {
                0 -> map.without(key)
                1 -> map.mapContainers { at, old -> if (at == key) next else old }
                else -> map.with(key, next)
            }
            // Asked only sometimes and of either version, so answers are carried over some changes and found afresh after others.
            for (asked in listOf(map, earlier)) for (piece in pieces) if (random.nextInt(3) == 0) {
                val type = piece::class.java
                asked.anyHas(type) shouldBe asked.values.any { container -> container.all().any { it::class.java == type } }
            }
        }
    }
})
