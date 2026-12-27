package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Spincrusher = card("Spincrusher") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 2
    oracleText = "Whenever this creature blocks, put a +1/+1 counter on it.\n" +
        "Remove a +1/+1 counter from this creature: This creature can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Greg Staples"
        flavorText = "It rolls with the punches."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1269a34-cec6-4978-a109-592723cd80dc.jpg?1783944418"
    }
}
