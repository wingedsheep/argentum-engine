package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RighteousWar = card("Righteous War") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Enchantment"
    oracleText = "White creatures you control have protection from black.\n" +
        "Black creatures you control have protection from white."

    staticAbility {
        ability = GrantProtection(
            color = Color.BLACK,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withColor(Color.WHITE))
        )
    }

    staticAbility {
        ability = GrantProtection(
            color = Color.WHITE,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withColor(Color.BLACK))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Ian Miller"
        flavorText = "\"This is a war without neutrality.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbcacb8e-1aff-4807-b70c-a17d6703d279.jpg?1783946976"
    }
}
