package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DenseCanopy = card("Dense Canopy") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures with flying can block only creatures with flying."

    val flyers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(blockerFilter = flyers, filter = GroupFilter(flyers))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Luca Zontini"
        flavorText = "The orochi learned how to move swiftly and surely along the forest floor, like fish darting through gull-watched waters."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d1480d4-51f8-4233-874c-94502726fe0d.jpg?1783944141"
        ruling("2008-05-01", "A creature with reach can still block creatures with flying as well as creatures without flying.")
    }
}
