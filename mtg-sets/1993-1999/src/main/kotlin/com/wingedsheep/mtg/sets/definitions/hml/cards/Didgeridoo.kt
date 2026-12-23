package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Didgeridoo = card("Didgeridoo") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}: You may put a Minotaur permanent card from your hand onto the battlefield."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Permanent.withSubtype("Minotaur"),
            count = 1,
            prompt = "Put a Minotaur permanent card onto the battlefield?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Melissa A. Benson"
        flavorText = "\"Play the song of he who delivered us. Play the song of Feroz.\"\n—Onatah, Anaba Shaman"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/828f8f68-abe2-4e39-b3e4-991dceacd5d9.jpg?1783947274"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
    }
}
