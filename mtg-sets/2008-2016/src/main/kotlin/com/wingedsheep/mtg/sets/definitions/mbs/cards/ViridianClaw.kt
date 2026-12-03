package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Viridian Claw
 * {2}
 * Artifact — Equipment
 * Equipped creature gets +1/+0 and has first strike.
 * Equip {1}
 */
val ViridianClaw = card("Viridian Claw") {
    manaCost = "{2}"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0 and has first strike.\nEquip {1}"

    staticAbility {
        ability = ModifyStats(1, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Marc Simonetti"
        flavorText = "\"Phyrexians can't corrupt what they can't get close enough to touch.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2154e3c6-ab69-4661-b1ef-a50cc0f6f763.jpg?1783941360"
    }
}
