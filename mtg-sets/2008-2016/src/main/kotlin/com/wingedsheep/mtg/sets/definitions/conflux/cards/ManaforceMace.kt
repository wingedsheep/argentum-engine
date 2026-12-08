package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Manaforce Mace — Conflux #139
 * {4} · Artifact — Equipment
 *
 * Domain — Equipped creature gets +1/+1 for each basic land type among lands you control.
 * Equip {3}
 *
 * Domain is an ability word with no rules meaning; the count is [DynamicAmounts.domain], read
 * against the Mace's controller ("you"), and recomputed continuously via [GrantDynamicStats].
 */
val ManaforceMace = card("Manaforce Mace") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Domain — Equipped creature gets +1/+1 for each basic land type among lands you control.\nEquip {3}"

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.domain(),
            toughnessBonus = DynamicAmounts.domain()
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Jeremy Jarvis"
        flavorText = "As the shards merged, relics once thought mundane regained forgotten powers."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab60e11f-ea7c-4d87-bc82-9e7f4eaeef5a.jpg?1783942461"
    }
}
