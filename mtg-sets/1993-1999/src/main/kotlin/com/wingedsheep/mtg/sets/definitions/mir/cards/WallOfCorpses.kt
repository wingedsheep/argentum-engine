package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WallOfCorpses = card("Wall of Corpses") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 2
    oracleText = "Defender (This creature can't attack.)\n" +
        "{B}, Sacrifice this creature: Destroy target creature this creature is blocking."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter(GameObjectFilter.Creature.blockedBySource()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Gary Leach"
        flavorText = "\"I shall make walls of their flesh, and their blood will be my mortar.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dde6d3d1-75db-445f-9f17-632ee0292211.jpg?1783947085"
    }
}
