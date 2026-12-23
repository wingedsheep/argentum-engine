package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrderOfTheSacredTorch = card("Order of the Sacred Torch") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "{T}, Pay 1 life: Counter target black spell."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        target(TargetFilter.SpellOnStack.withColor(Color.BLACK))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Ruth Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccc5cb36-c43d-4c71-8019-9b683e160a0a.jpg?1783947521"
    }
}
