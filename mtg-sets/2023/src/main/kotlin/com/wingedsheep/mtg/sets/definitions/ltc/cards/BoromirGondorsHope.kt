package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BoromirGondorsHope = card("Boromir, Gondor's Hope") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 4
    oracleText = "Whenever Boromir enters or attacks, look at the top six cards of your library. You may reveal a " +
        "Human or artifact card from among them and put it into your hand. Put the rest on the bottom of " +
        "your library in a random order."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            6, GameObjectFilter.Any.withSubtype("Human") or GameObjectFilter.Artifact,
            "Reveal a Human or artifact card"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Campbell White"
        flavorText = "\"Long have I wandered by roads forgotten, seeking the house of Elrond.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c9b154f-808f-4338-ad95-a0a478460ad8.jpg?1783916022"
    }
}
