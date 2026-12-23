package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepLife
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor

val InfernalDarkness = card("Infernal Darkness") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Pay {B} and 1 life. (At the beginning of your upkeep, put an age counter on " +
        "this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "If a land is tapped for mana, it produces {B} instead of any other type."

    cumulativeUpkeepLife(1, ManaCost.parse("{B}"))

    staticAbility {
        ability = ReplaceLandManaColor(
            filter = GameObjectFilter.Land,
            produces = ManaSymbol.Colored(Color.BLACK)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Phil Foglio"
        flavorText = "\"I thought the day had brought enough horrors for our ragged band, but the night was far worse.\"\n—Lucilde Fiksdotter, Leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3475eb3-909d-450b-9597-b241b259b425.jpg?1783947501"
        ruling("2008-10-01", "This effect changes the type of mana produced, but not the amount. For example, if a land that's tapped for mana would add {W}{W}, it adds {B}{B} instead.")
    }
}
