package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val EcstaticElectromancer = card("Ecstatic Electromancer") {
    manaCost = "{1}{U/R}{U/R}"
    colorIdentity = "RU"
    typeLine = "Creature — Goblin Wizard"
    power = 2
    toughness = 3
    oracleText = "Prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn.)\n" +
        "Whenever this creature enters or attacks, you may discard a card. If you do, draw a card."

    prowess()

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Patterns.Hand.discardUpToThenDraw(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Caio Monteiro"
        flavorText = "Her theories are grounded. Her experiments are not."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55a98076-80a8-4aaa-a539-554d338f86ce.jpg?1783912575"
    }
}
