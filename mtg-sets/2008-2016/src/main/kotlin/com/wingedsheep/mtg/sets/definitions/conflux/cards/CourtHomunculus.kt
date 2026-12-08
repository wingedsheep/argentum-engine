package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Court Homunculus
 * {W}
 * Artifact Creature — Homunculus
 * 1/1
 * This creature gets +1/+1 as long as you control another artifact.
 *
 * Same shape as Ramroller: a [ConditionalStaticAbility] over [Filters.Self] gated by
 * [Conditions.YouControl] with `excludeSelf = true`, since the Homunculus is itself an artifact.
 */
val CourtHomunculus = card("Court Homunculus") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Homunculus"
    power = 1
    toughness = 1
    oracleText = "This creature gets +1/+1 as long as you control another artifact."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Artifact, excludeSelf = true),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Matt Cavotta"
        flavorText = "Mages of Esper measure their wealth and status by the number of servants in their retinues."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd20150c-ae49-457d-9f64-b72160745ff9.jpg?1783942493"
    }
}
