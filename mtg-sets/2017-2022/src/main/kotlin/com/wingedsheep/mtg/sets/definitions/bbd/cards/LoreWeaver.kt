package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity

val LoreWeaver = card("Lore Weaver") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Partner with Ley Weaver (When this creature enters, target player may put Ley Weaver into their hand from their library, then shuffle.)\n" +
        "{5}{U}{U}: Target player draws two cards."

    partnerWith("Ley Weaver")

    activatedAbility {
        cost = Costs.Mana("{5}{U}{U}")
        val player = target(Targets.Player)
        effect = Effects.DrawCards(2, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3366998-5ea0-4dcd-bf2a-f654b1c68e93.jpg?1783934871"
        ruling("2018-06-08", "A nonlegendary creature can’t be your commander, even if it has a “partner with” ability.")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren’t included in the ability’s reminder text.")
        ruling("2018-06-08", "“Partner with [name]” represents two abilities. The first is a triggered ability: “When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.”")
    }
}
