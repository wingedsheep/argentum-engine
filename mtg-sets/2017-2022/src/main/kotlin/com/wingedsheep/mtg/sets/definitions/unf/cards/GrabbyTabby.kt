package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val GrabbyTabby = card("Grabby Tabby") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat Guest"
    power = 4
    toughness = 3
    oracleText = "This creature has vigilance as long as you control a stickered permanent."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.VIGILANCE, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withSticker())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Filipe Pagliuso"
        flavorText = "The milk bottle toss is closed until the rules can be amended."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02e9975e-a363-4874-b357-ed3e0183a7a2.jpg?1783920553"
        ruling("2022-10-07", "The stickered permanent could be Grabby Tabby itself or another permanent you control.")
    }
}
