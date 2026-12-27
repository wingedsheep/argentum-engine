package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MireKavu = card("Mire Kavu") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 3
    toughness = 2
    oracleText = "This creature gets +1/+1 as long as you control a Swamp."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, GroupFilter.source()),
            condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Swamp"))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Wayne England"
        flavorText = "\"At this rate,\" said Sisay, \"the next kavu we see will have wings.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccdd0086-eb27-48b3-91cb-a113aa1de102.jpg?1783945616"
    }
}
