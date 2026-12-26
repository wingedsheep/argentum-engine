package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FountainWatch = card("Fountain Watch") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 4
    oracleText = "Artifacts and enchantments you control have shroud. (They can't be the targets of spells or " +
        "abilities.)"

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter(GameObjectFilter.ArtifactOrEnchantment.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Jeff Miracola"
        flavorText = "The Cho-Arrim didn't rely only on a secret location to protect their Fountain."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/690daa19-1842-4605-9bda-bf67e4ede3c4.jpg?1783945981"
    }
}
