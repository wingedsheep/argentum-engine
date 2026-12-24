package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val TheCouncilOfFour = card("The Council of Four") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Noble"
    power = 0
    toughness = 8
    oracleText = "Whenever a player draws their second card during their turn, you draw a card.\n" +
        "Whenever a player casts their second spell during their turn, you create a 2/2 white Knight " +
        "creature token."

    triggeredAbility {
        trigger = Triggers.anyPlayer.drawsNth(2)
        triggerRestriction = Conditions.IsPlayersTurn(Player.TriggeringPlayer)
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.castsNth(2)
        triggerRestriction = Conditions.IsPlayersTurn(Player.TriggeringPlayer)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Knight"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/5/0/50633bba-9402-4d8c-a277-c370f25bd01f.jpg?1783922325"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "271"
        artist = "Justine Cruz"
        flavorText = "Ambition has a price in Baldur's Gate, and it is paid to the Council."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0873cfa8-046c-4b14-ae22-3fd6a691f763.jpg?1783922695"
    }
}
