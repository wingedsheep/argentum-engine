package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BarbedBackWurm = card("Barbed-Back Wurm") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wurm"
    power = 4
    toughness = 3
    oracleText = "{B}: Target green creature blocking this creature gets -1/-1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.GREEN).blockingSource()))
        effect = Effects.ModifyStats(-1, -1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Gary Leach"
        flavorText = "\"The Mwonvuli Jungle has given the darkness teeth for tearing the gift of life from the weak.\"\n—Jolrael"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b96810d-72d3-4dee-a29f-cdf85ea5ce6f.jpg?1783947098"
    }
}
