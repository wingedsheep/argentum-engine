package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.references.Player

val ThoughtSponge = card("Thought Sponge") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sponge"
    power = 1
    toughness = 1
    oracleText = "Flash\n" +
        "This creature enters with a number of +1/+1 counters on it equal to the greatest number of cards " +
        "an opponent has drawn this turn.\n" +
        "When this creature dies, draw cards equal to its power."

    keywords(Keyword.FLASH)

    replacementEffect(
        EntersWithDynamicCounters(count = DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsDrawnThisTurn(), Player.EachOpponent)),
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.DrawCards(DynamicAmounts.triggeringPower())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Jason Kang"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70406543-ba78-4dd8-8f16-3c5a9ee458a1.jpg?1783932811"
        ruling("2019-08-23", "Thought Sponge gets its +1/+1 counters at the moment it enters the battlefield. There's not a time that it's on the battlefield before its replacement effect has applied.")
        ruling("2019-08-23", "Use Thought Sponge's power as it last existed on the battlefield to determine how many cards to draw for its last ability. If that number is negative, you neither draw nor discard cards.")
        ruling("2019-08-23", "Thought Sponge checks the total number of cards drawn by each opponent, not how many were drawn due to a single instruction.")
        ruling("2019-08-23", "Thought Sponge checks how many cards were drawn by opponents this turn, even opponents who have left the game. The greatest number drawn by a single opponent is how many +1/+1 counters it enters with.")
    }
}
