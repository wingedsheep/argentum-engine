package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MidsummerRevel = card("Midsummer Revel") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "{G}, Sacrifice this enchantment: Create X 3/3 green Beast creature tokens, where X is the number " +
        "of verse counters on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.SacrificeSelf)
        effect = Effects.CreateToken(
            count = DynamicAmounts.lastKnownSourceCounters(CounterType.VERSE),
            power = 3,
            toughness = 3,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Beast")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "268"
        artist = "Steve Firchow"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b40a7f65-10fe-4ce5-ad1c-be53a635d7a9.jpg?1783946311"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
