package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SmashingSpree = card("Smashing Spree") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target attacking creature gets +3/+3 and gains trample until end of turn. (It can deal excess " +
        "combat damage to the player it's attacking.)"

    spell {
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.ModifyStats(3, 3, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "555"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"Puny humans! Still you get in my way!? That just makes me mad. And the madder I get . . . the stronger I am!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d607221-943f-469b-914b-24b1753a6d2e.jpg?1783903097"
    }
}
