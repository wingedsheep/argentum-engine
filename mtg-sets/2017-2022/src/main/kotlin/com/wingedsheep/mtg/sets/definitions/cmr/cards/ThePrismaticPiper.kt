package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val ThePrismaticPiper = card("The Prismatic Piper") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "If The Prismatic Piper is your commander, choose a color before the game begins. The Prismatic " +
        "Piper is the chosen color.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    chooseCommanderColor = true

    metadata {
        rarity = Rarity.SPECIAL
        collectorNumber = "1"
        artist = "Seb McKinnon"
        flavorText = "It is everything and nothing."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a69e6d8f-f742-4508-a83a-38ae84be228c.jpg?1783928894"
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
    }
}
