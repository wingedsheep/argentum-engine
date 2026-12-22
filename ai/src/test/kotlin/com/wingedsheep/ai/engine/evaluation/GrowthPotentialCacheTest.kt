package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.engine.registry.CardRegistry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import java.lang.ref.WeakReference

class GrowthPotentialCacheTest : FunSpec({

    test("a registry's reader is shared while in use") {
        val registry = CardRegistry()
        val reader = GrowthPotential.of(registry)
        GrowthPotential.of(registry) shouldBeSameInstanceAs reader
    }

    // Caching the reader strongly kept every registry ever valued, a full card corpus each, until
    // the AI suite ran out of heap.
    test("caching a reader does not keep its registry alive") {
        fun usedRegistry(): WeakReference<CardRegistry> {
            val registry = CardRegistry()
            GrowthPotential.of(registry)
            return WeakReference(registry)
        }

        val registry = usedRegistry()
        repeat(50) {
            if (registry.get() == null) return@repeat
            System.gc()
            Thread.sleep(20)
        }
        (registry.get() == null) shouldBe true
    }
})
