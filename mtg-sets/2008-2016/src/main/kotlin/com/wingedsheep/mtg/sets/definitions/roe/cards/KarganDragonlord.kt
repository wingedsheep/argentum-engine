package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kargan Dragonlord
 * {R}{R}
 * Creature — Human Warrior
 * 2/2
 *
 * Level up {R} ({R}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 4-7 — 4/4, Flying
 * LEVEL 8+ — 8/8, Flying, trample, "{R}: This creature gets +1/+0 until end of turn."
 */
val KarganDragonlord = card("Kargan Dragonlord") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    oracleText = "Level up {R} ({R}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 4-7\n4/4\nFlying\n" +
        "LEVEL 8+\n8/8\nFlying, trample\n{R}: This creature gets +1/+0 until end of turn."
    power = 2
    toughness = 2

    levelUp("{R}")
    levelStriation(4, 7, power = 4, toughness = 4) { keywords(Keyword.FLYING) }
    levelStriation(8, power = 8, toughness = 8) {
        keywords(Keyword.FLYING, Keyword.TRAMPLE)
        activatedAbility {
            cost = Costs.Mana("{R}")
            effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "152"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b669d2d9-649b-4941-9a76-9833bdf77ca4.jpg?1783941974"
        ruling("2010-06-15", "Effects that modify a leveler's power or toughness, such as the effects of Giant Growth or Glorious Anthem, will apply to it no matter when they started to take effect. The same is true for counters that change the creature's power or toughness (such as +1/+1 counters) and effects that switch its power and toughness.")
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
