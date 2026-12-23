package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor

val NakedSingularity = card("Naked Singularity") {
    manaCost = "{5}"
    colorIdentity = "WUBRG"
    typeLine = "Artifact"
    oracleText = "Cumulative upkeep {3} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "If tapped for mana, Plains produce {R}, Islands produce {G}, Swamps produce {W}, Mountains " +
        "produce {U}, and Forests produce {B} instead of any other type."

    cumulativeUpkeep(ManaCost.parse("{3}"))

    val outputs = listOf(
        Subtype.PLAINS to Color.RED,
        Subtype.ISLAND to Color.GREEN,
        Subtype.SWAMP to Color.WHITE,
        Subtype.MOUNTAIN to Color.BLUE,
        Subtype.FOREST to Color.BLACK
    )
    for ((land, color) in outputs) {
        staticAbility {
            ability = ReplaceLandManaColor(
                filter = GameObjectFilter.Land.withSubtype(land),
                produces = ManaSymbol.Colored(color)
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "330"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cabadfb2-93cd-4c7a-b901-59c3dd1a7c3c.jpg?1783947457"
        ruling("2013-04-15", "If a land has more than one basic land type, the player tapping the land for mana can choose to produce mana of either color. But if it produces more than one mana, all mana is of the same color.")
        ruling("2004-10-04", "The ability generates a replacement effect.")
        ruling("2004-10-04", "If a player uses a text-changing effect to make a land type be listed as producing two different colors, the player tapping the land for mana can choose to produce mana of either color. But if it produces more than one mana, all mana is of the same color.")
    }
}
