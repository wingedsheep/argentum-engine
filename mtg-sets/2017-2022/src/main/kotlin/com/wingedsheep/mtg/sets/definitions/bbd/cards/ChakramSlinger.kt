package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity

val ChakramSlinger = card("Chakram Slinger") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 4
    oracleText = "Partner with Chakram Retriever (When this creature enters, target player may put Chakram Retriever into their hand from their library, then shuffle.)\n" +
        "{R}, {T}: This creature deals 2 damage to target player or planeswalker."

    partnerWith("Chakram Retriever")

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3414b206-caff-4240-82ed-a1bb9c763d2f.jpg?1783934873"
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "A nonlegendary creature can't be your commander, even if it has a \"partner with\" ability.")
    }
}
