package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeaSnidd = card("Sea Snidd") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "{T}: Target land becomes the basic land type of your choice until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val landType = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = land, fromChosen = landType))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Chippy"
        flavorText = "It always has the home-turf advantage."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca11015e-200b-488c-8bf5-662dcc03cd2d.jpg?1783945624"
    }
}
