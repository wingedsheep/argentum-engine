package com.wingedsheep.mtg.sets.definitions.ydmu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val OracleOfTheAlpha = card("Oracle of the Alpha") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Wizard"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, conjure the Power Nine into your library, then shuffle.\n" +
        "Whenever this creature attacks, scry 1."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Conjure("Ancestral Recall", Zone.LIBRARY) then
            Effects.Conjure("Black Lotus", Zone.LIBRARY) then
            Effects.Conjure("Mox Emerald", Zone.LIBRARY) then
            Effects.Conjure("Mox Jet", Zone.LIBRARY) then
            Effects.Conjure("Mox Pearl", Zone.LIBRARY) then
            Effects.Conjure("Mox Ruby", Zone.LIBRARY) then
            Effects.Conjure("Mox Sapphire", Zone.LIBRARY) then
            Effects.Conjure("Time Walk", Zone.LIBRARY) then
            Effects.Conjure("Timetwister", Zone.LIBRARY) then
            Effects.ShuffleLibrary()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/003cb181-7b1d-474a-ba26-84319791bc2b.jpg?1783921003"
        ruling("2024-11-08", "You do not need to own an actual copy of a card in order to conjure it, and a conjured card does not need to obey format legality or deckbuilding restrictions. For example, in a game of Mystery Booster 2 Limited, Toralf’s Disciple can conjure Lightning Bolts into your deck, even though the card Lightning Bolt isn’t found in Mystery Booster 2 and isn’t normally legal in the Limited format.")
        ruling("2024-11-08", "The “Power Nine” are Ancestral Recall, Black Lotus, Mox Emerald, Mox Jet, Mox Pearl, Mox Ruby, Mox Sapphire, Timetwister, and Time Walk.")
        ruling("2024-11-08", "Conjured cards are not tokens. Treat conjured cards just as you would treat regular cards. They can move between zones just like any other card and continue to exist for the duration of the game. At the end of the game, make sure to remove all conjured cards from your deck.")
        ruling("2024-11-08", "To conjure a card in a game of tabletop Magic, use the Gatherer card database at Gatherer.Wizards.com to find the official text for the card you’re conjuring. Then put the appropriate conjured card into the appropriate zone.")
        ruling("2024-11-08", "You might think Yargle, Glutton of Urborg is part of the “Power Nine” because he has a power of 9. You would be wrong, but we encourage you not to debate this in front of Yargle.")
        ruling("2024-11-08", "You can represent conjured cards using objects from outside the game so long as the game state remains clear and understandable to all players. You might need to get creative. For example, while a conjured card is in a public zone, you can represent it by writing on a piece of paper or using some kind of token. But if a conjured card is put into a hidden zone, you must add an object to that zone which, while face down, is indistinguishable from other cards in your deck.")
        ruling("2024-11-08", "A conjured card’s owner is the player who was instructed to conjure it.")
    }
}
