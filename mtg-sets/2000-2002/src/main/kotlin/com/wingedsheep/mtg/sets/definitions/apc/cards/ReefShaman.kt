package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ReefShaman = card("Reef Shaman") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Shaman"
    power = 0
    toughness = 2
    oracleText = "{T}: Target land becomes the basic land type of your choice until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = t, fromChosen = type))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Scott M. Fischer"
        flavorText = "With one gesture, she can render a thousand years of navigational charts obsolete."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6f56714-0baa-48f9-8da1-50d9279e759c.jpg?1783945352"
    }
}
