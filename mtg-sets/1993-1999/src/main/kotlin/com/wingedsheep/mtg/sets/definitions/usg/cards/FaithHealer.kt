package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FaithHealer = card("Faith Healer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Sacrifice an enchantment: You gain life equal to the sacrificed enchantment's mana value."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Enchantment)
        effect = Effects.GainLife(DynamicAmounts.sacrificedManaValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Randy Gallegos"
        flavorText = "The power of faith is quiet. It is the leaf unmoved by the hurricane."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d51ff6a-ba1b-4015-8d0b-df1a1bb5a0c1.jpg?1783946375"
    }
}
