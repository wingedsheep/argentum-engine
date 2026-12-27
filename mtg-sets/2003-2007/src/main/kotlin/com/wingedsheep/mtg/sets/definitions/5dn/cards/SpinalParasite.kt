package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpinalParasite = card("Spinal Parasite") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = -1
    toughness = -1
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "Remove two +1/+1 counters from this creature: Remove a counter from target permanent."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 2)
        val t = target(TargetFilter.Permanent)
        effect = Effects.RemoveCounterOfAnyKind(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aefaec4-741b-4a90-bf2c-e18215aac57c.jpg?1783944373"
        ruling("2004-12-01", "If Spinal Parasite is a 1/1 because it has two +1/+1 counters on it, you can remove both counters to pay for its activated ability.")
        ruling("2004-12-01", "Any permanent is a legal target for Spinal Parasite’s ability, not just one with a counter on it. The player who controls Spinal Parasite chooses which counter to remove from the targeted permanent.")
        ruling("2004-12-01", "Yes, this card’s base power/toughness is -1/-1. If it has five +1/+1 counters on it, it’s a 4/4 creature.")
    }
}
