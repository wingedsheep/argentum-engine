package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Withstand = card("Withstand") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 3 damage that would be dealt to any target this turn.\n" +
        "Draw a card."

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.PreventNextDamage(3, recipient) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Ron Spears"
        flavorText = "\"Defense is as much a part of war as offense, the shield as important a tool as the sword.\"\n—Alovnek, Boros guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb458f79-13dd-4446-be75-463f19548867.jpg"
        ruling("2006-02-01", "You draw a card when Withstand resolves, not when damage is prevented.")
    }
}
