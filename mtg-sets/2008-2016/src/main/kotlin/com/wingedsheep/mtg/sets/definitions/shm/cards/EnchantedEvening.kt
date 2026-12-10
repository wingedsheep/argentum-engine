package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Enchanted Evening — Shadowmoor #140 (canonical printing; reprinted in SLD)
 * {3}{W/U}{W/U} · Enchantment
 *
 * All permanents are enchantments in addition to their other types.
 *
 * A layer-4 [GrantCardType] over every permanent on the battlefield, itself included — the same
 * shape as Mycosynth Lattice's artifact grant. Battlefield-only: cards in other zones and spells
 * aren't permanents, so they don't become enchantments.
 */
val EnchantedEvening = card("Enchanted Evening") {
    manaCost = "{3}{W/U}{W/U}"
    typeLine = "Enchantment"
    oracleText = "All permanents are enchantments in addition to their other types."

    staticAbility {
        ability = GrantCardType(cardType = "ENCHANTMENT", filter = GroupFilter.AllPermanents)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Rebecca Guay"
        flavorText = "In the reflection, she saw the rough shell of the world sloughing away, revealing " +
            "the truth shining underneath."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/5033a7b0-39b0-4c49-b332-7ea62d85455d.jpg?1783942737"
        ruling(
            "2008-05-01",
            "This has no effect on those permanents other than letting them interact with things that care " +
                "about enchantments.",
        )
    }
}
