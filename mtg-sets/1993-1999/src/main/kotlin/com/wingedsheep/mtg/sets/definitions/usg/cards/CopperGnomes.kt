package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CopperGnomes = card("Copper Gnomes") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Gnome"
    power = 1
    toughness = 1
    oracleText = "{4}, Sacrifice this creature: You may put an artifact card from your hand onto the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.SacrificeSelf)
        effect = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.Artifact, count = 1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "291"
        artist = "Jeff Laubenstein"
        flavorText = "Start with eleven gnomes and a room of parts, and come morning you'll have ten and a monster the likes of which you've never seen."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5e326b7-6f6a-4249-a315-c5f017931c73.jpg?1783946307"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
        ruling("2004-10-04", "You choose the artifact card on resolution.")
    }
}
