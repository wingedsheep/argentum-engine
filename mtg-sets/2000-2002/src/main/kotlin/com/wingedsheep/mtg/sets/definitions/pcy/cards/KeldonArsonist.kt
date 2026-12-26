package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KeldonArsonist = card("Keldon Arsonist") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "{1}, Sacrifice two lands: Destroy target land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeMultiple(2, GameObjectFilter.Land))
        val t = target(TargetFilter.Land)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Paolo Parente"
        flavorText = "\"Fields can be replanted. Settlements can be rebuilt. Burn it all.\"\n—Latulla, Keldon overseer"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/113f58b1-d8d7-4544-8363-e2b96e9d2623.jpg?1783945778"
    }
}
