package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * The rest of a damage replacement — `ReplaceDamageWith.replacementEffect` ("put that many +1/+1
 * counters on it instead") or `PreventDamage.onPrevented` ("prevent that damage and put that many
 * +1/+1 counters on him") — runs each time the damage comes, so it feeds what the same effect on a
 * trigger would. -1/-1 counters on an opponent's creature (Soul-Scar Mage) are no +1/+1 counters.
 */
class DamageReplacementRestSynergyTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun feeds(name: String) = SynergyAxes.of(byName[name] ?: error("$name is not in the corpus")).feeds

    test("counters put instead of damage feed +1/+1 counters") {
        feeds("Phytohydra") shouldContain SynergyAxis.PLUS_COUNTERS
        feeds("Szadek, Lord of Secrets") shouldContain SynergyAxis.PLUS_COUNTERS
    }

    test("counters put as the rest of a prevention feed +1/+1 counters") {
        feeds("Anti-Venom, Horrifying Healer") shouldContain SynergyAxis.PLUS_COUNTERS
    }

    test("-1/-1 counters put on an opponent's creature instead feed no +1/+1 counters") {
        feeds("Soul-Scar Mage") shouldNotContain SynergyAxis.PLUS_COUNTERS
    }
})
