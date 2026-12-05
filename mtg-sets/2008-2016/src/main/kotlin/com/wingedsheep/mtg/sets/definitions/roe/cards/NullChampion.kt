package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Null Champion
 * {1}{B}
 * Creature — Zombie Warrior
 * 1/1
 *
 * Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-3 — 4/2
 * LEVEL 4+ — 7/3, {B}: Regenerate this creature.
 */
val NullChampion = card("Null Champion") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Warrior"
    oracleText = "Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-3\n4/2\nLEVEL 4+\n7/3\n{B}: Regenerate this creature."
    power = 1
    toughness = 1

    levelUp("{3}")
    levelStriation(1, 3, power = 4, toughness = 2)
    levelStriation(4, power = 7, toughness = 3) {
        activatedAbility {
            cost = Costs.Mana("{B}")
            effect = Effects.Regenerate(EffectTarget.Self)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bf39e84-a554-49e3-8f65-e304e1720818.jpg?1783941983"
    }
}
