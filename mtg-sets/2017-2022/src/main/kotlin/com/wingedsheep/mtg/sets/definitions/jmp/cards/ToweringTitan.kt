package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ToweringTitan = card("Towering Titan") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Giant"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it, where X is the total toughness of other " +
        "creatures you control.\n" +
        "Sacrifice a creature with defender: All creatures gain trample until end of turn."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature, excludeSelf = true).sumToughness()))

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER))
        effect = Patterns.Group.grantKeywordToAll(Keyword.TRAMPLE, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "31"
        artist = "Victor Adame Minguez"
        flavorText = "\"Knock, knock.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2c3eac5-3354-44ce-97c2-bafce78433ca.jpg?1783930499"
        ruling("2020-06-23", "If another creature is entering the battlefield at the same time as Towering Titan, its toughness won’t contribute to the +1/+1 counters on Towering Titan.")
        ruling("2020-06-23", "Once Towering Titan has entered the battlefield, it doesn’t gain or lose counters as the total toughness of other creatures you control changes.")
    }
}
