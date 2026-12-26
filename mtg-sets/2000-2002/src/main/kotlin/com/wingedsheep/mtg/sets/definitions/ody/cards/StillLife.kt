package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val StillLife = card("Still Life") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{G}{G}: This enchantment becomes a 4/3 Centaur creature in addition to its other types until end " +
        "of turn."

    activatedAbility {
        cost = Costs.Mana("{G}{G}")
        effect = Effects.BecomeCreature(power = 4, toughness = 3, creatureTypes = setOf("Centaur"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "275"
        artist = "Matt Cavotta"
        flavorText = "The centaurs' simple magic can undo a basilisk's gaze, but only for a short time."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12be33d7-f25e-4dbf-9706-74403103b127.jpg?1783945210"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
