package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val WiccanYoungAvenger = card("Wiccan, Young Avenger") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Warlock Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a noncreature spell, exile the top card of your library. Until your next end " +
        "step, you may play that card."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilNextEndStep)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "557"
        artist = "Anthony Devine"
        flavorText = "\"Possibility is limited only by imagination.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f210b47-e265-43ed-a336-538170c722af.jpg?1783903098"
    }
}
