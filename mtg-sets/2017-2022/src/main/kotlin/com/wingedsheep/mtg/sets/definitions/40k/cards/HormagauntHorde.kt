package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ravenous
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HormagauntHorde = card("Hormagaunt Horde") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 1
    toughness = 1
    oracleText = "Ravenous (This creature enters with X +1/+1 counters on it. If X is 5 or more, draw a card when " +
        "it enters.)\n" +
        "Endless Swarm — Whenever a land you control enters, you may pay {2}{G}. If you do, return this " +
        "card from your graveyard to your hand."

    ravenous()

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(ManaCost.parse("{2}{G}"), Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93★"
        artist = "Nikola Matkovic"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/0666bb2e-bd40-4487-953f-8eece37ad0df.jpg?1783920875"
        ruling("2022-10-07", "A creature with ravenous gets its counters as it enters the battlefield. It doesn't enter the battlefield first and then get its counters. Any triggered ability that looks for a creature with a certain power or toughness entering the battlefield will see the counters when it checks to see if it should trigger.")
        ruling("2022-10-07", "Players can respond to the triggered ability, but once it starts resolving and you decide whether to pay {2}{G}, it's too late for anyone to respond.")
        ruling("2022-10-07", "The triggered ability that checks to see if X is 5 or greater refers to the value of X that was chosen as the spell was cast, which may be different from the number of counters it entered with if there are replacement effects involved. This is also true for any other ability that it has which refers to X and triggers when it enters the battlefield.")
        ruling("2022-10-07", "If another permanent enters the battlefield as a copy of a creature with Ravenous, it will not enter with any counters from the ravenous ability.")
        ruling("2022-10-07", "If a permanent spell with ravenous is copied, the copy will have the same value for X, and the token permanent that the spell becomes as it enters the battlefield will enter with X counters.")
        ruling("2022-10-07", "The Endless Swarm ability triggers whenever a land enters the battlefield under your control for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
        ruling("2022-10-07", "The Endless Swarm ability triggers only if Hormagaunt Horde is in your graveyard at the moment the land enters the battlefield.")
    }
}
