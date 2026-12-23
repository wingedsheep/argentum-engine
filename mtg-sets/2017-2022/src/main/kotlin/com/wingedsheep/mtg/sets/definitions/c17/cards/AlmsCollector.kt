package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.references.Player

val AlmsCollector = card("Alms Collector") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Cleric"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "If an opponent would draw two or more cards, instead you and that player each draw a card."

    keywords(Keyword.FLASH)

    replacementEffect(
        ReplaceDrawWith(
            appliesTo = EventPattern.DrawCardsEvent(Player.EachOpponent, amount = 2),
            replacementEffect = Effects.ForEachPlayer(
                Player.ActivePlayerFirst,
                Effects.If(
                    Conditions.Any(
                        Conditions.PlayerIs(Player.You, Player.TriggeringPlayer),
                        Conditions.PlayerIs(Player.You, Player.ControllerOfSource),
                    ),
                    Effects.DrawCards(1),
                ),
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Bram Sels"
        flavorText = "\"There is no justice when some profit and others go without.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fe88f96-fd3a-44e5-aa05-3bc63581e33d.jpg?1783935952"
        ruling("2017-08-25", "If two players each control an Alms Collector and an effect instructs them to each draw two or more cards, the replacement effect of each Alms Collector is applied and both players end up drawing two cards.")
        ruling("2017-08-25", "To determine whether a player is instructed to draw multiple once or instructed multiple times to draw one card, count how many times the word “draw” is used. Alms Collector’s replacement effect watches for one “draw” that instructs a player to draw multiple cards (including instructions to “draw a card for each. . .”).")
        ruling("2017-08-25", "If an effect puts cards into a player’s hand without using the word “draw” at all, Alms Collector’s replacement effect doesn’t apply.")
        ruling("2017-08-25", "If two players each control an Alms Collector and a third player would draw two or more cards, the third player chooses which Alms Collector’s replacement effect will apply, and therefore which of the first two players draws a card.")
        ruling("2017-08-25", "Alms Collector’s replacement effect applies to an instruction to draw more than one card before any replacement effects apply to individual cards drawn. For example, if you have a card with dredge in your graveyard, you can’t dredge it before the effect of Divination is modified by Alms Collector’s replacement effect.")
        ruling("2017-08-25", "Once a replacement effect has been applied to an event, it can’t be applied again to the resulting events. For example, once Alms Collector’s replacement effect has modified the effect of a player’s Divination, Thought Reflection can double that player’s resulting card draw without Alms Collector’s replacement effect applying again.")
    }
}
