package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SlumberingTora = card("Slumbering Tora") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, Discard a Spirit or Arcane card: This artifact becomes an X/X Cat artifact creature until end of turn, where X is the discarded card's mana value."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.Discard(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        )
        val manaValue = DynamicAmounts.discardedAsCostTotalManaValue()
        effect = Effects.BecomeCreature(
            power = manaValue,
            toughness = manaValue,
            creatureTypes = setOf("Cat")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Doug Chaffee"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e32ac983-a909-4342-882e-f3b7e2e064d8.jpg?1783944176"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
