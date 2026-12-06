package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

/**
 * Forked Bolt
 * {R}
 * Sorcery
 * Forked Bolt deals 2 damage divided as you choose among one or two targets.
 *
 * The division is announced with the targets as the spell is cast (CR 601.2d), exactly like
 * Chandra's Pyrohelix. Canonical definition lives in ROE (earliest printing); DDP adds a
 * [com.wingedsheep.sdk.model.Printing] row.
 */
val ForkedBolt = card("Forked Bolt") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Forked Bolt deals 2 damage divided as you choose among one or two targets."

    spell {
        target = AnyTarget(count = 2, minCount = 1)
        effect = Effects.DividedDamage(
            total = 2,
            minTargets = 1,
            maxTargets = 2
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Tomasz Jedruszek"
        flavorText = "\"Play no favorites. Everybody dies.\"\n—Sparkmage saying"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06127297-fdaa-45bf-a82e-4fc61315e0e2.jpg?1783941975"
        ruling("2010-06-15", "You divide the damage as you cast Forked Bolt, not as it resolves. Each target must be assigned at least 1 damage. (In other words, as you cast Forked Bolt, you choose whether to have it deal 2 damage to a single target, or deal 1 damage to each of two targets.)")
    }
}
