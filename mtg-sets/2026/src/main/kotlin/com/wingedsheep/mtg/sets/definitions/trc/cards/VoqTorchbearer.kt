package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VoqTorchbearer = card("Voq, Torchbearer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Klingon Spy"
    power = 4
    toughness = 3
    oracleText = "Menace\n" +
        "ChoH'a' — You may have Voq enter as a copy of a creature card in a graveyard, except he's a " +
        "Klingon Spy in addition to his other types and has menace."

    keywords(Keyword.MENACE)

    replacementEffect(
        EntersAsCopy(
            copyFilter = GameObjectFilter.Creature,
            copyFromZone = Zone.GRAVEYARD,
            additionalSubtypes = listOf("Klingon", "Spy"),
            additionalKeywords = listOf(Keyword.MENACE)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Rémi Jacquot"
        flavorText = "\"I am worthy. Not by blood, but by faith. I serve the light of Kahless.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b4d2344-d615-4982-b656-44419565121a.jpg?1793196920"
        ruling("2026-10-07", "If the copied card has {X} in its mana cost, X is 0.")
        ruling("2026-10-07", "Treat Voq as though he were the chosen card entering the battlefield, except he's also a Klingon Spy and has menace. Any \"As [this creature] enters,\" \"[This creature] enters with,\" and \"When [this creature] enters\" abilities of the chosen card will work.")
    }
}
