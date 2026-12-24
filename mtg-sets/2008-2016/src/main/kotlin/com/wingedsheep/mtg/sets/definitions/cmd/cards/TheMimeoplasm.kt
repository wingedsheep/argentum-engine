package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CopyEntryCounters
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheMimeoplasm = card("The Mimeoplasm") {
    manaCost = "{2}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Ooze"
    power = 0
    toughness = 0
    oracleText = "As The Mimeoplasm enters, you may exile two creature cards from graveyards. If you do, it enters " +
        "as a copy of one of those cards with a number of additional +1/+1 counters on it equal to the " +
        "power of the other card."

    replacementEffect(
        EntersAsCopy(
            copyFromZone = Zone.GRAVEYARD,
            copyFilter = GameObjectFilter.Creature,
            exileCopiedCard = true,
            additionalExileCounters = CopyEntryCounters(count = DynamicAmounts.sourcePower())
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "210"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20ffedd2-0575-4050-b687-fa1212966c46.jpg?1783941174"
        ruling("2011-09-22", "Treat The Mimeoplasm as though it were the creature card it's copying entering the battlefield. Any \"As [this card] enters,\" \"[This card] enters with,\" and \"When [this card] enters\" abilities of that creature card will work.")
        ruling("2011-09-22", "You choose which one The Mimeoplasm is copying and which one determines how many +1/+1 counters are placed on The Mimeoplasm as The Mimeoplasm enters.")
        ruling("2011-09-22", "Specifically, if The Mimeoplasm as a copy of a creature card that enters the battlefield with a number of +1/+1 counters, The Mimeoplasm will enter with those +1/+1 counters and +1/+1 counters equal to the power of the other exiled card.")
        ruling("2011-09-22", "You can't choose to exile just one creature card.")
        ruling("2011-09-22", "The two creature cards may come from the same graveyard or different graveyards.")
    }
}
