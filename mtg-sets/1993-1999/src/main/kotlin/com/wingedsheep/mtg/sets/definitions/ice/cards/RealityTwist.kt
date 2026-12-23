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

val RealityTwist = card("Reality Twist") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "WUBRG"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1}{U}{U} (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "If tapped for mana, Plains produce {R}, Swamps produce {G}, Mountains produce {W}, and Forests " +
        "produce {B} instead of any other type."

    cumulativeUpkeep(ManaCost.parse("{1}{U}{U}"))

    val outputs = listOf(
        Subtype.PLAINS to Color.RED,
        Subtype.SWAMP to Color.GREEN,
        Subtype.MOUNTAIN to Color.WHITE,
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
        collectorNumber = "94"
        artist = "James Ernest"
        flavorText = "\"Nothing is as it seems.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b7e955c-3de2-430c-93b9-0b39ccea5420.jpg?1783947510"
        ruling("2013-04-15", "If a land has more than one basic land type, the player tapping the land for mana can choose to produce mana of either color. But if it produces more than one mana, all mana is of the same color.")
        ruling("2004-10-04", "If a player uses a text-changing effect to make a land type be listed as producing two different colors, the player tapping the land for mana can choose to produce mana of either color. But if it produces more than one mana, all mana is of the same color.")
    }
}
