package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LandscaperColos = card("Landscaper Colos") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Goat Beast"
    power = 4
    toughness = 6
    oracleText = "When this creature enters, put target card from an opponent's graveyard on the bottom of their library.\n" +
        "Basic landcycling {1}{W} ({1}{W}, Discard this card: Search your library for a basic land card, reveal it, put it into your hand, then shuffle.)"

    keywordAbility(KeywordAbility.basicLandcycling("{1}{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val x = target(TargetFilter.CardInGraveyard.ownedByOpponent())
        effect = Effects.PutOnBottomOfLibrary(x)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f45a9e86-133e-4626-a239-73ef88d9ae12.jpg?1783926891"
        ruling("2021-06-18", "Typecycling is a form of cycling. Any ability that triggers on a card being cycled also triggers on a card being typecycled. Any ability that stops a cycling ability from being activated also stops a typecycling ability from being activated.")
        ruling("2021-06-18", "Unlike the normal cycling ability, typecycling doesn't allow you to draw a card. Rather, it lets you search your library for a card with the type or types indicated by the ability name. For example, a card with basic landcycling lets you search for a basic land card, and a card with Wizardcycling lets you search for a Wizard card.")
    }
}
