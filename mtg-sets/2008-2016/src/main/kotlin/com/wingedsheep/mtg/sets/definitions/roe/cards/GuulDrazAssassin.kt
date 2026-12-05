package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Guul Draz Assassin
 * {B}
 * Creature — Vampire Assassin
 * 1/1
 *
 * Level up {1}{B} ({1}{B}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-3 — 2/2, "{B}, {T}: Target creature gets -2/-2 until end of turn."
 * LEVEL 4+ — 4/4, "{B}, {T}: Target creature gets -4/-4 until end of turn."
 */
val GuulDrazAssassin = card("Guul Draz Assassin") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Assassin"
    oracleText = "Level up {1}{B} ({1}{B}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-3\n2/2\n{B}, {T}: Target creature gets -2/-2 until end of turn.\n" +
        "LEVEL 4+\n4/4\n{B}, {T}: Target creature gets -4/-4 until end of turn."
    power = 1
    toughness = 1

    levelUp("{1}{B}")
    levelStriation(2, 3, power = 2, toughness = 2) {
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(-2, -2, t)
        }
    }
    levelStriation(4, power = 4, toughness = 4) {
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(-4, -4, t)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "James Ryman"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72de01ef-cdf2-44ad-bf2f-a927d82a4f72.jpg?1783941984"
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
