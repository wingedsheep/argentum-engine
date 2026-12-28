package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BirdGetsTheWorm = card("_____ Bird Gets the Worm") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Guest"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature enters, you may put a name sticker on it. You gain X life, where X is the number of unique vowels on that sticker. (The vowels are A, E, I, O, U, and Y.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val vowels = DynamicAmounts.storedNumber("vowels")
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self, storeVowelsAs = "vowels") then
            Effects.GainLife(vowels)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Greg Staples"
        flavorText = "It's not like anyone else really wanted it."
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e86e72f-4c12-443a-adf7-f733945a6317.jpg?1783920618"
    }
}
