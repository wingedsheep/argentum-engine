package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DreamProwler = card("Dream Prowler") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 5
    oracleText = "This creature can't be blocked as long as it's attacking alone."

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.attackingAlone())
        ability = CantBeBlocked()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Richard Kane Ferguson"
        flavorText = "\"To think that some find sleep a restful state.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/1444f76b-c876-4166-b957-b17313221fea.jpg?1783946569"
    }
}
