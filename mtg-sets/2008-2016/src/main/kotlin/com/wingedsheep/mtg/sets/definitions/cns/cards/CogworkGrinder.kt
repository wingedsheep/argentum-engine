package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.dsl.DynamicAmounts

val CogworkGrinder = card("Cogwork Grinder") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 0
    oracleText = "Draft this card face up.\n" +
        "As you draft a card, you may remove it from the draft face down. (Those cards aren't in your card pool.)\n" +
        "This creature enters with X +1/+1 counters on it, where X is the number of cards you removed from the draft with cards named Cogwork Grinder."

    draftAbility = DraftAbility.COGWORK_GRINDER

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.draftCount(DraftAbility.COGWORK_GRINDER)))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Jasper Sandner"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/807b1ac7-a495-4d67-a6c6-480d1b0522d8.jpg?1783939368"
        ruling("2014-05-29", "You can't remove cards from the draft that you've already drafted. Only cards drafted after you draft Cogwork Grinder may be removed this way.")
        ruling("2014-05-29", "No other player may look at the cards you remove from the draft (unless Cogwork Spy allows a player to).")
        ruling("2014-05-29", "If a Cogwork Grinder owned by another player enters the battlefield under your control, the number of counters it enters with will be based on the number of cards you've removed from the draft with Cogwork Grinders, not the number its owner removed. Unless you also drafted Cogwork Grinder, this will be 0.")
        ruling("2014-05-29", "If you draft multiple Cogwork Grinders, the value for X will be the same for each of them. It doesn't matter that some of the removed cards may have been removed before you drafted the second Cogwork Grinder, for example.")
        ruling("2014-05-29", "A card that is removed from the draft isn't in any player's card pool. That card can't be played in any games associated with that draft.")
        ruling("2014-05-29", "You still draft the card that you remove. This may matter if an ability refers to \"the next card you draft\" or similar. If that card instructs you to draft it face up, do so, then turn it face down as you remove it. If that card instructs you to reveal it as you draft it and then perform additional actions, perform those actions before turning the card face down and removing it from the draft.")
    }
}
