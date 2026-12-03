package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword

/**
 * Darksteel Plate
 * {3}
 * Artifact — Equipment
 * Indestructible
 * Equipped creature has indestructible.
 * Equip {2}
 */
val DarksteelPlate = card("Darksteel Plate") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Indestructible\nEquipped creature has indestructible.\nEquip {2}"

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.EquippedCreature)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Daniel Ljunggren"
        flavorText = "\"If there can be no victory, then I will fight forever.\"\n—Koth of the Hammer"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba60731f-ed96-4eba-b2de-94965745f35a.jpg"
    }
}
