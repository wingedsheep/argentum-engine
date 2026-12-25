package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val KnowledgeIsPower = card("Knowledge Is Power") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Creatures you control get +X/+X, where X is the number of cards you've drawn this turn."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreaturesYouControl,
            powerBonus = DynamicAmounts.cardsDrawnThisTurn(Player.You),
            toughnessBonus = DynamicAmounts.cardsDrawnThisTurn(Player.You),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Fay Dalton"
        flavorText = "\"Tremble, criminal, before the overwhelming might of meticulously organized evidence!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1afe55c3-53c3-4257-afb6-32a553639f50.jpg?1783913040"
    }
}
