package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Suncrusher = card("Suncrusher") {
    manaCost = "{9}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 3
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "{4}, {T}, Remove a +1/+1 counter from this creature: Destroy target creature.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Return this creature to its owner's hand."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1))
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1))
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66c22071-959e-4986-aa25-ed883a20796b.jpg?1783944371"
    }
}
