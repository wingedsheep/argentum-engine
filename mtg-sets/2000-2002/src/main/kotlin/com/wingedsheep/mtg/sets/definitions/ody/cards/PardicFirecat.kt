package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PardicFirecat = card("Pardic Firecat") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Cat"
    power = 2
    toughness = 3
    oracleText = "Haste\n" +
        "If this card is in a graveyard, effects from spells named Flame Burst count it as a card named " +
        "Flame Burst."

    keywords(Keyword.HASTE)

    // Flame Burst counts this card directly in its graveyard filter.

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "211"
        artist = "Glen Angus"
        flavorText = "\"I've heard of putting the cat out, but this isn't what I had in mind.\"\n—Nomad sentry"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16858395-c742-4657-88c2-5af20c92718d.jpg?1783945225"
    }
}
