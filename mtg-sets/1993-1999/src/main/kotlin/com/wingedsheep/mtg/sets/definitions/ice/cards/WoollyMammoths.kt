package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WoollyMammoths = card("Woolly Mammoths") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 3
    toughness = 2
    oracleText = "This creature has trample as long as you control a snow land."

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.source())
        condition = Conditions.YouControl(GameObjectFilter.Land.snow())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "278"
        artist = "Dan Frazier"
        flavorText = "\"Mammoths may be good to ride on, but they're certainly bad to fall off of!\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaca1216-99c8-4ad5-a51a-3c4ff3b82097.jpg?1783947469"
    }
}
