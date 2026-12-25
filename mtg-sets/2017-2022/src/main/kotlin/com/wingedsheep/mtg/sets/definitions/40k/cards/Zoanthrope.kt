package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ravenous
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val Zoanthrope = card("Zoanthrope") {
    manaCost = "{X}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Tyranid"
    power = 0
    toughness = 0
    oracleText = "Ravenous (This creature enters with X +1/+1 counters on it. If X is 5 or more, draw a card when " +
        "it enters.)\n" +
        "Flying, ward {2}\n" +
        "Warp Blast — When this creature enters, it deals X damage to any target."

    ravenous()

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.castX(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149★"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3540411d-8611-4c74-9deb-e13dae25bbd6.jpg?1783920826"
        ruling("2022-10-07", "If a permanent spell with ravenous is copied, the copy will have the same value for X, and the token permanent that the spell becomes as it enters the battlefield will enter with X counters.")
        ruling("2022-10-07", "The triggered ability that checks to see if X is 5 or greater refers to the value of X that was chosen as the spell was cast, which may be different from the number of counters it entered with if there are replacement effects involved. This is also true for any other ability that it has which refers to X and triggers when it enters the battlefield.")
        ruling("2022-10-07", "If another permanent enters the battlefield as a copy of a creature with Ravenous, it will not enter with any counters from the ravenous ability.")
        ruling("2022-10-07", "A creature with ravenous gets its counters as it enters the battlefield. It doesn't enter the battlefield first and then get its counters. Any triggered ability that looks for a creature with a certain power or toughness entering the battlefield will see the counters when it checks to see if it should trigger.")
    }
}
