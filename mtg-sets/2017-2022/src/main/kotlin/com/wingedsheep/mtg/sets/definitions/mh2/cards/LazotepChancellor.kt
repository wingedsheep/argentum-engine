package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LazotepChancellor = card("Lazotep Chancellor") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Zombie Wizard"
    power = 1
    toughness = 3
    oracleText = "Whenever you discard a card, you may pay {1}. If you do, amass Zombies 2. (Put two +1/+1 counters " +
        "on an Army you control. It's also a Zombie. If you don't control an Army, create a 0/0 black " +
        "Zombie Army creature token first.)"

    triggeredAbility {
        trigger = Triggers.you.discards()
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.Amass(2, "Zombie"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "203"
        artist = "Josu Hernaiz"
        flavorText = "\"Cease all psychic attacks pending intel on enemy countermeasures.\"\n—Dimir communiqué"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82e68f3d-ef94-4651-a256-c72017f64b21.jpg?1783926815"
        ruling("2023-06-16", "Amass Orcs works the same way, except you create a 0/0 black Orc Army creature token if you don't control an Army. If the Army creature you chose isn't already an Orc, it becomes an Orc in addition to its other types. By combining cards with amass Orcs and amass Zombies, you can end up with an Orc Zombie Army.")
        ruling("2023-06-16", "If you don't control an Army, the Zombie Army token you create enters the battlefield as a 0/0 creature before receiving counters. Any abilities that trigger when a creature with a certain power enters the battlefield, such as that of Mentor of the Meek, will see the token enter as a 0/0 creature before it gets +1/+1 counters.")
        ruling("2023-06-16", "In the rare case that you control multiple Army creatures (perhaps because you played a creature with changeling) while you amass Zombies, you choose which of your Army creatures to put the +1/+1 counters on. If that creature isn't a Zombie, it becomes a Zombie in addition to its other types.")
        ruling("2023-06-16", "Amass abilities are now written as \"amass [subtype] N.\" Previous cards with amass have received errata to say \"amass Zombies N.\"")
        ruling("2023-06-16", "Some cards refer to the \"amassed Army.\" That means the Army creature you chose to receive counters, even if no counters were placed on it for some reason.")
        ruling("2023-06-16", "To amass Zombies N, if you don't control an Army creature, create a 0/0 black Zombie Army creature token. Then you choose an Army creature you control and put N +1/+1 counters on it. If that Army isn't already a Zombie, it becomes a Zombie in addition to its other types.")
    }
}
