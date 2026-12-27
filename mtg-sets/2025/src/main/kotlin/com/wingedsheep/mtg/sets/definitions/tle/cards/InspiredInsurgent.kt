package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InspiredInsurgent = card("Inspired Insurgent") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Peasant Ally"
    power = 2
    toughness = 2
    oracleText = "{1}, Sacrifice this creature: Destroy target artifact or enchantment."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Thomas Stoop"
        flavorText = "Thanks to Katara, the coal meant to fuel enemy ships instead fueled the prisoners' liberation."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/119d4579-26e6-4985-b232-40d11d60fd96.jpg?1783904834"
    }
}
