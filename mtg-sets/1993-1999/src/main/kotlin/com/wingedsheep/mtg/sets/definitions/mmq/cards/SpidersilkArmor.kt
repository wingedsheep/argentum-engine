package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpidersilkArmor = card("Spidersilk Armor") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures you control get +0/+1 and have reach. (They can block creatures with flying.)"

    staticAbility {
        ability = ModifyStats(0, 1, GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.REACH, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "273"
        artist = "Scott Hampton"
        flavorText = "It hardly weighs anything, but it takes all day to remove."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9eb7694f-af4c-4152-b868-528257d05154.jpg?1783945918"
    }
}
