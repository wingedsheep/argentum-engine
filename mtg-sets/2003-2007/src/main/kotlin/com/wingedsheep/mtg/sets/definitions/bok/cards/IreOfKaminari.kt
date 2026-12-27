package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val IreOfKaminari = card("Ire of Kaminari") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Ire of Kaminari deals damage to any target equal to the number of Arcane cards in your graveyard."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any.withSubtype("Arcane")).count(),
            t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Kev Walker"
        flavorText = "\"Thunder broke the brittle silence over the Araba. A surge of raw energy lifted the soldier's body into the air and briefly, in the heart of the flash, he saw the face of a god.\"\n—*Great Battles of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b927e30-3508-4daf-91ce-8978b04062cb.jpg?1783944189"
    }
}
