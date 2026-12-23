package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor

val RitualOfSubdual = card("Ritual of Subdual") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "If a land is tapped for mana, it produces colorless mana instead of any other type."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    staticAbility {
        ability = ReplaceLandManaColor(GameObjectFilter.Land, produces = ManaSymbol.Colorless)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "261"
        artist = "Justin Hampton"
        flavorText = "\"That which does not bend to the will of Freyalise shall surely break.\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c5c01e7-8116-45fc-afc3-d52a31a635cb.jpg?1783947472"
        ruling("2008-10-01", "This effect changes the type of mana produced, but not the amount. For example, if a land that's tapped for mana would add {W}{W}, it adds {C}{C} instead.")
    }
}
