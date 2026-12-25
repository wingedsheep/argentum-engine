package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KurbisHarvestCelebrant = card("Kurbis, Harvest Celebrant") {
    manaCost = "{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Treefolk"
    power = 0
    toughness = 0
    oracleText = "Kurbis enters with a number of +1/+1 counters on it equal to the amount of mana spent to cast it.\n" +
        "Remove a +1/+1 counter from Kurbis: Prevent all damage that would be dealt this turn to another " +
        "target creature with a +1/+1 counter on it."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.totalManaSpent()))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        val t = target(TargetFilter(GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE)).other())
        effect = Effects.PreventDamage(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ea94e69-36f0-47a6-b7f7-1379625a6955.jpg?1790319392"
        ruling("2021-09-24", "Similarly, if you create a token that's a copy of Kurbis, or if a card enters the battlefield as a copy of Kurbis without being cast, it enters with zero +1/+1 counters on it.")
        ruling("2021-09-24", "Once the activated ability resolves, damage will be prevented even if the creature later loses all of its +1/+1 counters.")
        ruling("2021-09-24", "If you copy Kurbis while it is on the stack (perhaps using an effect like that of Double Major), the copy wasn't cast, so no mana was spent to cast it. That Kurbis will enter with zero +1/+1 counters on it.")
        ruling("2021-09-24", "Kurbis enters with a number of +1/+1 counters on it equal to the total mana spent to cast it, and that number usually won't be the same as X. If you cast Kurbis for {G}{G}, it will enter the battlefield with two +1/+1 counters on it.")
        ruling("2021-09-24", "If a resolving spell enters the battlefield as a copy of Kurbis, it will enter the battlefield with a number of +1/+1 counters equal to the mana spent to cast the spell. For example, if you spend {3}{U} to cast Clone and choose to have it copy Kurbis as it enters the battlefield, it will enter with four +1/+1 counters on it because four mana was spent to cast Clone.")
    }
}
