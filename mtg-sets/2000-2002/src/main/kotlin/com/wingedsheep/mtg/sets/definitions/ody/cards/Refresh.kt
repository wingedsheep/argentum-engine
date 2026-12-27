package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Refresh = card("Refresh") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Regenerate target creature.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "264"
        artist = "Keith Garletts"
        flavorText = "Death is a moth that dances toward our inner flame. The brightest fire can singe its wings.\n—Nantuko teaching"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0084ba4e-98eb-4eb4-b23e-c5ab4d7d95cb.jpg?1783945212"
    }
}
