package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val CuriousAltisaur = card("Curious Altisaur") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    power = 2
    toughness = 5
    oracleText = "Reach, vigilance\n" +
        "Whenever a Dinosaur you control deals combat damage to a player, draw a card."

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Simon Dominic"
        flavorText = "After long days of squeezing through cramped tunnels, the Sun Empire's dinosaurs were overjoyed to stretch their necks and survey the wonders of the Core."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8f7bfbb-ec03-40a2-8f0c-9d80c3a307a6.jpg?1783913917"
    }
}
