package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SokkaSSwordTraining = card("Sokka's Sword Training") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Lesson"
    oracleText = "Target creature gets +2/+2 until end of turn.\n" +
        "Create a Clue token. (It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t) then Effects.CreateClue()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Eduardo Francisco"
        flavorText = "\"The first thing you must learn is that your weapon is an extension of yourself. You must think of it as another part of your own body.\"\n—Master Piandao"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3489930a-208d-4bb2-b200-58a0dd4f6e81.jpg?1783904833"
        ruling("2025-10-02", "Clue tokens are artifact tokens with \"{2}, Sacrifice this token: Draw a card.\"")
        ruling("2025-10-02", "Creating a Clue token this way isn't the same thing as investigating. Notably, an ability that triggers whenever you investigate won't trigger because of creating a Clue token this way.")
    }
}
