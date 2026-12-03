package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Copper Carapace
 * {1}
 * Artifact — Equipment
 * Equipped creature gets +2/+2 and can't block.
 * Equip {3}
 */
val CopperCarapace = card("Copper Carapace") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and can't block.\nEquip {3}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = CantBlock(Filters.EquippedCreature)
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "205"
        artist = "Franz Vohwinkel"
        flavorText = "\"We will fight as they do: our flesh protected behind metal.\"\n—Tae Aquil, Viridian weaponsmith"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24eb220b-3ff1-4396-87e3-7aaaa1098691.jpg"
    }
}
