package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TickedOff = card("Ticked Off") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target creature gains double strike until end of turn. (It deals both first-strike and regular combat damage.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Eliz Roxs"
        flavorText = "\"I can take it!\"\n—Raphael"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/909b765a-1a2b-403b-8842-657e0d482357.jpg?1783904134"
    }
}
