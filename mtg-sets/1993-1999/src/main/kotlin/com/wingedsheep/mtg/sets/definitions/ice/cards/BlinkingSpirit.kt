package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlinkingSpirit = card("Blinking Spirit") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{0}: Return this creature to its owner's hand."

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Allen Williams"
        flavorText = "\"Don't look at it! Maybe it'll go away!\"\n—Ib Halfheart, Goblin Tactician"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14fc0683-9cfa-4439-a533-8773e7747ec4.jpg?1783947529"
    }
}
