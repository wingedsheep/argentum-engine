package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Skittering Invasion — Rise of the Eldrazi #10
 * {7} · Kindred Sorcery — Eldrazi
 *
 * Create five 0/1 colorless Eldrazi Spawn creature tokens. They have "Sacrifice this token: Add {C}."
 */
val SkitteringInvasion = card("Skittering Invasion") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Kindred Sorcery — Eldrazi"
    oracleText = "Create five 0/1 colorless Eldrazi Spawn creature tokens. They have \"Sacrifice this token: Add {C}.\""

    spell {
        effect = Effects.CreateEldraziSpawn(5)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Eric Deschamps"
        flavorText = "\"The brood spread far faster than we could kill it. I fear the worst is yet to come.\"\n—*The War Diaries*"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/270f0e5b-2c46-4816-a195-cfce16570bde.jpg?1783942012"
    }
}
