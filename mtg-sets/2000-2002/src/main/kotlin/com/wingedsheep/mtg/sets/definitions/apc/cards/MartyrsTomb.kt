package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MartyrsTomb = card("Martyrs' Tomb") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Enchantment"
    oracleText = "Pay 2 life: Prevent the next 1 damage that would be dealt to target creature this turn."

    activatedAbility {
        cost = Costs.PayLife(2)
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Anthony S. Waters"
        flavorText = "Honor the brave who fought,\nHonor the dead who fell,\nHonor the world they saved.\n—Memorial inscription"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a906a775-7c2d-47b7-a20e-a325dd28d0bd.jpg?1783945333"
    }
}
