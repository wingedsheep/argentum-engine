package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WorzelTheProtector = card("Worzel, the Protector") {
    manaCost = "{1}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Worzel"
    oracleText = "0: Create a 1/1 white Cat creature token with \"{T}: Put a loyalty counter on each planeswalker " +
        "you control.\"\n" +
        "−1: Look at the top six cards of your library. You may reveal a planeswalker or basic Plains card " +
        "from among them and put it into your hand. Put the rest on the bottom of your library in a random " +
        "order.\n" +
        "−8: Create ten Scryb Sprites tokens. (They're {G} 1/1 Faerie creatures with flying.)\n" +
        "Worzel, the Protector can be your commander."

    startingLoyalty = 4

    loyaltyAbility(0) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Cat"),
            colors = setOf(Color.WHITE),
            activatedAbilities = listOf(grantedActivatedAbility {
                    cost = Costs.Tap
                    effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Planeswalker.youControl()), Effects.AddCounters(CounterType.LOYALTY, 1, EffectTarget.IterationEntity))
                }),
        )
    }

    loyaltyAbility(-1) {
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            6, GameObjectFilter.Planeswalker or GameObjectFilter.BasicLand.withSubtype("Plains"),
            "Choose a planeswalker or basic Plains card"
        )
    }

    loyaltyAbility(-8) {
        effect = Effects.CreatePredefinedToken("Scryb Sprites", count = 10)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/309a0207-41a3-4038-98c2-fc9badbf671c.jpg?1792739700"
    }
}
