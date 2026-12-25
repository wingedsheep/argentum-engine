package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAs
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics

val DisplacedDinosaurs = card("Displaced Dinosaurs") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    power = 7
    toughness = 7
    oracleText = "As a historic permanent you control enters, it becomes a 7/7 Dinosaur creature in addition to its " +
        "other types. (Artifacts, legendaries, and Sagas are historic.)"

    replacementEffect(EntersAs(
        characteristics = EntersWithCharacteristics(
            addedCardTypes = setOf(CardType.CREATURE),
            addedSubtypes = setOf(Subtype("Dinosaur")),
            power = 7, toughness = 7
        ),
        appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Permanent.youControl() and GameObjectFilter.Historic, to = Zone.BATTLEFIELD)
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Simon Dominic"
        flavorText = "\"Good grief! It's a stegosaurus. What a splendid specimen.\"\n—The Third Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43319645-53b0-41f6-be90-9690e86e12d3.jpg?1783914644"
        ruling("2023-10-13", "The permanent enters as a 7/7 Dinosaur creature that still has its other types and abilities; it doesn't enter and then become a 7/7 Dinosaur creature. Any triggered abilities that look for power, toughness, or creature types to determine whether or not they trigger will see those characteristics.")
    }
}
