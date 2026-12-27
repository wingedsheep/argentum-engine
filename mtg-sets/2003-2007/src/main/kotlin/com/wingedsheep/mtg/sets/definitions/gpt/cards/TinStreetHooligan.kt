package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TinStreetHooligan = card("Tin Street Hooligan") {
    manaCost = "{1}{R}"
    colorIdentity = "RG"
    typeLine = "Creature — Goblin Rogue"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, if {G} was spent to cast it, destroy target artifact."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredGreen = 1)
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Destroy(artifact)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Luca Zontini"
        flavorText = "\"Rauck-Chauv's like a holiday! Only it isn't on the calendars, and instead of dancing you knock people flat, and instead of giving gifts you break stuff.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad525bb3-15fd-4887-a3e7-0a036258dcc7.jpg"
    }
}
