package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Iona's Judgment
 * {4}{W}
 * Sorcery
 * Exile target creature or enchantment.
 *
 * Canonical printing lives in Worldwake (the earliest real printing).
 */
val IonasJudgment = card("Iona's Judgment") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target creature or enchantment."

    spell {
        val t = target(TargetFilter.CreatureOrEnchantment)
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Mike Bierek"
        flavorText = "Beneath the gaze of angels, only the righteous may stand without fear."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c2c308c-e681-4eba-8b62-bcc95f1e8548.jpg"
    }
}
