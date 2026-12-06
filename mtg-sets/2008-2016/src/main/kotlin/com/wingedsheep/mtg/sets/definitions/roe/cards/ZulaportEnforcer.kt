package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Zulaport Enforcer
 * {B}
 * Creature — Human Warrior
 * 1/1
 *
 * Level up {4} ({4}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 3/3
 * LEVEL 3+ — 5/5, This creature can't be blocked except by black creatures.
 */
val ZulaportEnforcer = card("Zulaport Enforcer") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    oracleText = "Level up {4} ({4}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n3/3\nLEVEL 3+\n5/5\nThis creature can't be blocked except by black creatures."
    power = 1
    toughness = 1

    levelUp("{4}")
    levelStriation(1, 2, power = 3, toughness = 3)
    levelStriation(3, power = 5, toughness = 5) {
        staticAbility(CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Creature.withColor(Color.BLACK)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1975d18a-df3f-4c1f-8fde-d11dabbc4adc.jpg?1783941979"
    }
}
