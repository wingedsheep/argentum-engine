package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TundraKavu = card("Tundra Kavu") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 2
    oracleText = "{T}: Target land becomes a Plains or an Island until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.BASIC_LAND_TYPE, excludedOptions = listOf("Swamp", "Mountain", "Forest"))
            run(Effects.SetLandType(target = t, fromChosen = type))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Matt Cavotta"
        flavorText = "A cross between a jaguar and an armadillo."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc34e735-ac3c-4954-a4c8-3ed55d811715.jpg?1783945342"
    }
}
