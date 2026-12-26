package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CharmedPendant = card("Charmed Pendant") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Mill a card: For each colored mana symbol in the milled card's mana cost, add one mana of " +
        "that color. (Activate only as an instant. For example, if the card's mana cost is {3}{U}{U}{B}, " +
        "you add {U}{U}{B}.)"

    // As with Millikin, paying the mill cost moves a card from a library. The ability uses the stack.
    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.MillCard)
        effect = Effects.AddManaForMilledSymbols()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "298"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/701942dd-7777-436f-8076-194584be8285.jpg?1789989102"
        ruling("2005-11-01", "If you flip over a hybrid card, you get one of either color mana, not both, for each mana symbol.")
    }
}
