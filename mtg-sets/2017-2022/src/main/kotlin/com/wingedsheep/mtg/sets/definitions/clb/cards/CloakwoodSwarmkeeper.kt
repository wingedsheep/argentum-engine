package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CloakwoodSwarmkeeper = card("Cloakwood Swarmkeeper") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Ranger"
    power = 1
    toughness = 1
    oracleText = "Gathered Swarm — Whenever one or more tokens you control enter, put a +1/+1 counter on this " +
        "creature."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.youControl().token()).enter()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "222"
        artist = "Yangtian Li"
        flavorText = "When he's threatened, the forest buzzes and the air hums with dragonfly wings."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6918a85-1a10-4a73-917c-23bd0a877a04.jpg?1783922722"
    }
}
