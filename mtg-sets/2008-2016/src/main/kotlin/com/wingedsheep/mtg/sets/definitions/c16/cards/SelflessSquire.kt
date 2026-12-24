package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SelflessSquire = card("Selfless Squire") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "Flash\n" +
        "When this creature enters, prevent all damage that would be dealt to you this turn.\n" +
        "Whenever damage that would be dealt to you is prevented, put that many +1/+1 counters on this " +
        "creature."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PreventDamage()
    }

    triggeredAbility {
        trigger = Triggers.you.damagePrevented()
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Tony Foti"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d7bc9a0-bbc9-406d-83c1-ad7c06891463.jpg?1783937092"
        ruling("2016-11-08", "Selfless Squire's first triggered ability prevents all damage that would be dealt to you this turn after the triggered ability resolves, even if Selfless Squire leaves the battlefield.")
        ruling("2016-11-08", "Selfless Squire's second triggered ability doesn't trigger only when damage is prevented by its first triggered ability's effect. Any effect that uses the word \"prevent\" will cause it to trigger.")
    }
}
