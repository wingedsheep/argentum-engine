package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JaredCarthalion = card("Jared Carthalion") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Planeswalker — Jared"
    oracleText = "+1: Create a 3/3 Kavu creature token with trample that's all colors.\n" +
        "−3: Choose up to two target creatures. For each of them, put a number of +1/+1 counters on it " +
        "equal to the number of colors it is.\n" +
        "−6: Return target multicolored card from your graveyard to your hand. If that card was all " +
        "colors, draw a card and create two Treasure tokens.\n" +
        "Jared Carthalion can be your commander."

    startingLoyalty = 5

    loyaltyAbility(+1) {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Kavu"),
            colors = setOf(Color.WHITE, Color.BLUE, Color.BLACK, Color.RED, Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/e/5/e50f89a6-26bd-4144-8c4a-ee9f293bd9c4.jpg?1783921131"
        )
    }

    loyaltyAbility(-3) {
        targets(TargetFilter.Creature, count = 2, minCount = 0)
        effect = Effects.ForEachTarget(
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.targetColorCount(), EffectTarget.ContextTarget(0))
        )
    }

    loyaltyAbility(-6) {
        val t = target(TargetFilter(GameObjectFilter.Multicolored.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Any.exactlyColors(5), t),
            Effects.ReturnToHandFromGraveyard(t) then Effects.DrawCards(1) then Effects.CreateTreasure(2),
            Effects.ReturnToHandFromGraveyard(t)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Manuel Castañón"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5acffa48-9e3f-4ba3-a55f-d459307f46df.jpg?1783921476"
    }
}
