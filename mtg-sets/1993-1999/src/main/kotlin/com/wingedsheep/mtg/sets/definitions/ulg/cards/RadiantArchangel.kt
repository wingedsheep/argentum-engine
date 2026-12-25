package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RadiantArchangel = card("Radiant, Archangel") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Angel"
    power = 3
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "Radiant gets +1/+1 for each other creature on the battlefield with flying."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.withKeyword(Keyword.FLYING).otherThan(EffectTarget.Self)).count(),
            toughnessBonus = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.withKeyword(Keyword.FLYING).otherThan(EffectTarget.Self)).count()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99509da7-3e11-4c38-804b-286ce572f36e.jpg?1783946249"
    }
}
