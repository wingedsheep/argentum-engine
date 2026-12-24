package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LoreseekersStone = card("Loreseeker's Stone") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Draw three cards. This ability costs {1} more to activate for each card in your hand."

    activatedAbility {
        // The hand-size surcharge belongs only to this ability and is fixed at activation.
        cost = Costs.Composite(Costs.Mana("{X}{3}"), Costs.Tap)
        xDefinedAs = DynamicAmounts.cardsInYourHand()
        effect = Effects.DrawCards(3)
        description = "{3}, {T}: Draw three cards. This ability costs {1} more to activate for each card in your hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Franz Vohwinkel"
        flavorText = "Mages come from far and wide to bathe in its wisdom."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0adf38d1-6eaa-49e8-a3fb-5c03b2150fd8.jpg?1783938862"
        ruling("2020-11-10", "Use the number of cards in your hand at the time you activate the ability (before drawing three cards) to determine how much mana to add to the activation cost.")
    }
}
