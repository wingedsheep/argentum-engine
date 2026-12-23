package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PsychicVortex = card("Psychic Vortex") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Draw a card. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your end step, sacrifice a land and discard your hand."

    cumulativeUpkeep(
        costText = "Draw a card",
        cost = Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.AGE))
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.SacrificeOwn(GameObjectFilter.Land) then Patterns.Hand.discardHand()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Steve Luke"
        flavorText = "\"Tolaria floats upon a wheel of fortune.\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bc2a419-7122-4eeb-bb64-738a647cfd82.jpg?1783946738"
        ruling("2008-04-01", "Psychic Vortex’s cumulative upkeep ability has you draw cards as a cost. If you choose to do so, and some or all of those draws are replaced by replacement effects, you are still considered to have paid the cumulative upkeep cost.")
        ruling("2008-04-01", "You may choose to draw cards to pay the cumulative upkeep cost even if the number of cards you’d have to draw exceeds the number of cards in your library. If enough of those draws are replaced by replacement effects so you don’t actually attempt to draw a card with an empty library, everything’s fine. However, if you do attempt to draw a card with an empty library this way, Psychic Vortex will remain on the battlefield but you’ll lose the game as a state-based action as soon as the cumulative upkeep ability finishes resolving.")
    }
}
