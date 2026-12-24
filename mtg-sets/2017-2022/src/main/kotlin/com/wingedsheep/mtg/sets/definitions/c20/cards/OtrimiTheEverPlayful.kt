package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OtrimiTheEverPlayful = card("Otrimi, the Ever-Playful") {
    manaCost = "{3}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Nightmare Beast"
    power = 6
    toughness = 6
    oracleText = "Mutate {1}{B}{G}{U} (If you cast this spell for its mutate cost, put it over or under target " +
        "non-Human creature you own. They mutate into the creature on top plus all abilities from under it.)\n" +
        "Trample\n" +
        "Whenever this creature deals combat damage to a player, return target creature card with mutate " +
        "from your graveyard to your hand."

    keywordAbility(KeywordAbility.mutate("{1}{B}{G}{U}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.CreatureInYourGraveyard.withKeyword(Keyword.MUTATE))
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "12"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/639df7bc-b87d-4bf5-8005-8eabc54e955b.jpg?1783931231"
        ruling("2020-04-17", "If Otrimi deals combat damage to a player at the same time that it’s dealt lethal damage, Otrimi (or any other creature card with mutate that was merged with it) can be the target of its triggered ability.")
    }
}
