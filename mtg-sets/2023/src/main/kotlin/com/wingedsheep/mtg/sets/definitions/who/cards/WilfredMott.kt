package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WilfredMott = card("Wilfred Mott") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "Look to the Stars — At the beginning of your upkeep, put a time counter on Wilfred Mott. Then " +
        "look at the top X cards of your library, where X is the number of time counters on Wilfred Mott. " +
        "You may put a nonland permanent card with mana value 3 or less from among them onto the " +
        "battlefield. Put the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self) then Effects.Pipeline {
            val seen = gather(CardSource.TopOfLibrary(DynamicAmounts.countersOnSelf(CounterType.TIME)))
            val card = chooseUpTo(1, seen, filter = GameObjectFilter.NonlandPermanent.manaValueAtMost(3))
            move(card, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(seen, card), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "John Di Giovanni"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10918b68-b442-4895-b8a6-57f65274a39e.jpg?1783914676"
        ruling("2023-10-13", "If Wilfred Mott leaves the battlefield after its ability has triggered but before it resolves, use the number of time counters it had on it the last time it was on the battlefield to determine the value of X.")
    }
}
