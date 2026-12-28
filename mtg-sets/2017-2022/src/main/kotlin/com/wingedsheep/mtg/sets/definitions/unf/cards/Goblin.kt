package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Goblin = card("_____ Goblin") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Guest"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you may put a name sticker on it. Add {R} for each unique vowel on that sticker. (The vowels are A, E, I, O, U, and Y.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val vowels = DynamicAmounts.storedNumber("vowels")
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self, storeVowelsAs = "vowels") then
            Effects.AddMana(Color.RED, vowels)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Chuck Lukacs"
        flavorText = "The Astrotorium has never been a place for self-restraint."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5819e3f3-da49-4003-88ce-f3b7bb495787.jpg?1784072707"
    }
}
