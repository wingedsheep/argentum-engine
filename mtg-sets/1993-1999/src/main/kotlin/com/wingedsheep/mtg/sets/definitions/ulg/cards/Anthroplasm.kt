package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Anthroplasm = card("Anthroplasm") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "This creature enters with two +1/+1 counters on it.\n" +
        "{X}, {T}: Remove all +1/+1 counters from this creature and put X +1/+1 counters on it."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Effects.RemoveCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            EffectTarget.Self
        ) then Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.xValue(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Ron Spencer"
        flavorText = "I never metamorphosis I didn't like."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/089e2bc7-0063-47bf-8f66-48bed6eb046b.jpg?1783946250"
        ruling("2009-10-01", "While Anthroplasm does become 0/0 for a moment while its ability resolves, state-based actions are not checked until the ability has finished resolving. By that time, it will have some +1/+1 counters on it (assuming X was greater than 0), and so will not be put into its owner’s graveyard.")
    }
}
