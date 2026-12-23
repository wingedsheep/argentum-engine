package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val SpawningKraken = card("Spawning Kraken") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 6
    toughness = 6
    oracleText = "Whenever a Kraken, Leviathan, Octopus, or Serpent you control deals combat damage to a player, " +
        "create a 9/9 blue Kraken creature token."

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Permanent.youControl().withAnySubtype("Kraken", "Leviathan", "Octopus", "Serpent")
        ).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            power = 9,
            toughness = 9,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Kraken"),
            imageUri = "https://cards.scryfall.io/normal/front/f/6/f62080da-a11b-4da3-bb8f-57f543bf076a.jpg?1783927204",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Kev Walker"
        flavorText = "\"I never imagined I'd lay eyes on a creature that makes Gyruda look small and harmless!\"\n—Lukka"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44917638-3c84-4c21-b139-5084e6e1efc6.jpg?1783927601"
    }
}
