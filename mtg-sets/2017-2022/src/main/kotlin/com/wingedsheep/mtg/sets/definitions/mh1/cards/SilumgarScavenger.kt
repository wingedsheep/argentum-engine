package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.exploit
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilumgarScavenger = card("Silumgar Scavenger") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Bird"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Exploit (When this creature enters, you may sacrifice a creature.)\n" +
        "Whenever another creature you control dies, put a +1/+1 counter on this creature. It gains haste until end of turn if it exploited that creature."

    keywords(Keyword.FLYING)

    exploit()

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.If(
                Conditions.TriggeringEntityWasExploitedBySource,
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49c37d70-799d-464a-972c-11a78ae31272.jpg?1783933120"
        ruling("2020-08-07", "You choose whether to sacrifice a creature and which creature to sacrifice as the exploit ability resolves. A creature can exploit itself.")
        ruling("2020-08-07", "You can't sacrifice more than one creature to any one exploit ability.")
        ruling("2020-08-07", "If Silumgar Scavenger is dealt lethal damage at the same time as another creature you control, it won't receive a counter from its last ability in time to save it.")
        ruling("2020-08-07", "A creature with exploit “exploited that creature” if the controller of the creature's exploit ability sacrificed a creature as the exploit ability resolved.")
    }
}
