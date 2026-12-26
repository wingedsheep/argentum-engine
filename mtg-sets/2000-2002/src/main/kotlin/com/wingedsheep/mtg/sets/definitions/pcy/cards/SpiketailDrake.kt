package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpiketailDrake = card("Spiketail Drake") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Sacrifice this creature: Counter target spell unless its controller pays {3}."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{3}")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Michael Sutfin"
        flavorText = "\"The spell will have to wait,\" said Alexi, pointing up. \"Drakes.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4db398ca-6b0b-4225-baaa-c4b1c243b2bd.jpg?1783945788"
        ruling("2004-10-04", "The spell’s controller gets the option to pay when this ability resolves.")
    }
}
