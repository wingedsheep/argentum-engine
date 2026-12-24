package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMiracleToCardsInHand

val MoleculeMan = card("Molecule Man") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Human Villain"
    power = 5
    toughness = 5
    oracleText = "Nonland cards in your hand have miracle {0}. (You may cast a card for its miracle cost when you " +
        "draw it if it's the first card you drew this turn.)"

    staticAbility {
        ability = GrantMiracleToCardsInHand(GameObjectFilter.Nonland, ManaCost.parse("{0}"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Simon Dominic"
        flavorText = "\"I now control every molecule in the universe and even beyond!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee64d0dd-e3d8-4abc-b9d6-b19c505fbfa1.jpg?1783903300"
    }
}
