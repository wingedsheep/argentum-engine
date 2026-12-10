package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kulrath Knight
 * {3}{B/R}{B/R}
 * Creature — Elemental Knight
 * 3/3
 *
 * Flying
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Creatures your opponents control with counters on them can't attack or block.
 *
 * - "Counters" means any kind of counter, not just -1/-1 counters (2008-05-01 ruling).
 */
val KulrathKnight = card("Kulrath Knight") {
    manaCost = "{3}{B/R}{B/R}"
    typeLine = "Creature — Elemental Knight"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Creatures your opponents control with counters on them can't attack or block."

    keywords(Keyword.FLYING, Keyword.WITHER)

    staticAbility {
        ability = CantAttack(GroupFilter(GameObjectFilter.Creature.opponentControls().withAnyCounter()))
    }

    staticAbility {
        ability = CantBlock(GroupFilter(GameObjectFilter.Creature.opponentControls().withAnyCounter()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "190"
        artist = "Daarken"
        flavorText = "Mounted cinders circle the blasted peak at Kulrath, hunting the Extinguisher."
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2408b0bb-37d6-48a3-b140-c826de74c3a0.jpg?1783942726"
        ruling(
            "2008-05-01",
            "This checks your opponents' creatures for any kind of counters, not just -1/-1 counters.",
        )
    }
}
