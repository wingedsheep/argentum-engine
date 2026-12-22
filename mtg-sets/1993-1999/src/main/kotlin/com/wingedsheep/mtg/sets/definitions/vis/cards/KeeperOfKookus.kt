package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KeeperOfKookus = card("Keeper of Kookus") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "{R}: This creature gains protection from red until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Scott Hampton"
        flavorText = "Wanted: Thick-skinned goblin for guarding mean ol' Kookus. Must like fires. Must heal quickly."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d11b6df4-449f-44ea-a4fa-f079bcd26a54.jpg?1783946988"
    }
}
