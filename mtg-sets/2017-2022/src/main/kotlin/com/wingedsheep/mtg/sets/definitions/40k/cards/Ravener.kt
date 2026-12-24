package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ravenous
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Ravener = card("Ravener") {
    manaCost = "{X}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 0
    toughness = 0
    oracleText = "Flash\n" +
        "Ravenous (This creature enters with X +1/+1 counters on it. If X is 5 or more, draw a card when " +
        "it enters.)\n" +
        "When this creature enters, target creature attacks target opponent this turn if able."

    keywords(Keyword.FLASH)

    ravenous()

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        val opponent = target(Targets.Opponent)
        effect = Effects.MarkMustAttackThisTurn(t, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138★"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d041e47-fdc3-4e64-970d-d757a9330194.jpg?1783920836"
        ruling("2022-10-07", "If another permanent enters the battlefield as a copy of a creature with Ravenous, it will not enter with any counters from the ravenous ability.")
        ruling("2022-10-07", "If a permanent spell with ravenous is copied, the copy will have the same value for X, and the token permanent that the spell becomes as it enters the battlefield will enter with X counters.")
        ruling("2022-10-07", "The triggered ability that checks to see if X is 5 or greater refers to the value of X that was chosen as the spell was cast, which may be different from the number of counters it entered with if there are replacement effects involved. This is also true for any other ability that it has which refers to X and triggers when it enters the battlefield.")
        ruling("2022-10-07", "A creature with ravenous gets its counters as it enters the battlefield. It doesn't enter the battlefield first and then get its counters. Any triggered ability that looks for a creature with a certain power or toughness entering the battlefield will see the counters when it checks to see if it should trigger.")
    }
}
