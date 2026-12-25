package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FrostwebSpider = card("Frostweb Spider") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Spider"
    power = 1
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever this creature blocks a creature with flying, put a +1/+1 counter on this creature at end of combat."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.blocks(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
        )
        description = "Whenever this creature blocks a creature with flying, put a +1/+1 counter on this creature at end of combat."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Greg Hildebrandt"
        flavorText = "Its white webs glitter, mimicking the frost on the tree's branches."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48574974-bdbb-40e8-916a-44c54b08b501.jpg?1783943330"
        ruling("2006-07-15", "If Frostweb Spider blocks a creature with flying that’s just powerful enough to kill it, it will die before it can get the +1/+1 counter.")
        ruling("2006-07-15", "If Frostweb Spider somehow blocks more than one creature with flying during the same combat, its ability will trigger multiple times.")
    }
}
