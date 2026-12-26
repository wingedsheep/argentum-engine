package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RootCage = card("Root Cage") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Mercenaries don't untap during their controllers' untap steps."

    staticAbility {
        ability = GrantKeyword(
            AbilityFlag.DOESNT_UNTAP.name,
            GroupFilter(GameObjectFilter.Permanent.withSubtype("Mercenary"))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Glen Angus"
        flavorText = "The Vintara Forest welcomes its enemies with a crushing embrace."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db109497-7674-4067-a12b-dfb5c317a358.jpg?1783945771"
    }
}
