package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbilityReach
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Fluctuator = card("Fluctuator") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Cycling abilities you activate cost {2} less to activate."

    staticAbility {
        ability = ReduceActivatedAbilityCost(
            filter = GroupFilter(GameObjectFilter.Any),
            amount = DynamicAmounts.fixed(2),
            reach = ActivatedAbilityReach.ACTIVATED_BY_YOU,
            keyword = Keyword.CYCLING
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "295"
        artist = "John Matson"
        flavorText = "Fiko summoned only atogs for three straight sessions. The tutor couldn't decide whether to punish his failure or praise his consistency."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92078408-e0e4-443e-b0fd-aac0ac651f46.jpg?1783946305"
    }
}
