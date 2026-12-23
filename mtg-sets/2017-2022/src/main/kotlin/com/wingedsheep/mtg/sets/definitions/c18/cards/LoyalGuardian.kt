package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoyalGuardian = card("Loyal Guardian") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Lieutenant — At the beginning of combat on your turn, if you control your commander, put a +1/+1 " +
        "counter on each creature you control."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Robbie Trevino"
        flavorText = "Each scar on its hide is a badge of honor."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fc62139-cbb3-43e2-852e-9242a8a53153.jpg?1783934333"
        ruling("2018-07-13", "If you have multiple commanders, you need to control only one for the lieutenant effect to happen.")
        ruling("2018-07-13", "The lieutenant effect happens only once each combat, even if you somehow control multiple commanders (perhaps because you have two commanders with a partner ability from the Battlebond™ set).")
        ruling("2018-07-13", "If you don't control your commander as the lieutenant ability resolves, you won't get its effect.")
    }
}
