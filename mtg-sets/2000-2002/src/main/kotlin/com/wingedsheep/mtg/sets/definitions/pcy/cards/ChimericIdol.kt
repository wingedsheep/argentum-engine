package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ChimericIdol = card("Chimeric Idol") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{0}: Tap all lands you control. This artifact becomes a 3/3 Turtle artifact creature until end of " +
        "turn."

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Patterns.Group.tapAll(GroupFilter(GameObjectFilter.Land.youControl())) then
            Effects.BecomeCreature(power = 3, toughness = 3, creatureTypes = setOf("Turtle"), addTypes = setOf("ARTIFACT"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Mark Tedin"
        flavorText = "After a chimeric idol attacked them, the Keldons smashed all unfamiliar statues."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd0fb30e-e4d0-4271-a712-db40fa7650c3.jpg?1783945769"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "Your lands are tapped as part of the effect, not part of the cost.")
    }
}
