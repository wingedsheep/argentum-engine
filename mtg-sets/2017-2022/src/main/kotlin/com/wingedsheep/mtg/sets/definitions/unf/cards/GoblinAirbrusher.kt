package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind

val GoblinAirbrusher = card("Goblin Airbrusher") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Employee"
    power = 2
    toughness = 1
    oracleText = "Whenever you place a sticker, create a Treasure token. If it's an art sticker, instead create two Treasure tokens. (They're artifacts with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.you.placesSticker(excludeKind = StickerKind.ART)
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(StickerKind.ART)
        effect = Effects.CreateTreasure(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Caroline Gariba"
        flavorText = "Once he'd worked out which end of the thing the paint came from, he was promoted to shirt duty."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85a42d2c-8ef3-4789-a0c9-eacdc9005fc2.jpg?1783920569"
    }
}
