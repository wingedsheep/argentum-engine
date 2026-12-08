package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Keeper of Progenitus
 * {3}{G}
 * Creature — Elf Druid
 * 1/3
 * Whenever a player taps a Mountain, Forest, or Plains for mana, that player adds one mana of any
 * type that land produced.
 *
 * Canonical printing: Shards of Alara (2008), the card's only printing. The global Mana Flare shape
 * narrowed to Naya's basic land types: [AdditionalManaOnSourceTap] over any controller's land with
 * any of those subtypes, `color = null` so the bonus mirrors the type the land produced for the
 * tapping player.
 */
val KeeperOfProgenitus = card("Keeper of Progenitus") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 3
    oracleText = "Whenever a player taps a Mountain, Forest, or Plains for mana, that player adds one mana of any type that land produced."

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.withAnySubtype("Mountain", "Forest", "Plains"),
            color = null // mirror the produced type ("any type that land produced")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Kev Walker"
        flavorText = "He watches over the valley where Progenitus sleeps, culling signs from its steaming breaths."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcb023a2-e929-47e9-bd58-cbc6f241e7a4.jpg?1783942553"
    }
}
