package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MockingbirdBobbiMorse = card("Mockingbird, Bobbi Morse") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever Mockingbird is dealt damage, put a +1/+1 counter on her. (She must survive the damage to " +
        "get the counter.)"

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "522"
        artist = "Bachzim"
        flavorText = "\"How did I get here? I'm not rich. Not a mutant. Not a natural. I just try harder.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/895f7959-4780-4215-a3d3-36a038ebb000.jpg?1783903107"
    }
}
