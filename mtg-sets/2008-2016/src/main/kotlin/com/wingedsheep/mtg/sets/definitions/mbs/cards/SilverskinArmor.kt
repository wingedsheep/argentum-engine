package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Silverskin Armor
 * {2}
 * Artifact — Equipment
 * Equipped creature gets +1/+1 and is an artifact in addition to its other types.
 * Equip {2}
 *
 * The artifact type is added in layer 4 on the attached creature (Ensoul Artifact's shape).
 */
val SilverskinArmor = card("Silverskin Armor") {
    manaCost = "{2}"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 and is an artifact in addition to its other types.\nEquip {2}"

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    staticAbility {
        ability = GrantCardType("ARTIFACT", filter = GroupFilter.attachedCreature())
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Terese Nielsen"
        flavorText = "Partisan spies warned that no armor would protect the body from Phyrexian infection. " +
            "Neurok strategists took that as a challenge."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1dba839-bd1e-4ce8-ab90-005eb1f0102e.jpg?1783941363"
        ruling(
            "2011-06-01",
            "The equipped creature will remain whatever color(s) it was previously. Becoming an artifact " +
                "doesn't make the creature colorless."
        )
    }
}
