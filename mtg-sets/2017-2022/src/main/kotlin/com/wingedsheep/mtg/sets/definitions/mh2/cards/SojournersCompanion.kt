package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val SojournersCompanion = card("Sojourner's Companion") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Salamander"
    power = 4
    toughness = 4
    oracleText = "Affinity for artifacts\n" +
        "Artifact landcycling {2} ({2}, Discard this card: Search your library for an artifact land card, reveal it, put it into your hand, then shuffle.)"

    keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT))
    keywordAbility(KeywordAbility.Cycling(
        cost = ManaCost.parse("{2}"),
        searchFilter = GameObjectFilter.Artifact and GameObjectFilter.Land,
        displayPrefix = "Artifact landcycling"
    ))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "235"
        artist = "Lius Lasahido"
        flavorText = "Before Phyrexia's corruption, many of Mirrodin's creatures were more curious than cruel."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c6af084-eee7-4259-a58b-a866e0cf171b.jpg?1783926801"
        ruling("2021-06-18", "Unlike the normal cycling ability, typecycling doesn't allow you to draw a card. Rather, it lets you search your library for a card with the type or types indicated by the ability name. For example, a card with basic landcycling lets you search for a basic land card, and a card with Wizardcycling lets you search for a Wizard card.")
        ruling("2021-06-18", "Typecycling is a form of cycling. Any ability that triggers on a card being cycled also triggers on a card being typecycled. Any ability that stops a cycling ability from being activated also stops a typecycling ability from being activated.")
    }
}
