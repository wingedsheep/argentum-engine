package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TenaciousTosk = card("Tenacious Tosk") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tosk Rogue"
    power = 4
    toughness = 4
    oracleText = "This creature can't be blocked by more than one creature.\n" +
        "Whenever this creature deals combat damage to a player, put a +1/+1 counter on it."

    flags(AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "201"
        artist = "Filipe Pagliuso"
        flavorText = "\"I am Tosk, the hunted. I live to outwit the Hunters for another day. To survive until I die with honor. But that will not be my fate.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4adec7ae-b6aa-4018-bbc8-7ad378cbb1f8.jpg?1784036732"
    }
}
