package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MistmeadowVanisher = card("Mistmeadow Vanisher") {
    manaCost = "{2}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Kithkin Wizard"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature becomes tapped, exile up to one target nonland, nontoken permanent. Return " +
        "that card to the battlefield under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.nontoken()), optional = true)
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Iris Compiet"
        flavorText = "Thanks to the thoughtweft, kithkin mages knew the instant one of their own was in danger."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/252e87b7-3998-4e88-802e-cf981ca114d9.jpg?1783917273"
    }
}
