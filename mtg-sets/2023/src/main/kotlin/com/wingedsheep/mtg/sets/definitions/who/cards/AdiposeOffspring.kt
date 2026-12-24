package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.emerge
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AdiposeOffspring = card("Adipose Offspring") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Alien"
    power = 2
    toughness = 2
    oracleText = "Emerge {5}{W} (You may cast this spell by sacrificing a creature and paying the emerge cost " +
        "reduced by that creature's mana value.)\n" +
        "When this creature enters, create a 2/2 white Alien creature token. If this creature's emerge " +
        "cost was paid, instead create X of those tokens, where X is the sacrificed creature's toughness."

    emerge("{5}{W}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.conditional(Conditions.CompareAmounts(DynamicAmounts.permanentsSacrificedToCast(EffectTarget.Self), ComparisonOperator.GT, 0), DynamicAmounts.sacrificedToughness(), DynamicAmounts.fixed(1)),
            creatureTypes = setOf("Alien"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/2/c/2ce150eb-7d3d-4882-8e1a-2eafe9d9b356.jpg?1783914720"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68f91092-b679-46c1-9f0c-3b286ee1d02f.jpg?1783914683"
        ruling("2023-10-13", "For Adipose Offspring's last ability, use the toughness of the sacrificed creature as it existed when it was last on the battlefield, which may be different from its toughness in the graveyard.")
    }
}
