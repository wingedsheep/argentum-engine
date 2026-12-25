package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TipTheScales = card("Tip the Scales") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Sacrifice a creature. When you do, all creatures get -X/-X until end of turn, where X is the " +
        "sacrificed creature's toughness."

    spell {
        val penalty = -DynamicAmounts.sacrificedToughness()
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature),
            optional = false,
            reflexiveEffect = Patterns.Group.modifyStatsForAll(penalty, penalty, GroupFilter.AllCreatures)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Volkan Baǵa"
        flavorText = "\"Remember, wait till they're near the top. We don't just want them gone—we want them demoralized.\"\n—Vennra, earthcarver tactician"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00b492ca-9cba-4d51-91b9-41430c6933a1.jpg?1783907175"
        ruling("2025-04-04", "You don’t choose which creature to sacrifice until Tip the Scales resolves. You must sacrifice exactly one creature if you control one at that time. Doing so causes a “reflexive” ability to trigger. Players may respond to that ability knowing the value of X.")
        ruling("2025-04-04", "Use the sacrificed creature’s toughness as it last existed on the battlefield to determine the value of X.")
    }
}
