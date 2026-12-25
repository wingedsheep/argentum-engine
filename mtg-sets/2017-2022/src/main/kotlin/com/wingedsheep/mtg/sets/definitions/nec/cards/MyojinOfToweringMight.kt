package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyojinOfToweringMight = card("Myojin of Towering Might") {
    manaCost = "{5}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 8
    toughness = 8
    oracleText = "Myojin of Towering Might enters with an indestructible counter on it if you cast it from your hand.\n" +
        "Remove an indestructible counter from Myojin of Towering Might: Distribute eight +1/+1 counters " +
        "among any number of target creatures you control. They gain trample until end of turn."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.INDESTRUCTIBLE,
            count = 1,
            selfOnly = true,
            condition = Conditions.YouCastIt(Zone.HAND)
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.INDESTRUCTIBLE)
        targets(TargetFilter.CreatureYouControl, count = 8, minCount = 0)
        effect = Effects.DistributeCountersAmongTargets(8) then
            Effects.ForEachTarget(Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54803ba5-a2d7-4997-8e76-298aff6e1aff.jpg?1783923984"
        ruling("2022-02-18", "You choose how to distribute the counters as you activate Myojin of Towering Might's last ability. Each target must get at least one counter. Notably, you cannot choose more than eight targets just to give more creatures trample.")
    }
}
