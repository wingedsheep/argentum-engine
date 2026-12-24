package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val NephilimEpochal = card("Nephilim Epochal") {
    manaCost = "{U/R}{R/G}{G/W}{W/B}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Elder Nephilim"
    power = 4
    toughness = 4
    oracleText = "When Nephilim Epochal enters, search your library for a Nephilim card, reveal it, put it into " +
        "your hand, then shuffle.\n" +
        "Nephilim you control get +1/+1 for each other Nephilim you control and can't be blocked by " +
        "monocolored creatures."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.withSubtype("Nephilim"), reveal = true)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype("Nephilim").youControl()),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Nephilim")).count() - 1,
            toughnessBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Nephilim")).count() - 1
        )
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.monocolored(), GroupFilter(GameObjectFilter.Permanent.withSubtype("Nephilim").youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Simon Dominic"
        flavorText = "When it awoke, the five stirred from their slumber."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d2ca6c6-f94f-4a2a-b9df-d67f9c8aae76.jpg?1796744315"
    }
}
