package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MachineManModelX51 = card("Machine Man, Model X-51") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Robot Hero"
    power = 2
    toughness = 3
    oracleText = "Whenever you cast a noncreature spell, put a +1/+1 counter on Machine Man and he gains flying " +
        "until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "751"
        artist = "Carlos Dattoli"
        flavorText = "\"They made me in their own image, then condemned me to death for being too human.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b15fcd0a-ad2a-4265-a4f6-c11d361ad686.jpg?1783903028"
    }
}
