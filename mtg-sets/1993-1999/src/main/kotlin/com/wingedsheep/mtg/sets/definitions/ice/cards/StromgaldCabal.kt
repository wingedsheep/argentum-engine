package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StromgaldCabal = card("Stromgald Cabal") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "{T}, Pay 1 life: Counter target white spell."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        target(TargetFilter.SpellOnStack.withColor(Color.WHITE))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Anson Maddocks"
        flavorText = "\"Kjeldor must be supreme at any cost.\"\n—Avram Garrisson, Leader of the Knights of Stromgald"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ac6fa0c-753e-4fbc-8a70-0f956503cf4e.jpg?1783947493"
    }
}
