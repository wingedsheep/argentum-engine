package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Salvage Slasher
 * {1}{B}
 * Artifact Creature — Human Rogue
 * 1/1
 * This creature gets +1/+0 for each artifact card in your graveyard.
 *
 * The Runaway Trash-Bot shape: a [GrantDynamicStats] on [GroupFilter.source] counting artifact
 * cards in your graveyard.
 */
val SalvageSlasher = card("Salvage Slasher") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Human Rogue"
    power = 1
    toughness = 1
    oracleText = "This creature gets +1/+0 for each artifact card in your graveyard."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.zone(
                Player.You,
                Zone.GRAVEYARD,
                GameObjectFilter.Artifact
            ).count(),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Anthony Francisco"
        flavorText = "Esper artificers never imagined that one day their scraps would be pressed against their soft and fragile throats."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/095b0fd1-7445-4dba-bb90-ddd5f5ee8573.jpg?1783942482"
    }
}
