package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantShroudToController

val IvoryMask = card("Ivory Mask") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "You have shroud. (You can't be the target of spells or abilities.)"

    staticAbility {
        ability = GrantShroudToController
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Glen Angus"
        flavorText = "\"I did not choose my role, Orim,\" said Cho-Manno patiently, \"and I suspect Gerrard did not choose his.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35ea3762-a419-412c-b2bd-0a40902d8d51.jpg?1783945980"
    }
}
