package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MasterApothecary = card("Master Apothecary") {
    manaCost = "{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Tap an untapped Cleric you control: Prevent the next 2 damage that would be dealt to any target " +
        "this turn."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Cleric"))
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Terese Nielsen"
        flavorText = "It takes a remarkable cleric to turn a group of healers into a hospital."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9ff6624-ed0e-43d0-9519-112979b165f5.jpg?1783945276"
    }
}
