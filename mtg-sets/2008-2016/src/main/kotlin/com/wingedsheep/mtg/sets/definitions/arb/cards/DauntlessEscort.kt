package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dauntless Escort
 * {1}{G}{W}
 * Creature — Rhino Soldier
 * 3/3
 * Sacrifice this creature: Creatures you control gain indestructible until end of turn.
 *
 * Same shape as `emn/cards/SelflessSpirit.kt`: the affected set is locked in as the ability resolves.
 */
val DauntlessEscort = card("Dauntless Escort") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Rhino Soldier"
    power = 3
    toughness = 3
    oracleText = "Sacrifice this creature: Creatures you control gain indestructible until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Volkan Baǵa"
        flavorText = "Elspeth's squires do not seek advancement. For them, no knightly glory could " +
            "surpass the glory of serving their champion."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/832309e0-c047-4c82-baa3-16f3c76e4b6f.jpg"
    }
}
