package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FirebirdBlazingRanger = card("Firebird, Blazing Ranger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Ranger Hero"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Firebird attacks, other attacking creatures get +X/+0 until end of turn, where X is " +
        "Firebird's power."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(DynamicAmounts.sourcePower(), DynamicAmounts.fixed(0), GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Alessandra Pisano"
        flavorText = "She streaks across the desert sky in search of those who would do evil."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11dc3b30-b130-4558-ab37-9c32792641ea.jpg?1783903285"
    }
}
