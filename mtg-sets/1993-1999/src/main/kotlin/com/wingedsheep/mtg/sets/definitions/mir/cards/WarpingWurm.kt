package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WarpingWurm = card("Warping Wurm") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Wurm"
    power = 1
    toughness = 1
    oracleText = "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "At the beginning of your upkeep, this creature phases out unless you pay {2}{G}{U}.\n" +
        "Whenever this creature phases in, put a +1/+1 counter on it."

    keywords(Keyword.PHASING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(cost = Costs.pay.Mana("{2}{G}{U}"), suffer = Effects.PhaseOut())
    }

    triggeredAbility {
        trigger = Triggers.self.phasesIn()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "287"
        artist = "Scott M. Fischer"
        flavorText = "Even wurms start out small."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2c41d0f-f1db-4797-b245-7de12ffa3a0d.jpg?1783947048"
    }
}
