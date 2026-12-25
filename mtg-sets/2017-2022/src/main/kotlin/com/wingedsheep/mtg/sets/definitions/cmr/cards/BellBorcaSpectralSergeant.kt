package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BellBorcaSpectralSergeant = card("Bell Borca, Spectral Sergeant") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Spirit Soldier"
    toughness = 5
    oracleText = "Note the mana value of each card as it's put into exile.\n" +
        "Bell Borca's power is equal to the greatest number noted for it this turn.\n" +
        "At the beginning of your upkeep, exile the top card of your library. You may play that card this " +
        "turn."

    dynamicPower(DynamicAmounts.highestExiledManaValueNoted())

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Exile.impulse()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "271"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/5602cf54-3c34-4f86-8440-13ac28ace68c.jpg?1783928777"
        ruling("2020-11-10", "You'll still pay all costs for a spell cast this way, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2020-11-10", "If a card in exile has {X} in its mana cost, X is considered to be 0.")
        ruling("2020-11-10", "You must follow the normal timing permissions and restrictions for the card exiled by Bell Borca's last ability. If it's a land, you can't play it unless you have land plays available.")
        ruling("2020-11-10", "If you don't play the exiled card, it remains exiled.")
        ruling("2020-11-10", "Look at the card in exile, not its previous zone, to determine its mana value.")
        ruling("2020-11-10", "While not on the battlefield, and before any cards are noted for it each turn, Bell Borca's power is 0.")
        ruling("2020-11-10", "Bell Borca notes mana values only if it's on the battlefield as a card is put into exile.")
    }
}
