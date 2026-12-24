package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BloodsporeThrinax = card("Bloodspore Thrinax") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard"
    power = 2
    toughness = 2
    oracleText = "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that " +
        "many +1/+1 counters on it.)\n" +
        "Each other creature you control enters with an additional X +1/+1 counters on it, where X is the " +
        "number of +1/+1 counters on this creature."

    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.countersOn(EffectTarget.GrantingSource, CounterType.PLUS_ONE_PLUS_ONE),
            otherOnly = true,
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1b1610b-5932-4ddc-9641-263fe08ef053.jpg?1783938110"
        ruling("2020-08-07", "If Bloodspore Thrinax enters the battlefield at the same time as other creatures you control, those creatures won't get additional +1/+1 counters from Bloodspore Thrinax's last ability. Those creatures also can't be devoured by Bloodspore Thrinax.")
    }
}
