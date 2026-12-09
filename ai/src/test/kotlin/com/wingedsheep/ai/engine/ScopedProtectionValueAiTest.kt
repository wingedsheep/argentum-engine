package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * Protection projects as its scoped keyword — `PROTECTION_FROM_BLACK`, and for Mistmeadow Skulk's
 * "protection from mana value 3 or greater" `PROTECTION_FROM_MANAVALUE_GTE_3` — never the bare
 * PROTECTION the client badge shows. The board evaluator prices the shield from either spelling.
 */
class ScopedProtectionValueAiTest : FunSpec({

    fun body(vararg keywords: String): Double = BoardPresence.creatureBodyValue(1, 1, keywords.toSet())

    test("a mana-value protection is worth the same shield as protection, and more than the bare body") {
        val manaValue = SourceKindProtection.manaValueKeyword(ProtectionScope.ManaValue(ComparisonOperator.GTE, 3))
        body(manaValue) shouldBeGreaterThan body()
        body(manaValue) shouldBe body(Keyword.PROTECTION.name)
    }

    test("a colour protection is priced too, and two scoped protections are one shield") {
        body("PROTECTION_FROM_BLACK") shouldBe body(Keyword.PROTECTION.name)
        body("PROTECTION_FROM_BLACK", "PROTECTION_FROM_RED") shouldBe body("PROTECTION_FROM_BLACK")
    }
})
