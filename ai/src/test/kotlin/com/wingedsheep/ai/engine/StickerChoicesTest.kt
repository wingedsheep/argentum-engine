package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.Sticker
import com.wingedsheep.sdk.model.StickerKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class StickerChoicesTest : FunSpec({
    test("art and name stickers enable sticker payoffs without promising a combat bonus") {
        for (kind in listOf(StickerKind.NAME, StickerKind.ART)) {
            val tags = CardIntentAnalyzer.analyzeEffect(Effects.PutSticker(kind)).tags
            (IntentTag.PUT_STICKER in tags) shouldBe true
            (IntentTag.COMBAT_ENHANCEMENT in tags) shouldBe false
        }
    }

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

    test("skip a power and toughness sticker on something that never fights") {
        val stats = Sticker(StickerKind.POWER_TOUGHNESS, "5/3", cost = 3, power = 5, toughness = 3)
        (StickerChoices.score(stats, 0, 0, vowels = false, usesStats = false) < 0) shouldBe true
        (StickerChoices.score(Sticker(StickerKind.ART, "Art 1"), 0, 0, vowels = false, usesStats = false) > 0) shouldBe true
    }
})
