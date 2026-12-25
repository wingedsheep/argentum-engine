package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrygonPrime = card("Trygon Prime") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 4
    toughness = 4
    oracleText = "Subterranean Assault — Whenever this creature attacks, put a +1/+1 counter on it and a +1/+1 " +
        "counter on up to one other target attacking creature. That creature can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.AttackingCreature.other(), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143★"
        artist = "Mathias Kollros"
        flavorText = "The walls of the Necron tomb were unbreakable. The ground beneath it was not."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/450509b6-d496-40ee-b3bc-0b4accb9f7ef.jpg?1783920831"
        ruling("2022-10-07", "\"That creature\" refers to the other target attacking creature. It doesn't refer to Trygon Prime, even if you didn't choose a target.")
    }
}
