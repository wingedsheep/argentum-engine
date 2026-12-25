package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Venomous Vines
 * {2}{G}{G}
 * Sorcery
 * Destroy target enchanted permanent.
 */
val VenomousVines = card("Venomous Vines") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy target enchanted permanent."
    spell {
        val permanent = target(TargetFilter.Permanent.enchanted())
        effect = Effects.Destroy(permanent)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Ron Spencer"
        flavorText = "\"True strength comes from within. The false promise of unnatural power only incurs Krosa's wrath.\"\n—Seton, centaur druid"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db10359c-1ea8-4453-bc01-f638ad20a5ec.jpg"
    }
}
