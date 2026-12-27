package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DemonsJester = card("Demon's Jester") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Hellbent — This creature gets +2/+1 as long as you have no cards in hand."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 1, filter = GroupFilter.source()),
            condition = Conditions.EmptyHand
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Pete Venters"
        flavorText = "They knock 'em dead, with or without the punch line."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90a3f694-0cf3-4d25-8ab0-36a3f637ff9a.jpg?1783943431"
    }
}
