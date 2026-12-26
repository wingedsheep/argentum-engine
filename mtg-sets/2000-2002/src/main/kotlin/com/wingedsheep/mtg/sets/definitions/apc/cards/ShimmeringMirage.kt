package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShimmeringMirage = card("Shimmering Mirage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target land becomes the basic land type of your choice until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = t, fromChosen = type))
        } then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Rebecca Guay"
        flavorText = "\"Oh, is *that* all you need? Why didn't you just say so?\"\n—Reef shaman"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7263e20e-5473-42e9-90c3-3bcd848644ca.jpg?1783945351"
    }
}
