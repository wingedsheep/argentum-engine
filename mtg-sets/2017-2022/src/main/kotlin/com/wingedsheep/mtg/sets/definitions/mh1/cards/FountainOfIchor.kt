package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FountainOfIchor = card("Fountain of Ichor") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{3}: This artifact becomes a 3/3 Dinosaur artifact creature until end of turn."

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        effect = Effects.AddAnyColorMana()
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(power = 3, toughness = 3, creatureTypes = setOf("Dinosaur"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "223"
        artist = "Grzegorz Rutkowski"
        flavorText = "Sun Empire priests thought they were digging a well. What they tapped was something different entirely."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b022a628-4883-427a-8477-0e87d1a71028.jpg?1783933074"
        ruling("2019-06-14", "If you turn Fountain of Ichor into a creature but haven't controlled it continuously since your most recent turn began, you won't be able to activate its mana ability or attack with it.")
    }
}
