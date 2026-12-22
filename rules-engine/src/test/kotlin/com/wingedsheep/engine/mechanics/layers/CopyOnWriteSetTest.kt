package com.wingedsheep.engine.mechanics.layers

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

class CopyOnWriteSetTest : FunSpec({
    test("changes never reach the set it started from, nor an earlier snapshot") {
        val printed = linkedSetOf("A", "B")
        val set = CopyOnWriteSet<String>(printed)
        set.add("C")
        val snapshot = set.freeze()
        set.remove("A")
        set.add("D")

        printed.toList() shouldBe listOf("A", "B")
        snapshot.toList() shouldBe listOf("A", "B", "C")
        set.toList() shouldBe listOf("B", "C", "D")
        set.clear()
        set.isEmpty() shouldBe true
        snapshot.toList() shouldBe listOf("A", "B", "C")
    }

    test("a change that changes nothing doesn't copy") {
        val printed = linkedSetOf("A", "B")
        val set = CopyOnWriteSet<String>(printed)
        set.add("A") shouldBe false
        set.remove("Z") shouldBe false
        set.freeze() shouldBeSameInstanceAs printed
    }

    test("removing while iterating works on a shared and on an own set") {
        val printed = linkedSetOf("A1", "B", "A2", "A3")
        val set = CopyOnWriteSet<String>(printed)
        set.removeAll { it.startsWith("A") } shouldBe true
        set.toList() shouldBe listOf("B")
        printed.size shouldBe 4

        set.addAll(listOf("C1", "C2", "D"))
        set.removeAll { it.startsWith("C") } shouldBe true
        set.toList() shouldBe listOf("B", "D")
        set.retainAll(setOf("D")) shouldBe true
        set.toList() shouldBe listOf("D")
    }
})
