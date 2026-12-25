package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Ephemeron = card("Ephemeron") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Discard a card: Return this creature to its owner's hand."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Keith Parkinson"
        flavorText = "From nothing came teeth."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2cdcd3b-6df5-481a-a244-1fc2545d1356.jpg?1783946525"
    }
}
