package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HarvestMage = card("Harvest Mage") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{G}, {T}, Discard a card: Until end of turn, if you tap a land for mana, it produces one mana of " +
        "a color of your choice instead of any other type and amount."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.GrantStaticAbility(
            ability = ReplaceLandManaColor(GameObjectFilter.Land.youControl(), singleMana = true),
            target = EffectTarget.Controller,
            gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Dan Frazier"
        flavorText = "\"Why should one limit oneself to the resources at hand?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95b29329-b9a3-4d59-b0f8-2abc67337760.jpg?1783945816"
    }
}
