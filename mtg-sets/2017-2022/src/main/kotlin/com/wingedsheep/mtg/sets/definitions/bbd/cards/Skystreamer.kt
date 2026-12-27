package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Skystreamer = card("Skystreamer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 3
    toughness = 2
    oracleText = "Assist (Another player can pay up to {4} of this spell's cost.)\n" +
        "Flying\n" +
        "When this creature enters, target player gains 4 life."

    keywords(Keyword.ASSIST, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.GainLife(4, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Dan Murayama Scott"
        flavorText = "Victories at Valor's Reach are broadcast via griffins in the sky above."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89d87407-7f92-47d6-bd89-69f39e0e0820.jpg?1783934871"
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
    }
}
