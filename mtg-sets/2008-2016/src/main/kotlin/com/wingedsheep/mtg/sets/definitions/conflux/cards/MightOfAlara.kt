package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Might of Alara
 * {G}
 * Instant
 * Domain — Target creature gets +1/+1 until end of turn for each basic land type among lands you control.
 *
 * The bonus is counted once, as the spell resolves.
 */
val MightOfAlara = card("Might of Alara") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Domain — Target creature gets +1/+1 until end of turn for each basic land type among lands you control."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.domain(), DynamicAmounts.domain(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Steve Prescott"
        flavorText = "The combined strength of all five planes spawned creations none had seen before."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9514c013-bc11-4cc5-af8c-f82fd4098bcf.jpg?1783942474"
        ruling(
            "2021-06-18",
            "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type."
        )
        ruling(
            "2021-06-18",
            "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities."
        )
    }
}
