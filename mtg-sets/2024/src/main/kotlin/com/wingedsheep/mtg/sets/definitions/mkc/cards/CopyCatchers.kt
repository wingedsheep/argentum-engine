package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CopyCatchers = card("Copy Catchers") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever you surveil, you may pay {1}{U}. If you do, create a token that's a copy of this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.surveils()
        effect = Effects.MayPay(ManaCost.parse("{1}{U}"), Effects.CreateTokenCopyOfTarget(target = EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Edgar Sánchez Hidalgo"
        flavorText = "\"I honestly don't know if they're sabotaging our records or trying to help me sort.\"\n—Kruno, Agency clerk"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af6b5cec-49fa-4f8d-8493-4bb7f3e291e8.jpg?1783913048"
        ruling("2024-02-02", "An ability that triggers “whenever you surveil” triggers after you’re done surveilling, even if you have fewer cards in your library than the number of cards you’re instructed to surveil. It triggers even if you have no cards in your library.")
        ruling("2024-02-02", "The token doesn’t copy whether Copy Catchers is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-02-02", "In the unusual case where Copy Catchers becomes a copy of something else while its triggered ability is on the stack but before it resolves, the token will enter the battlefield as a copy of whatever Copy Catchers is copying. (Do you copy? Over.)")
        ruling("2024-02-02", "The token copy will have Copy Catchers’s abilities and will be able to create copies of itself.")
        ruling("2024-02-02", "If Copy Catchers leaves the battlefield before its triggered ability resolves, the token will still enter the battlefield as a copy of Copy Catchers, using Copy Catchers’s copiable values from when it was last on the battlefield.")
    }
}
