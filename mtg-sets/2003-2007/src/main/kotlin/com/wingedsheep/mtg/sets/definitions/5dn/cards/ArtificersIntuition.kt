package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ArtificersIntuition = card("Artificer's Intuition") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{U}, Discard an artifact card: Search your library for an artifact card with mana value 1 or " +
        "less, reveal it, put it into your hand, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Discard(GameObjectFilter.Artifact))
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Artifact.manaValueAtMost(1),
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abe37c88-afd7-45ac-9f84-f4bd881a1462.jpg?1783944406"
    }
}
