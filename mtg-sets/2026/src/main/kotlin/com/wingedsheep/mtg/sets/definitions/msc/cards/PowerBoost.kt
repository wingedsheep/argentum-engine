package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PowerBoost = card("Power Boost") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creatures you control get +1/+0."

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "852"
        artist = "Mateus Manhanini"
        flavorText = "Daredevil could feel his enemies fall back as the Scarlet Witch's energy surged around him. He didn't give them time to retreat."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b562c7d0-60f6-4db3-a427-f553aefdd86d.jpg?1783902993"
    }
}
