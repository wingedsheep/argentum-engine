package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * The kick count a cast reports on its `SpellCastEvent` (and so to
 * `ContextPropertyKey.TIMES_TRIGGERING_SPELL_WAS_KICKED`): "the number of times that spell was
 * kicked" counts each kicker cost paid (CR 702.33d), multikicker payments included (CR 702.33c).
 */
class TimesKickedTest : FunSpec({

    test("an undeclared or non-kicker optional cost is zero kicks") {
        timesKicked(null, emptyMap()) shouldBe 0
        timesKicked(ChoiceSlot.BARGAINED, emptyMap()) shouldBe 0
    }

    test("a single kicker paid is one kick") {
        timesKicked(ChoiceSlot.KICKED, emptyMap()) shouldBe 1
    }

    test("multikicker reports its recorded payment count") {
        timesKicked(ChoiceSlot.KICKED, mapOf(ChoiceSlot.KICKED to 3)) shouldBe 3
    }

    test("kicker A and/or B counts the kicker costs paid") {
        timesKicked(ChoiceSlot.KICKED, mapOf(ChoiceSlot.FIRST_KICKER to 0)) shouldBe 1
        timesKicked(ChoiceSlot.KICKED, mapOf(ChoiceSlot.SECOND_KICKER to 1)) shouldBe 1
        timesKicked(ChoiceSlot.KICKED, mapOf(ChoiceSlot.FIRST_KICKER to 0, ChoiceSlot.SECOND_KICKER to 1)) shouldBe 2
    }
})
