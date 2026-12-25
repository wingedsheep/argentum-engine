package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck

val TitaniaNaturesForce = card("Titania, Nature's Force") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "You may play Forests from your graveyard.\n" +
        "Whenever a Forest you control enters, create a 5/3 green Elemental creature token.\n" +
        "Whenever an Elemental you control dies, you may mill three cards."

    staticAbility {
        ability = MayCastFromGraveyard(GameObjectFilter.Land.withSubtype("Forest"), playsLands = true)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.withSubtype("Forest").youControl()).enters()
        effect = Effects.CreateToken(
            power = 5, toughness = 3, count = 1,
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/e/e/ee793f2e-f5e0-4cdb-b620-6959ff4b6541.jpg?1783919912"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Elemental").youControl()).dies()
        effect = Effects.May(Patterns.Library.mill(3), feasibility = FeasibilityCheck.HasCardsInZone(Zone.LIBRARY, count = 3))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "25"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0073096e-cc3b-499a-87d6-d1692fffe7a9.jpg?1783919714"
        ruling("2022-10-14", "Titania, Nature's Force doesn't change the times when you can play those Forests. You can still play only one land per turn, and only during your main phase when you have priority and the stack is empty.")
    }
}
