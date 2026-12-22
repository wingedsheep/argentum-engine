package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MatopiGolem = card("Matopi Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "{1}: Regenerate this creature. When it regenerates this way, put a -1/-1 counter on it."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.Regenerate(
            EffectTarget.Self,
            whenRegenerated = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.TriggeringEntity)
        )
        description = "{1}: Regenerate this creature. When it regenerates this way, put a -1/-1 counter on it."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "150"
        artist = "Tom Kyffin"
        flavorText = "Some potmakers claim to use the mud of such creatures to make their finest bowls—and that the bowls scream when fired."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92378d6f-89ee-49dc-8964-0e9c55daeffc.jpg?1783946973"
    }
}
