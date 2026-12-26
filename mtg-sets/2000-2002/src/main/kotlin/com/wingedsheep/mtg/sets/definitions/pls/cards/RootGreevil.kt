package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RootGreevil = card("Root Greevil") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 3
    oracleText = "{2}{G}, {T}, Sacrifice this creature: Destroy all enchantments of the color of your choice."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ChooseColorThen(Effects.DestroyAll(GameObjectFilter.Enchantment.withChosenColor()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Andrew Robinson"
        flavorText = "The root of all greevils."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/306e3429-b3b4-4186-935b-18cfc308d22c.jpg?1783945610"
    }
}
