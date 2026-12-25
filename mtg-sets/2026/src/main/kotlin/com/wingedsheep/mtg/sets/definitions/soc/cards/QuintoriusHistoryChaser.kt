package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val QuintoriusHistoryChaser = card("Quintorius, History Chaser") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Planeswalker — Quintorius"
    oracleText = "Whenever one or more cards leave your graveyard, create a 3/2 red and white Spirit creature token.\n" +
        "+1: You may discard a card. If you do, draw two cards, then mill a card.\n" +
        "−4: Spirits you control gain double strike and vigilance until end of turn.\n" +
        "Quintorius, History Chaser can be your commander."

    startingLoyalty = 5

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).leaveYourGraveyard()
        effect = Effects.CreateToken(
            power = 3, toughness = 2, count = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.RED, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/5/a/5a9c5b21-c770-4fc0-b205-d96862e6be3e.jpg?1783903567"
        )
    }

    loyaltyAbility(1) {
        effect = Effects.MayPay(
            cost = Effects.Discard(1),
            then = Effects.DrawCards(2) then Patterns.Library.mill(1)
        )
    }

    loyaltyAbility(-4) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Spirit"))) {
            Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, it) then Effects.GrantKeyword(Keyword.VIGILANCE, it)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Darren Tan"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/0742f19d-179c-43c4-ab95-4160c56b4384.jpg?1783903867"
        ruling("2026-03-20", "If multiple cards leave your graveyard at the same time, Quintorius's first ability will trigger only once.")
    }
}
