package com.wingedsheep.ai.engine

import com.wingedsheep.sdk.model.Sticker
import com.wingedsheep.sdk.model.StickerKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class StickerChoicesTest : FunSpec({
    test("name payoffs count Y once and ignore repeated vowels") {
        fun value(word: String) = StickerChoices.score(Sticker(StickerKind.NAME, word), 0, 0, true)
        value("Yoyo") shouldBe value("Eye")
        (value("Guacamole") > value("Yoyo")) shouldBe true
    }

    test("prefer keeping the current base to shrinking a larger creature") {
        val stats = Sticker(StickerKind.POWER_TOUGHNESS, "2/2", power = 2, toughness = 2)
        (StickerChoices.score(stats, 4, 4, false) < 0) shouldBe true
        (StickerChoices.score(stats, 1, 1, false) > 0) shouldBe true
    }
})
