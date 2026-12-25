package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LegionLoyalty = card("Legion Loyalty") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have myriad. (Whenever a creature with myriad attacks, for each opponent " +
        "other than defending player, you may create a token copy that's tapped and attacking that player " +
        "or a planeswalker they control. Exile the tokens at end of combat.)"

    staticAbility {
        ability = GrantKeyword(Keyword.MYRIAD, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "31"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9158965b-b705-4922-8ea9-9e3a93838eab.jpg?1783922809"
    }
}
