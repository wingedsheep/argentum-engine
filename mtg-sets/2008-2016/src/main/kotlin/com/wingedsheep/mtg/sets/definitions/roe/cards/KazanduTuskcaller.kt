package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Kazandu Tuskcaller
 * {1}{G}
 * Creature — Human Shaman
 * 1/1
 *
 * Level up {1}{G} ({1}{G}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-5 — 1/1, "{T}: Create a 3/3 green Elephant creature token."
 * LEVEL 6+ — 1/1, "{T}: Create two 3/3 green Elephant creature tokens."
 *
 * No `imageUri` on the token effects: ROE's token sheet (`troe`) never printed an Elephant, so
 * there is no set-scoped art to bake (same convention as Nomads' Assembly).
 */
val KazanduTuskcaller = card("Kazandu Tuskcaller") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Shaman"
    oracleText = "Level up {1}{G} ({1}{G}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-5\n1/1\n{T}: Create a 3/3 green Elephant creature token.\n" +
        "LEVEL 6+\n1/1\n{T}: Create two 3/3 green Elephant creature tokens."
    power = 1
    toughness = 1

    levelUp("{1}{G}")
    levelStriation(2, 5, power = 1, toughness = 1) {
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.CreateToken(
                power = 3,
                toughness = 3,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Elephant")
            )
        }
    }
    levelStriation(6, power = 1, toughness = 1) {
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.CreateToken(
                count = 2,
                power = 3,
                toughness = 3,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Elephant")
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "191"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54908d58-c7b4-46e1-9cad-3a7ea0bc7a6b.jpg?1783941963"
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
