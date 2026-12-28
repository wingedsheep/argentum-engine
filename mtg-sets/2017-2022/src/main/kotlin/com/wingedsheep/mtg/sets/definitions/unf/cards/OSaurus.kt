package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OSaurus = card("_____-o-saurus") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Alien Dinosaur"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "When this creature enters, you may put a name sticker on it. Put a +1/+1 counter on it for each unique vowel on that sticker. (The vowels are A, E, I, O, U, and Y.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val vowels = DynamicAmounts.storedNumber("vowels")
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self, storeVowelsAs = "vowels") then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, vowels, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "148"
        artist = "Leonardo Santanna"
        flavorText = "\"Petting in the petting zoo is not advised.\"\n—Astrotorium waiver"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4db23c3-7ff6-4b86-a6a6-7c1d9c810e6e.jpg?1783920550"
    }
}
