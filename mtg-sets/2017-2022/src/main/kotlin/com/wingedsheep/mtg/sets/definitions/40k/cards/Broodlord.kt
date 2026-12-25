package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ravenous
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Broodlord = card("Broodlord") {
    manaCost = "{X}{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 3
    toughness = 3
    oracleText = "Ravenous (This creature enters with X +1/+1 counters on it. If X is 5 or more, draw a card when " +
        "it enters.)\n" +
        "Brood Telepathy — When this creature enters, distribute X +1/+1 counters among any number of " +
        "other target creatures you control."

    ravenous()

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.CreatureYouControl.other(), unlimited = true, dynamicMaxCount = DynamicAmounts.castX())
        effect = Effects.DistributeCountersAmongTargets(DynamicAmounts.castX())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89★"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a4bf3cd-6348-4bac-b863-ee4b835c006d.jpg?1783920880"
        ruling("2022-10-07", "You choose how many targets Broodlord's triggered ability has and how the counters are distributed as you put the ability onto the stack. Each target must receive at least one counter.")
        ruling("2022-10-07", "A creature with ravenous gets its counters as it enters the battlefield. It doesn't enter the battlefield first and then get its counters. Any triggered ability that looks for a creature with a certain power or toughness entering the battlefield will see the counters when it checks to see if it should trigger.")
        ruling("2022-10-07", "If a permanent spell with ravenous is copied, the copy will have the same value for X, and the token permanent that the spell becomes as it enters the battlefield will enter with X counters.")
        ruling("2022-10-07", "If another permanent enters the battlefield as a copy of a creature with Ravenous, it will not enter with any counters from the ravenous ability.")
        ruling("2022-10-07", "The triggered ability that checks to see if X is 5 or greater refers to the value of X that was chosen as the spell was cast, which may be different from the number of counters it entered with if there are replacement effects involved. This is also true for any other ability that it has which refers to X and triggers when it enters the battlefield.")
        ruling("2022-10-07", "If some of the creatures are illegal targets as Broodlord's triggered ability tries to resolve, the original distribution of counters still applies and the counters that would have been put on the illegal targets are lost. They won't be put instead on a legal target.")
    }
}
