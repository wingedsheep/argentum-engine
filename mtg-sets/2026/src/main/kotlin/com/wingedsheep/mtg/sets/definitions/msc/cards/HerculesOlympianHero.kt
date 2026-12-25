package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HerculesOlympianHero = card("Hercules, Olympian Hero") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Demigod Warrior Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever Hercules attacks, put a +1/+1 counter on him. He gains indestructible until end of turn.\n" +
        "Whenever Hercules is dealt damage for the first time each turn, put that many +1/+1 counters on " +
        "him. (He must survive the damage to get the counters.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        oncePerTurn = true
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77be0e26-90db-41a5-97c2-43cf6ef87ab0.jpg?1783903299"
    }
}
