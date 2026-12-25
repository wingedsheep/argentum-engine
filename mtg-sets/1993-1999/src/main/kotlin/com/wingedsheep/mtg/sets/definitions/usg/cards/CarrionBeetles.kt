package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CarrionBeetles = card("Carrion Beetles") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "{2}{B}, {T}: Exile up to three target cards from a single graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
        val chosen = targets(TargetFilter.CardInGraveyard, sameOwner = true, count = 3, optional = true)
        effect = Effects.ForEachTargetOf(chosen, Effects.Exile(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Ron Spencer"
        flavorText = "It's all fun and games until someone loses an eye."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46d4f4d7-a35b-45ea-ba51-ee65b3ff98d4.jpg?1783946348"
        ruling("2004-10-04", "If any of the targets are not there on resolution, the others are still affected.")
        ruling("2004-10-04", "You pick the 0, 1, 2, or 3 target cards on announcement.")
    }
}
