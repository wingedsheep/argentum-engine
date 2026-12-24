package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SequenceEngine = card("Sequence Engine") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Exile target creature card with mana value X from a graveyard. Create a 0/0 green and " +
        "blue Fractal creature token. Put X +1/+1 counters on it. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val t = target(TargetFilter.CreatureInGraveyard.manaValueEqualsX())
        effect = Effects.Exile(t) then
            Effects.CreateToken(
                power = 0,
                toughness = 0,
                colors = setOf(Color.GREEN, Color.BLUE),
                creatureTypes = setOf("Fractal"),
                imageUri = "https://cards.scryfall.io/normal/front/9/1/910f48ab-b04e-4874-b31d-a86a7bc5af14.jpg?1783927192",
            ) then Effects.AddCountersToCollection(
                CollectionSlot.CreatedTokens,
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.xValue(),
            )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Aaron Miller"
        flavorText = "\"Reality, when broken down, is just math.\"\n—Deekah, professor of fractal theory"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae50172c-8896-4ad2-8c83-d349ccca2308.jpg?1783927587"
    }
}
