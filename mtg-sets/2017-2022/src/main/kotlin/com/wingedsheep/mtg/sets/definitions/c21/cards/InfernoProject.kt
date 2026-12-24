package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val InfernoProject = card("Inferno Project") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "This creature enters with X +1/+1 counters on it, where X is the total mana value of instant and " +
        "sorcery cards in your graveyard."

    keywords(Keyword.TRAMPLE)

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.InstantOrSorcery).sumManaValue(),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Olivier Bernard"
        flavorText = "Art born from such raw emotion often takes on a life of its own."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca760378-fa30-47ac-b3e0-7dc2e72b3422.jpg?1783927593"
    }
}
