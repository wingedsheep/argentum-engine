package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BenevolentBodyguard = card("Benevolent Bodyguard") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target creature you control gains protection from the color of your choice until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22492fb3-5ceb-4d5e-ba82-ae1a6a69c105.jpg"
    }
}
