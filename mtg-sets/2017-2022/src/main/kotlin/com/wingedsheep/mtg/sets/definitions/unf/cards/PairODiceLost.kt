package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction

val PairODiceLost = card("Pair o' Dice Lost") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Roll two six-sided dice. Return any number of cards with total mana value X or less from your graveyard to your hand, where X is the total of those results. Exile Pair o' Dice Lost."

    spell {
        effect = Effects.Pipeline {
            val total = rollDiceResult(DynamicAmounts.fixed(2))
            val cards = chooseAnyNumber(
                gather(Zone.GRAVEYARD),
                restrictions = listOf(SelectionRestriction.TotalManaValueAtMost(maxAmount = total.amount)),
                prompt = "Return any number of cards within the rolled mana value total"
            )
            toHand(cards)
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "149"
        artist = "Bruce Brenneise"
        flavorText = "The Astrotorium is a zero-waste facility, meaning it deals with zero of its waste."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/567665f3-4227-4f3c-bfbe-4e9576f32b50.jpg?1789971031"
        ruling("2022-10-07", "If Pair o' Dice Lost resolves, it will be exiled, even if you don't return any cards to your hand.")
        ruling("2022-10-07", "Pair o' Dice Lost doesn't target any of the cards in the graveyard. You choose which cards you're returning to your hand, if any, after rolling the dice.")
        ruling("2022-10-07", "You can return any number of cards with mana value 0 (such as land cards) from your graveyard to your hand regardless of the results.")
    }
}
