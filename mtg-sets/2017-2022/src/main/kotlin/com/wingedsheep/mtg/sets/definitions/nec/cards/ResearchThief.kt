package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val ResearchThief = card("Research Thief") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Moonfolk Wizard"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Flying\n" +
        "Whenever an artifact creature you control deals combat damage to a player, draw a card."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.ArtifactCreature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Cristi Balanescu"
        flavorText = "The Futurists eagerly supplement their research with their rivals' closely guarded secrets."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0ef159d-657a-4566-b9e0-f545df230025.jpg?1783923994"
    }
}
