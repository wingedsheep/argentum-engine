package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val MoggSquad = card("Mogg Squad") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 3
    toughness = 3
    oracleText = "This creature gets -1/-1 for each other creature on the battlefield."

    staticAbility {
        val others = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature, excludeSelf = true).count()
        val penalty = DynamicAmounts.fixed(0) - others
        ability = GrantDynamicStats(GroupFilter.source(), penalty, penalty)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "192"
        artist = "Joel Biske"
        flavorText = "As they crept into the *Weatherlight*'s hold, the squad leader held up his hand and whispered, \"Stop, goblins—what's that sound?\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b267071-42a6-4e25-9c92-5bca32f8d9af.jpg?1783946626"
    }
}
