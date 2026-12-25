package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Boreal Shelf
 * Snow Land
 *
 * This land enters tapped.
 * {T}: Add {W} or {U}.
 */
val BorealShelf = card("Boreal Shelf") {
    manaCost = ""
    colorIdentity = "WU"
    typeLine = "Snow Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {W} or {U}."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Heather Hudson"
        flavorText = "\"Who will stay the Tyrant's hand,\nAs ice and woe both grip our land?\nThe helpless feel his frozen brand.\"\n—*The Dynasty of Winter Kings*"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f2f8396-72ab-4387-9276-987836427107.jpg"
    }
}
