package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val DeadOfWinter = card("Dead of Winter") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "All nonsnow creatures get -X/-X until end of turn, where X is the number of snow permanents you control."

    spell {
        val x = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.snow()).count()
        effect = Patterns.Group.modifyStatsForAll(-x, -x, GroupFilter(GameObjectFilter.Creature.nonsnow()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Zack Stella"
        flavorText = "\"At last, silence.\"\n—Tevesh Szat"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f480df6d-e227-4ccb-ad6d-a4ad48a360ad.jpg?1783933131"
        ruling("2019-06-14", "Dead of Winter affects only creatures that aren’t snow creatures at the time it resolves. Creatures that enter the battlefield later in the turn won’t get -X/-X.")
        ruling("2019-06-14", "The value of X is determined only as Dead of Winter begins to resolve. It won’t change later in the turn if the number of snow permanents you control changes.")
    }
}
