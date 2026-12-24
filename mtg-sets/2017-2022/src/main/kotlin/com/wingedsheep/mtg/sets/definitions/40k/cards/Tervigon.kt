package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ravenous
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val Tervigon = card("Tervigon") {
    manaCost = "{X}{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 0
    toughness = 0
    oracleText = "Ravenous (This creature enters with X +1/+1 counters on it. If X is 5 or more, draw a card when " +
        "it enters.)\n" +
        "Trample\n" +
        "Spawn Termagants — Whenever this creature deals combat damage to a player, create that many 1/1 " +
        "green Tyranid creature tokens."

    ravenous()

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.triggerDamageAmount(),
            creatureTypes = setOf("Tyranid"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/3/6/3671216a-4184-4a35-a603-6eff963d09b1.jpg?1783920658"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50909e0e-0bed-423a-beb4-a24b14e95edc.jpg?1783920869"
        ruling("2022-10-07", "If a permanent spell with ravenous is copied, the copy will have the same value for X, and the token permanent that the spell becomes as it enters the battlefield will enter with X counters.")
        ruling("2022-10-07", "The triggered ability that checks to see if X is 5 or greater refers to the value of X that was chosen as the spell was cast, which may be different from the number of counters it entered with if there are replacement effects involved. This is also true for any other ability that it has which refers to X and triggers when it enters the battlefield.")
        ruling("2022-10-07", "If another permanent enters the battlefield as a copy of a creature with Ravenous, it will not enter with any counters from the ravenous ability.")
        ruling("2022-10-07", "A creature with ravenous gets its counters as it enters the battlefield. It doesn't enter the battlefield first and then get its counters. Any triggered ability that looks for a creature with a certain power or toughness entering the battlefield will see the counters when it checks to see if it should trigger.")
    }
}
