package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrcishSettlers = card("Orcish Settlers") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc"
    power = 1
    toughness = 1
    oracleText = "{X}{X}{R}, {T}, Sacrifice this creature: Destroy X target lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{X}{R}"), Costs.Tap, Costs.SacrificeSelf)
        targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
        description = "{X}{X}{R}, {T}, Sacrifice this creature: Destroy X target lands."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Pete Venters"
        flavorText = "They wouldn't know their house from a charred hole in the ground."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d54764f6-6f65-405c-ba30-1e485ce3fe21.jpg?1783946723"
    }
}
