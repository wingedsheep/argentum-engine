package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ArmsOfHadar = card("Arms of Hadar") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Creatures target player controls get -2/-2 until end of turn."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Group.modifyStatsForAll(-2, -2, GroupFilter(GameObjectFilter.Creature.targetPlayerControls()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Mirko Failoni"
        flavorText = "Burning slowly into annihilation, the elder evil Hadar grants fearsome powers to warlocks willing to help satiate its dark hunger."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db1fd431-8f6d-4ca5-bc0c-53881c500da1.jpg?1783922768"
    }
}
