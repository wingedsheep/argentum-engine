package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NecronOverlord = card("Necron Overlord") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Noble"
    power = 2
    toughness = 5
    oracleText = "Relentless March — {X}, {T}, Tap X untapped artifacts you control: Target opponent loses X life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap, Costs.TapXPermanents(GameObjectFilter.Artifact))
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(DynamicAmounts.xValue(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43★"
        artist = "David Sondered"
        flavorText = "\"This galaxy once knelt before us, and it will do so again.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18cdd4b0-d969-43f3-a1a1-c9ad3fedce10.jpg?1783920919"
    }
}
