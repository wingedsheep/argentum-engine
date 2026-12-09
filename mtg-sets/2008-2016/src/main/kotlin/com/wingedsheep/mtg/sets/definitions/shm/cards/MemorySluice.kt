package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Memory Sluice
 * {U/B}
 * Sorcery
 *
 * Target player mills four cards.
 * Conspire (As you cast this spell, you may tap two untapped creatures you control that share a
 * color with it. When you do, copy it and you may choose a new target for the copy.)
 */
val MemorySluice = card("Memory Sluice") {
    manaCost = "{U/B}"
    typeLine = "Sorcery"
    oracleText = "Target player mills four cards.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(4, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "170"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fd93980-55f6-43a0-87db-5fa1203aa7b6.jpg"
    }
}
