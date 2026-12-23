package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArnjlotsAscent = card("Arnjlot's Ascent") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{1}: Target creature gains flying until end of turn."

    cumulativeUpkeep(ManaCost.parse("{U}"))

    activatedAbility {
        cost = Costs.Mana("{1}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Drew Tucker"
        flavorText = "\"The dreams of a child fulfilled:\nthe wind on my brow,\nthe air 'neath my feet.\"\n—Arnjlot Olasson, Sky Mage"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2307fb16-8b77-45b5-8a02-51a13214791d.jpg?1783947519"
    }
}
