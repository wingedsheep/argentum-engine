package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FightingChance = card("Fighting Chance") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "For each blocking creature, flip a coin. If you win the flip, prevent all combat damage that " +
        "would be dealt by that creature this turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blocking()),
            Effects.FlipCoin(wonEffect = Effects.PreventAllDamageDealtBy(EffectTarget.IterationEntity, scope = PreventionScope.CombatOnly))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Mike Raabe"
        flavorText = "A stroke of luck can smite an army."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca75f6e9-5eee-4904-88c0-71ec730a0f23.jpg?1783946512"
    }
}
