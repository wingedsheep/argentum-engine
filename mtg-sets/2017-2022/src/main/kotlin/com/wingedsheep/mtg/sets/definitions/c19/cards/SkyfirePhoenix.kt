package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkyfirePhoenix = card("Skyfire Phoenix") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "When you cast your commander, return this card from your graveyard to the battlefield."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.commander().ownedByYou())
        triggerZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Greg Staples"
        flavorText = "Its fury sets the clouds alight."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/605b0d7d-4ece-4ad8-bf59-86ac121ccafe.jpg?1783932804"
        ruling("2019-08-23", "Skyfire Phoenix's triggered ability resolves before the commander spell that caused the ability to trigger. The ability resolves even if that commander spell is countered.")
    }
}
