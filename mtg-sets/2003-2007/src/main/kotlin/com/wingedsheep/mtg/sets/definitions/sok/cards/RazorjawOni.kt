package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RazorjawOni = card("Razorjaw Oni") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon Spirit"
    power = 4
    toughness = 5
    oracleText = "Black creatures can't block."

    staticAbility {
        ability = CantBlock(filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.BLACK)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Carl Critchlow"
        flavorText = "It gnashed its teeth, and the battlefield filled with the screech of blade striking blade."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92a44255-2f3e-4e0b-aeab-9d2385b2afcd.jpg?1783944151"
    }
}
