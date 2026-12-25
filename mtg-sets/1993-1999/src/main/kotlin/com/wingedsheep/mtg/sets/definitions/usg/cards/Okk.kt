package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Okk = card("Okk") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 4
    toughness = 4
    oracleText = "This creature can't attack unless a creature with greater power also attacks.\n" +
        "This creature can't block unless a creature with greater power also blocks."

    staticAbility {
        ability = CantAttackUnlessCoAttacker(GameObjectFilter.Creature.powerGreaterThanEntity(EffectTarget.Self))
    }

    staticAbility {
        ability = CantBlockUnlessCoBlocker(GameObjectFilter.Creature.powerGreaterThanEntity(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Mike Raabe"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fecbdbc-dcfb-42ee-956c-a508db6eaafa.jpg?1783946326"
    }
}
