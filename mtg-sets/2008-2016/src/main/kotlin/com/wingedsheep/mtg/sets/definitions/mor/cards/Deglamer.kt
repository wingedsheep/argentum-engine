package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deglamer
 * {1}{G}
 * Instant
 *
 * Choose target artifact or enchantment. Its owner shuffles it into their library.
 *
 * Morningtide is the earliest real printing; the only other is The List (PLST).
 */
val Deglamer = card("Deglamer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose target artifact or enchantment. Its owner shuffles it into their library."

    spell {
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.ShuffleIntoLibrary(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The more pleasant an illusion's garb, the more indecent its form laid bare."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/985b43aa-58f0-42fc-9ef0-a7925727d58f.jpg?1783942780"
    }
}
