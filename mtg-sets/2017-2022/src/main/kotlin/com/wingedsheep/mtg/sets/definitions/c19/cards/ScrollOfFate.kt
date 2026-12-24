package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val ScrollOfFate = card("Scroll of Fate") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Manifest a card from your hand. (Put that card onto the battlefield face down as a 2/2 " +
        "creature. Turn it face up any time for its mana cost if it's a creature card.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val card = chooseExactly(1, hand, prompt = "Choose a card to manifest")
            move(card, CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = FaceDownMode.MANIFEST)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Piotr Dura"
        flavorText = "\"Our stories define our reality.\"\n—Ugin"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a25ffab0-1119-4eca-9abe-077a699f19d0.jpg?1783932792"
    }
}
